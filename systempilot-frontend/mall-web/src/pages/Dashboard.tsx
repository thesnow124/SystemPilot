import { useState } from 'react';
import { askAnalysis } from '../api/client';
import { triggerBoom } from '../api/boom';
import { AnalysisRequest, AnalysisResult } from '../types/analysis';
import AskForm from '../components/AskForm';
import DiagnosisPanel from '../components/DiagnosisPanel';
import EvidenceList from '../components/EvidenceList';
import FriendlyView from '../components/FriendlyView';
import './Dashboard.css';

function Dashboard() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<AnalysisResult | null>(null);
  const [boomInfo, setBoomInfo] = useState<string | null>(null);
  const baseUrl = (import.meta.env.VITE_API_BASE_URL as string) || 'http://localhost:8081';

  const handleSubmit = async (payload: AnalysisRequest) => {
    setLoading(true);
    setError(null);
    setBoomInfo(null);
    try {
      const data = await askAnalysis(payload);
      setResult(data);
      console.info('诊断成功，结果：', data);
    } catch (e: any) {
      console.error('诊断请求失败', e);
      setError(e?.message || '请求失败，请重试');
    } finally {
      setLoading(false);
    }
  };

  const handleBoom = async () => {
    setError(null);
    setBoomInfo('已触发 /api/demo/boom，可能耗时较长，请稍候...');
    setLoading(true);
    try {
      const boomRes = await triggerBoom(baseUrl);
      if (boomRes.aiDiagnosis) {
        setResult(boomRes.aiDiagnosis);
        setBoomInfo(`Boom 完成，HTTP 状态=${boomRes.status}，诊断已返回`);
        console.info('已触发后端 /api/demo/boom，接收诊断结果');
      } else {
        setBoomInfo(`Boom 完成，HTTP 状态=${boomRes.status}，消息=${boomRes.message || '无'}`);
        console.info('已触发后端 /api/demo/boom，未返回诊断，状态=', boomRes.status);
      }
    } catch (e: any) {
      console.error('Boom 调用失败', e);
      setError(e?.message || 'Boom 调用失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <header className="page__header">
        <h1>SystemPilot Mall Web</h1>
        <p>统一故障分析：问答 + 诊断结果展示</p>
      </header>
      <main className="page__main">
        <section className="panel">
          <AskForm onSubmit={handleSubmit} loading={loading} onBoom={handleBoom} />
          {error && <div className="alert alert--error">{error}</div>}
          {boomInfo && <div className="alert alert--info">{boomInfo}</div>}
        </section>
        <section className="panel">
          <FriendlyView result={result} loading={loading} />
        </section>
        <section className="panel">
          <DiagnosisPanel result={result} loading={loading} />
          <EvidenceList result={result} />
        </section>
      </main>
    </div>
  );
}

export default Dashboard;
