# 组件协议说明

为便于在不同框架中实现，约定以下 props/事件。

## AskForm
- Props: `onSubmit(payload: AnalysisRequest): Promise<AnalysisResult> | Promise<void> | void; initial?: AnalysisRequest; loading?: boolean`
- 说明：提交 question/traceId/userId/hints，触发后端 `/api/demo/ask` 调用。

## DiagnosisPanel
- Props: `{ result?: AnalysisResult; loading?: boolean }`
- 展示 summary/tech_root_cause/decision/user_friendly/suggestion 等。

## EvidenceList
- Props: `{ result?: AnalysisResult }`
- 展示 log_evidence/data_points/code_evidence/doc_refs/tech_paths，raw_stack/code_excerpt 可用折叠代码块展示。

## FriendlyView（可选）
- Props: `{ result?: AnalysisResult; loading?: boolean }`
- 展示用户友好视图：user_friendly、suggestion、raw_trace。

实现时可根据框架（React/Vue）自定义样式与 UI 库，但建议保留中文注释与中文日志，便于快速调试与交付。
