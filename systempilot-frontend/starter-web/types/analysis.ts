export interface AnalysisRequest {
  question: string;
  traceId?: string;
  userId?: number | string;
  hints?: string[];
}

export type AnalysisDecision = 'WILL_FAIL' | 'WILL_SUCCEED' | 'UNCERTAIN' | string;

export interface AnalysisResult {
  summary?: string;
  tech_root_cause?: string;
  data_evidence?: string;
  user_friendly?: string;
  suggestion?: string;
  raw_stack?: string;
  code_excerpt?: string;
  decision?: AnalysisDecision;
  log_evidence?: string[];
  data_points?: string[];
  code_evidence?: string[];
  doc_refs?: string[];
  tech_paths?: string[];
  raw_trace?: string;
}
