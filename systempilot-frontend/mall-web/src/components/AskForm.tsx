import { useState } from 'react';
import { AnalysisRequest } from '../types/analysis';

interface Props {
  onSubmit: (payload: AnalysisRequest) => Promise<void> | void;
  loading?: boolean;
  onBoom?: () => void;
}

const defaultPayload: AnalysisRequest = {
  question: '库存对不上，帮我看看',
  traceId: '',
  userId: undefined,
  hints: [],
};

function AskForm({ onSubmit, loading, onBoom }: Props) {
  const [form, setForm] = useState<AnalysisRequest>(defaultPayload);
  const [hintInput, setHintInput] = useState('');

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    await onSubmit(form);
  };

  const addHint = () => {
    const v = hintInput.trim();
    if (!v) return;
    setForm({ ...form, hints: [...(form.hints || []), v] });
    setHintInput('');
  };

  return (
    <form className="ask-form" onSubmit={submit}>
      <div className="field">
        <label>问题</label>
        <textarea
          value={form.question}
          onChange={(e) => setForm({ ...form, question: e.target.value })}
          placeholder="请输入你的问题"
          required
        />
      </div>
      <div className="field-group">
        <div className="field">
          <label>TraceId（可选）</label>
          <input
            value={form.traceId || ''}
            onChange={(e) => setForm({ ...form, traceId: e.target.value })}
            placeholder="可填写后端 traceId"
          />
        </div>
        <div className="field">
          <label>UserId（可选）</label>
          <input
            value={form.userId ? String(form.userId) : ''}
            onChange={(e) => setForm({ ...form, userId: e.target.value })}
            placeholder="可填写用户ID"
          />
        </div>
      </div>
      <div className="field">
        <label>Hints（可选，按 Enter 添加）</label>
        <div className="hint-input">
          <input
            value={hintInput}
            onChange={(e) => setHintInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                e.preventDefault();
                addHint();
              }
            }}
            placeholder="class:OrderService, table:inventory..."
          />
          <button type="button" onClick={addHint}>添加</button>
        </div>
        {form.hints && form.hints.length > 0 && (
          <div className="chips">
            {form.hints.map((h) => (
              <span key={h} className="chip">{h}</span>
            ))}
          </div>
        )}
      </div>
      <div className="actions">
        <button type="submit" disabled={loading}>{loading ? '分析中...' : '提交分析'}</button>
      </div>
      {onBoom && (
        <div className="actions" style={{ marginTop: 8 }}>
          <button type="button" className="btn-secondary" onClick={onBoom} disabled={loading}>
            Boom（触发后端异常）
          </button>
        </div>
      )}
    </form>
  );
}

export default AskForm;
