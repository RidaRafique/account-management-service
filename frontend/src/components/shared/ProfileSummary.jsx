import { formatMaybeDateByField } from '../../utils/dateTime';

export default function ProfileSummary({
  title,
  profile,
  sections,
  fields,
  loading,
  error,
  onRequestDeactivation,
}) {
  const normalizedSections = sections || (fields ? [{ fields }] : []);

  return (
    <div className="card">
      <div className="card-header d-flex align-items-center justify-content-between gap-3">
        <span>{title}</span>
        {onRequestDeactivation && <div className="flex-shrink-0">{onRequestDeactivation}</div>}
      </div>
      <div className="card-body">
        {error && <div className="text-danger small mb-2">{error}</div>}
        {loading ? (
          <div className="text-muted small">Loading…</div>
        ) : !profile ? (
          <div className="empty-state">Profile unavailable</div>
        ) : (
          <>
            <div className="profile-section-list">
              {normalizedSections.map((section, sectionIndex) => (
                <section key={section.title || sectionIndex} className="profile-section">
                  {section.title && <div className="profile-section-title">{section.title}</div>}
                  <dl className="row mb-0 small">
                    {section.fields.map(({ key, label, render }) => (
                      <Row
                        key={key}
                        label={label}
                        value={render ? render(profile[key], profile) : formatMaybeDateByField(key, profile[key])}
                      />
                    ))}
                  </dl>
                </section>
              ))}
            </div>
          </>
        )}
      </div>
    </div>
  );
}

function Row({ label, value }) {
  return (
    <>
      <dt className="col-5 text-muted fw-normal">{label}</dt>
      <dd className="col-7">{value === null || value === undefined || value === '' ? '—' : value}</dd>
    </>
  );
}
