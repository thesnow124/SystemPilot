import { AnalysisResult } from '../types/analysis';

interface Props {
  result: AnalysisResult | null;
  loading?: boolean;
}

function DiagnosisPanel({ result, loading }: Props) {
  if (loading) {
    return <div className="panel__placeholder">正在分析，请稍候...</div>;
  }
  if (!result) {
    return <div className="panel__placeholder">暂无结果，提交问题后查看诊断。</div>;
  }
  return (
    <div className="diagnosis">
      <h3>技术视图</h3>
      <div className="kv"><span>总结</span><p>{result.summary || '—'}</p></div>
      <div className="kv"><span>技术根因</span><p>{result.tech_root_cause || '—'}</p></div>
      <div className="kv"><span>决策</span><p>{result.decision || '—'}</p></div>
      <div className="kv"><span>建议</span><p>{result.suggestion || '—'}</p></div>
      <div className="kv"><span>数据证据</span><p>{result.data_evidence || '—'}</p></div>
    </div>
  );
}

export default DiagnosisPanel;
