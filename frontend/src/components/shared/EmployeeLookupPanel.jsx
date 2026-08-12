import { useEffect, useState } from 'react';
import StatusBadge from './StatusBadge';
import { ErrorAlert, EmptyState } from './Alerts';
import { formatDateTime } from '../../utils/dateTime';

export default function EmployeeLookupPanel({ fetchProfile, presetEmployeeId = null, onDecide }) {
  const [employeeIdInput, setEmployeeIdInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [profile, setProfile] = useState(null);
  const [looked, setLooked] = useState(false);

  async function runLookup(id) {
    if (!id) return;
    setError('');
    setLoading(true);
    setLooked(true);
    try {
      const data = await fetchProfile(id);
      setProfile(data);
    } catch (err) {
      setProfile(null);
      setError(err.message || 'Employee not found');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (presetEmployeeId) {
      setEmployeeIdInput(String(presetEmployeeId));
      runLookup(presetEmployeeId);
    }
  }, [presetEmployeeId]);

  function handleLookup(e) {
    e.preventDefault();
    runLookup(employeeIdInput);
  }

  function deriveStatus(p) {
    if (p.userStatus) return p.userStatus;
    if (p.isActive) return 'ACTIVE';
    if (p.approvedBy) return 'REJECTED';
    return 'PENDING';
  }

  async function handleDecide(decision, remarks) {
    if (!employeeIdInput) return;
    setError('');
    try {
      await onDecide(employeeIdInput, { decision, remarks });
      await runLookup(employeeIdInput);
    } catch (err) {
      setError(err.message || 'Decision failed');
    }
  }

  return (
    <div className="d-flex flex-column gap-4">
      <div className="card">
        <div className="card-header">Look up employee</div>
        <div className="card-body">
          <form className="d-flex gap-2" onSubmit={handleLookup}>
            <input
              className="form-control"
              style={{ maxWidth: 220 }}
              placeholder="Employee ID"
              value={employeeIdInput}
              onChange={(e) => setEmployeeIdInput(e.target.value)}
              inputMode="numeric"
            />
            <button className="btn btn-accent" type="submit" disabled={loading}>
              {loading ? 'Looking up…' : 'Look up'}
            </button>
          </form>
        </div>
      </div>

      {looked && <ErrorAlert message={error} />}

      {profile && (
        <div className="card">
          <div className="card-header">Profile</div>
          <div className="card-body">
            <dl className="row mb-0 small">
              <dt className="col-3 text-muted fw-normal">Employee code</dt>
              <dd className="col-9 mono">{profile.employeeCode || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Full name</dt>
              <dd className="col-9">{profile.fullName || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Username</dt>
              <dd className="col-9">{profile.username || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Email</dt>
              <dd className="col-9">{profile.email || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Phone</dt>
              <dd className="col-9">{profile.phoneNumber || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Department</dt>
              <dd className="col-9">{profile.department || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Job title</dt>
              <dd className="col-9">{profile.jobTitle || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">Status</dt>
              <dd className="col-9"><StatusBadge status={deriveStatus(profile)} /></dd>
              <dt className="col-3 text-muted fw-normal">Hired at</dt>
              <dd className="col-9">{formatDateTime(profile.hiredAt)}</dd>
              <dt className="col-3 text-muted fw-normal">Last login</dt>
              <dd className="col-9">{formatDateTime(profile.lastLoginAt)}</dd>
            </dl>
          </div>
        </div>
      )}

      {looked && !error && profile && onDecide && deriveStatus(profile) === 'PENDING' && (
        <div className="card">
          <div className="card-header">Actions</div>
          <div className="card-body">
            <ApprovalActions
              onDecide={handleDecide}
            />
          </div>
        </div>
      )}
    </div>
  );
}

function ApprovalActions({ onDecide }) {
  const [remarks, setRemarks] = useState('');
  const [loading, setLoading] = useState(false);

  async function submit(decision) {
    setLoading(true);
    try {
      await onDecide(decision, remarks);
      setRemarks('');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="d-flex flex-column gap-2">
      <textarea
        className="form-control form-control-sm"
        placeholder="Remarks (optional)"
        value={remarks}
        onChange={(e) => setRemarks(e.target.value)}
        rows={2}
      />
      <div className="d-flex gap-2">
        <button
          type="button"
          className="btn btn-sm btn-success"
          disabled={loading}
          onClick={() => submit('APPROVED')}
        >
          {loading ? 'Saving…' : 'Approve'}
        </button>
        <button
          type="button"
          className="btn btn-sm btn-outline-danger"
          disabled={loading}
          onClick={() => submit('REJECTED')}
        >
          {loading ? 'Saving…' : 'Reject'}
        </button>
      </div>
    </div>
  );
}
