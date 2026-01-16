import { AnalysisRequest, AnalysisResult } from '../types/analysis';

export interface ClientOptions {
  baseUrl: string;
  timeoutMs?: number;
}

export function createAnalysisClient(options: ClientOptions) {
  const { baseUrl, timeoutMs = 10000 } = options;

  async function askAnalysis(payload: AnalysisRequest): Promise<AnalysisResult> {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), timeoutMs);
    try {
      const res = await fetch(`${baseUrl}/api/demo/ask`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
        signal: controller.signal,
      });
      if (!res.ok) {
        throw new Error(`请求失败，状态码 ${res.status}`);
      }
      return (await res.json()) as AnalysisResult;
    } finally {
      clearTimeout(timer);
    }
  }

  return { askAnalysis };
}
