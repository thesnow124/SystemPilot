interface Props {
  title?: string;
  content: string;
}

function CodeBlock({ title, content }: Props) {
  return (
    <div className="code-block">
      {title && <div className="code-block__title">{title}</div>}
      <pre><code>{content}</code></pre>
    </div>
  );
}

export default CodeBlock;
