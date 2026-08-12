export default function Money({ amount, currencyCode }) {
  if (amount === null || amount === undefined) return <span className="mono text-muted">—</span>;

  const formatted = Number(amount).toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });

  return (
    <span className="mono">
      {formatted}
      {currencyCode ? <span className="text-muted ms-1">{currencyCode}</span> : null}
    </span>
  );
}
