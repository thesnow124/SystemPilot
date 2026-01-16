# starter-web 模板说明

提供统一的类型定义、HTTP 封装和组件协议，便于在 React/Vue/Vite/TS 等项目中快速接入后端故障分析接口。

## 文件说明
- types/analysis.ts：与后端契约一致的类型定义。
- api/client.ts：基于 fetch/axios 的最小封装，仅依赖环境变量 `BASE_URL`（自行处理）。
- components/README.md：组件协议说明，可按协议在各框架中实现。
- examples/react-vite、examples/vue-vite：最小示例（可复制后自行初始化 Vite 项目）。

## 使用步骤
1. 将 `types/analysis.ts` 和 `api/client.ts` 拷贝到你的前端项目。
2. 根据组件协议实现 `AskForm`、`DiagnosisPanel`、`EvidenceList` 等组件。
3. 配置接口基础地址，如 `.env` 中 `VITE_API_BASE_URL`。
4. 通过 `askAnalysis(payload)` 调用后端 `/api/demo/ask`，展示返回的 `AnalysisResult`。

## 环境变量建议
- `VITE_API_BASE_URL`：后端服务地址，如 http://localhost:8081。
- 如需 WebSocket，可预留 `VITE_WS_URL`（MVP 可不启用）。
