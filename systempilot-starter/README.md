# SystemPilot Starter

基于 LangChain4j 的诊断与侦探 Starter，提供自动装配的 AI 客户端与一组安全受限的工具（源码片段、只读 SQL、日志尾读、代码搜索、文件列表、文档读取、Schema 缓存）。

## 快速开始
```xml
<dependency>
  <groupId>com.ez</groupId>
  <artifactId>systempilot-starter</artifactId>
  <version>0.0.1-SNAPSHOT</version>
</dependency>
```

application.yml 示例：
```yaml
systempilot:
  starter:
    ai:
      api-key: your-key
      base-url: https://api.deepseek.com/v1
    diagnosis:
      enabled: true
      functions: readSourceSnippet,runReadonlySql
    detective:
      enabled: true
      functions: readLogs,runReadonlySql,readSourceSnippet,searchCode,listFiles,readDoc
```

## 主要特性
- 自动装配：诊断/侦探两套服务与工具按开关加载，默认配置位于 `systempilot-starter-defaults.properties`。
- 工具安全：只读 SQL 自动补 LIMIT；日志/文档/源码路径与大小限制；路径前缀校验。
- 可扩展：函数白名单配置（逗号分隔），工具规格集中定义，模型可覆写 `ChatLanguageModel`。
- 降级：`systempilot.starter.force-fallback=true` 或未配置 api-key 时直接返回占位结果。

## 核心 Bean
- `DiagnosisService` / `InvestigationService`：封装 prompt + 工具调用 + 结果解析。
- 工具：`SourceSnippetTool`、`ReadonlySqlTool`、`LogTailTool`、`CodeSearchTool`、`FileIndexTool`、`DocReaderTool`、`SchemaSnapshotLoader`。

## 配置要点
- AI：`systempilot.starter.ai.*`（base-url、model、temperature、timeout、strict-tools、max-retries）。
- 诊断：`systempilot.starter.diagnosis.*`（prompt、functions、stack 过滤、source/sql 限制）。
- 侦探：`systempilot.starter.detective.*`（prompt、functions、source/search/files/logs/docs/sql、schema-enabled）。
