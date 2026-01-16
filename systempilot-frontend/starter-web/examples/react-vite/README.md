# React Vite 最小示例指引

1. 在上级新建或拷贝 Vite React TS 项目：
   ```
   npm create vite@latest demo-react -- --template react-ts
   cd demo-react
   npm install
   ```
2. 将 `../../types/analysis.ts` 与 `../../api/client.ts` 拷贝到项目 `src` 下。
3. 按组件协议实现 AskForm / DiagnosisPanel / EvidenceList（或复用 mall-web 的实现）。
4. 在 `.env` 设置 `VITE_API_BASE_URL=http://localhost:8081`。
5. 运行 `npm run dev`，提交问题调用 `/api/demo/ask` 即可看到结果。
