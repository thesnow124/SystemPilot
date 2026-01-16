import { AnalysisResult } from '../types/analysis';
import CodeBlock from './CodeBlock';

interface Props {
  result: AnalysisResult | null;
}

const toList = (arr?: string[]) => (arr && arr.length > 0 ? arr : null);

function EvidenceList({ result }: Props) {
  if (!result) {
    return <div className="panel__placeholder">暂无证据展示。</div>;
  }
  return (
    <div className="evidence">
      <h3>证据列表</h3>
      {toList(result.log_evidence) && (
        <div className="ev-section"><strong>日志</strong><ul>{result.log_evidence!.map((i) => <li key={i}>{i}</li>)}</ul></div>
      )}
      {toList(result.data_points) && (
        <div className="ev-section"><strong>数据</strong><ul>{result.data_points!.map((i) => <li key={i}>{i}</li>)}</ul></div>
      )}
      {toList(result.code_evidence) && (
        <div className="ev-section"><strong>代码</strong><ul>{result.code_evidence!.map((i) => <li key={i}>{i}</li>)}</ul></div>
      )}
      {toList(result.doc_refs) && (
        <div className="ev-section"><strong>文档</strong><ul>{result.doc_refs!.map((i) => <li key={i}>{i}</li>)}</ul></div>
      )}
      {toList(result.tech_paths) && (
        <div className="ev-section"><strong>技术路径</strong><ul>{result.tech_paths!.map((i) => <li key={i}>{i}</li>)}</ul></div>
      )}
      {(result.raw_stack || result.code_excerpt) && (
        <div className="ev-section">
          <strong>堆栈/源码</strong>
          {result.raw_stack && <CodeBlock title="堆栈" content={result.raw_stack} />}
          {result.code_excerpt && <CodeBlock title="源码片段" content={result.code_excerpt} />}
        </div>
      )}
      {!toList(result.log_evidence) && !toList(result.data_points) && !toList(result.code_evidence) && !toList(result.doc_refs) && !toList(result.tech_paths) && !result.raw_stack && !result.code_excerpt && (
        <div className="panel__placeholder">暂无证据。</div>
      )}
    </div>
  );
}

export default EvidenceList;
