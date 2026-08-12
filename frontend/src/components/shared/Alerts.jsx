export function ErrorAlert({ message }) {
  if (!message) return null;
  return (
    <div className="alert alert-danger py-2 px-3 mb-3" role="alert">
      {message}
    </div>
  );
}

export function SuccessAlert({ message }) {
  if (!message) return null;
  return (
    <div className="alert alert-success py-2 px-3 mb-3" role="alert">
      {message}
    </div>
  );
}

export function EmptyState({ title, hint }) {
  return (
    <div className="empty-state">
      <div className="fw-semibold mb-1">{title}</div>
      {hint ? <div className="small">{hint}</div> : null}
    </div>
  );
}
