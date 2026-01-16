# Vue Vite 最小示例指引

1. 在上级新建或拷贝 Vite Vue TS 项目：
   ```
   npm create vite@latest demo-vue -- --template vue-ts
   cd demo-vue
   npm install
   ```
2. 将 `../../types/analysis.ts` 与 `../../api/client.ts` 拷贝到项目 `src` 下。
3. 按组件协议实现 AskForm / DiagnosisPanel / EvidenceList（遵循 props 协议）。
4. 在 `.env` 设置 `VITE_API_BASE_URL=http://localhost:8081`。
5. 运行 `npm run dev`，提交问题调用 `/api/demo/ask` 即可看到结果。
