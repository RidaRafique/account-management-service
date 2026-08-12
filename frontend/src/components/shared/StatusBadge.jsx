export default function StatusBadge({ status }) {
  if (!status) return null;
  const key = status.toLowerCase();
  return <span className={`status-pill status-${key}`}>{status.replace(/_/g, ' ')}</span>;
}
