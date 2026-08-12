export default function MetricCard({ label, value, tone, hint }) {
  return (
    <div className={`metric-card ${tone ? `tone-${tone}` : ''}`}>
      <div className="metric-label">{label}</div>
      <div className="metric-value mono">{value}</div>
      {hint && <div className="metric-hint">{hint}</div>}
    </div>
  );
}
