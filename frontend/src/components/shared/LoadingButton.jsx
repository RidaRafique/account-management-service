export default function LoadingButton({
  loading,
  children,
  className = 'btn btn-accent',
  disabled,
  ...rest
}) {
  return (
    <button className={className} disabled={loading || disabled} {...rest}>
      {loading ? (
        <>
          <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />
          Working…
        </>
      ) : (
        children
      )}
    </button>
  );
}
