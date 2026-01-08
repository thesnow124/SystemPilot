# SystemPilot MVP 技术方案

## 1. 目标与范围
- 目标：实现“智能诊断闭环”，在接口报错时结合堆栈 + 代码片段 + 只读 SQL 生成 JSON 诊断报告，并通过前端浮层/WS 展示。
- 范围内：全局异常拦截、源码读取（本地路径）、只读 SQL 查询、AI 诊断 JSON 输出、前端简易展示/WS 推送、简单问答接口。
- 范围外：前端自动点击/导航、分布式链路追踪、自动修复代码、向量库知识库、多轮对话记忆。
- 验收：模拟“余额不足”场景，AI 指出代码行与数据证据，输出用户友好说明与技术根因。

## 2. 架构概览
- 语言/框架：Java 21 + Spring Boot 4.0.1；Spring AI ChatClient + Function Callback +h2数据库。
- 模块：
  1) GlobalExceptionHandler + 堆栈过滤器。
  2) 工具：`readSourceCode`、`queryDatabase`（只读）。
  3) AI 协调器：Prompt + 模型（DeepSeek-V3, OpenAI 协议）+ 函数调用。
  4) 诊断报告组装器：解析模型 JSON，补充上下文。
  5) 输出层：API 附加诊断字段 / WS 流式推送；前端 SDK 浮层呈现。
- 数据源：复用 DataSource；AI 工具层强制只读，自动追加 LIMIT。

## 3. 核心模块设计
### 3.1 异常捕获与上下文收集
- GlobalExceptionHandler 捕获异常，过滤堆栈（仅保留配置包前缀，如 `com.company.`，限制深度）。
- 构造 DiagnosisContext：message、filteredStack、timestamp、requestId、httpInfo、userInfo(可选)。
- 脱敏：过滤手机号/身份证/密码等敏感信息。

### 3.2 工具 (Function Callback)
- `readSourceCode(SourceRequest{className,lineNumber,contextSize=20})`
  - 从 `src/main/java` 定位文件，读取目标行上下文；缺文件/越界返回可诊断错误。
  - 限制最大行数，防止大文件过载。
- `queryDatabase(SqlRequest{sql})`
  - 预校验 `SELECT` 开头，自动追加 `LIMIT 10`（若无）。
  - 仅使用只读连接；拒绝非 SELECT；序列化结果列表。

### 3.3 AI 协调器 (AiDoctorService)
- System Prompt：要求“先读代码，再查数据，最后下结论”；输出 JSON，包含 summary/tech_root_cause/data_evidence/user_friendly/suggestion/raw_stack/code_excerpt。
- 注册函数：`readSourceCode`, `queryDatabase`；设置 max-tokens、超时、重试；截断过长上下文。
- 异常降级：模型失败时返回兜底文案并记录日志。

### 3.4 诊断报告模型 (示例)
```json
{
  "summary": "余额不足导致下单失败",
  "tech_root_cause": "OrderService.java:45 余额校验不通过",
  "data_evidence": "user_id=1001 balance=50.00 < cost=100.00",
  "suggestion": "提示用户充值或调整订单金额",
  "user_friendly": "余额不足，当前余额 50，小于 100",
  "raw_stack": "...(filtered)...",
  "code_excerpt": "...(上下文 20 行)..."
}
```

### 3.5 前端集成
- API 响应追加 `aiDiagnosis` 字段；或提供 `/diagnosis/{requestId}` 查询。
- WebSocket（可选）：`/ws/diagnosis` 推送流式内容；客户端 SDK 渲染浮层与打字机效果，展示“用户友好”与“技术根因”两个 Tab。

## 4. 调用流程
1) 接口异常 → GlobalExceptionHandler 捕获，过滤堆栈，构造 DiagnosisContext。
2) ChatClient 调用：携带 message + filteredStack，允许函数调用。
3) 模型按需调用 `readSourceCode` / `queryDatabase`，多轮工具交互获取上下文。
4) 返回 JSON 诊断；校验字段，记录日志；写入 API 响应或通过 WS 推送。
5) 前端浮层呈现结果，提供原始堆栈折叠查看。

## 5. 配置与安全
- 配置项示例：
  - `spring.ai.openai.base-url`、`spring.ai.openai.api-key`
  - `systempilot.stack.allowed-packages`
  - `systempilot.source.root=src/main/java`
  - `systempilot.source.context-size=20`
  - `systempilot.sql.readonly=true`
  - `systempilot.sql.default-limit=10`
  - `systempilot.ai.max-tokens`、`systempilot.ai.timeout`
- 安全策略：
  - 只读 DB 账号；SQL 白名单校验；自动 LIMIT。
  - 代码读取路径与行数校验，防止越界。
  - 敏感信息脱敏；日志不落敏感数据。
  - Token 成本控制：截断堆栈/代码上下文，限制工具调用次数。

## 6. 接口契约示例
- 业务 API 失败响应（示例）：
```json
{
  "code": "ORDER_BALANCE_NOT_ENOUGH",
  "msg": "下单失败",
  "data": null,
  "aiDiagnosis": {
    "summary": "余额不足导致下单失败",
    "tech_root_cause": "OrderService.java:45 余额校验不通过",
    "data_evidence": "user_id=1001 balance=50.00 < cost=100.00",
    "user_friendly": "余额不足，当前余额 50，小于 100"
  },
  "requestId": "..."
}
```
- WebSocket 推送（示例）：
```json
{
  "event": "diagnosis",
  "requestId": "...",
  "status": "stream",
  "delta": "余额不足导致下单失败"
}
```
- 工具参数：`readSourceCode` 接受类名+行号+上下文行数；`queryDatabase` 接受 SQL 字符串，服务端自动校验与 LIMIT。

## 7. 测试与验收
- 单元：堆栈过滤、SQL 校验与 LIMIT 注入、代码读取越界/缺文件、诊断 JSON 解析。
- 集成：模拟异常触发，校验工具调用链；使用 testcontainers/内存 DB 验证只读策略。
- 契约：前端诊断字段契约（summary/tech_root_cause/user_friendly 等）。
- 性能/健壮：虚拟线程并发下的工具调用耗时；模型超时/失败的降级路径。
- 验收用例：余额不足场景命中正确代码行与数据证据。

## 8. 部署与运维
- 打包：Spring Boot 可执行 Jar。
- 环境：开发/测试环境挂载源码或同步源码目录；只读 DB 账号；配置 DeepSeek API Key。
- 监控：记录 AI 请求耗时、token 用量、工具调用次数/耗时；日志关联 requestId；必要时启用采样。
- 降级：模型不可用时返回兜底提示；工具调用异常时返回提示并不影响主业务状态码。

## 9. 里程碑与扩展
- Week1 Skeleton：Spring Boot + Spring AI；DeepSeek 连通；`readSourceCode` 可用。
- Week2 Brain：全局异常拦截、`queryDatabase`、Prompt 收敛，返回 JSON 诊断。
- Week3 Skin：API/WS 输出；前端浮层展示；余额不足案例验收。
- 后续扩展：JavaParser 语义定位；Driver.js 协议化前端动作；多轮记忆与知识库；更细粒度敏感数据过滤与成本看板。
