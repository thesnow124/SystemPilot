import { AnalysisRequest, AnalysisResult } from '../types/analysis';

// 默认指向本地后端 8081，未配置环境变量时仍可用
const baseUrl = (import.meta.env.VITE_API_BASE_URL as string) || 'http://localhost:8081';

function handleResponse(res: Response) {
  if (!res.ok) {
    throw new Error(`请求失败，状态码 ${res.status}`);
  }
  return res.json();
}

export async function askAnalysis(payload: AnalysisRequest): Promise<AnalysisResult> {
  const res = await fetch(`${baseUrl}/api/demo/ask`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  return handleResponse(res);
}
