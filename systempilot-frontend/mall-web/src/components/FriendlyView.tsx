import { AnalysisResult } from '../types/analysis';

interface Props {
  result: AnalysisResult | null;
  loading?: boolean;
}

function FriendlyView({ result, loading }: Props) {
  if (loading) return <div className="panel__placeholder">正在为用户生成友好提示...</div>;
  if (!result) return <div className="panel__placeholder">暂无用户视图。</div>;
  return (
    <div className="friendly">
      <h3>用户友好视图</h3>
      <div className="kv"><span>提示</span><p>{result.user_friendly || result.summary || '—'}</p></div>
      <div className="kv"><span>行动建议</span><p>{result.suggestion || '—'}</p></div>
      <div className="kv"><span>错误码/Trace</span><p>{result.raw_trace || '—'}</p></div>
    </div>
  );
}

export default FriendlyView;
