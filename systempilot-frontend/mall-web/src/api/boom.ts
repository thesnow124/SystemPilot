import { AnalysisResult } from '../types/analysis';

export interface BoomResponse {
  status: number;
  message?: string;
  aiDiagnosis?: AnalysisResult;
}

export async function triggerBoom(baseUrl: string): Promise<BoomResponse> {
  const res = await fetch(`${baseUrl}/api/demo/boom`);
  const status = res.status;
  let data: any = null;
  try {
    data = await res.json();
  } catch (e) {
    data = await res.text();
  }
  // 后端本身返回 500 属于预期，重点取出 aiDiagnosis
  const aiDiagnosis = data && typeof data === 'object' ? data.aiDiagnosis : undefined;
  const message = data && typeof data === 'object' ? data.message : undefined;
  const endpoint = data && typeof data === 'object' && data.endpoint ? data.endpoint : undefined;
  const method = data && typeof data === 'object' && data.method ? data.method : undefined;
  const richMessage = endpoint ? `${method || 'GET'} ${endpoint} -> ${message || ''}` : message;
  return { status, message: richMessage, aiDiagnosis };
}
