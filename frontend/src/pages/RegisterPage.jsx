import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { registerClient } from '../api/authApi';
import { getBranches } from '../api/clientApi';
import { ErrorAlert, SuccessAlert } from '../components/shared/Alerts';
import LoadingButton from '../components/shared/LoadingButton';

const initialForm = {
  username: '',
  password: '',
  email: '',
  phoneNumber: '',
  fullName: '',
  dateOfBirth: '',
  nationalId: '',
  addressLine1: '',
  addressLine2: '',
  city: '',
  branchCode: '',
  branchName: '',
};

export default function RegisterPage() {
  const [form, setForm] = useState(initialForm);
  const [branches, setBranches] = useState([]);
  const [branchesLoading, setBranchesLoading] = useState(true);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);

  useEffect(() => {
    getBranches()
      .then(setBranches)
      .catch(() => setBranches([]))
      .finally(() => setBranchesLoading(false));
  }, []);

  function update(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  function selectBranch(e) {
    const code = e.target.value;
    const branch = branches.find((b) => b.branchCode === code);
    setForm((f) => ({
      ...f,
      branchCode: code,
      branchName: branch ? branch.branchName : '',
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = { ...form, dateOfBirth: form.dateOfBirth || null };
      await registerClient(payload);
      setSubmitted(true);
    } catch (err) {
      setError(err.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-shell py-5">
      <div className="card auth-card" style={{ maxWidth: 560 }}>
        <div className="card-body p-4">
          <div className="page-eyebrow mb-2">New client</div>
          <h1 className="h4 mb-4">Create your account</h1>

          {submitted ? (
            <>
              <SuccessAlert message="Account created — pending employee approval." />
              <p className="text-muted small mb-4">
                An employee needs to verify your details before you can sign in. Check back
                shortly.
              </p>
              <Link to="/login" className="btn btn-accent w-100">
                Back to sign in
              </Link>
            </>
          ) : (
            <>
              <ErrorAlert message={error} />

              <form onSubmit={handleSubmit}>
                <div className="row g-3">
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Username</label>
                    <input className="form-control" value={form.username} onChange={update('username')} required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Password</label>
                    <input type="password" className="form-control" value={form.password} onChange={update('password')} required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Email</label>
                    <input type="email" className="form-control" value={form.email} onChange={update('email')} required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Phone number</label>
                    <input className="form-control" value={form.phoneNumber} onChange={update('phoneNumber')} />
                  </div>
                  <div className="col-12">
                    <label className="form-label small fw-semibold">Full name</label>
                    <input className="form-control" value={form.fullName} onChange={update('fullName')} required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Date of birth</label>
                    <input type="date" className="form-control" value={form.dateOfBirth} onChange={update('dateOfBirth')} />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">National ID</label>
                    <input className="form-control" value={form.nationalId} onChange={update('nationalId')} />
                  </div>
                  <div className="col-12">
                    <label className="form-label small fw-semibold">Address line 1</label>
                    <input className="form-control" value={form.addressLine1} onChange={update('addressLine1')} />
                  </div>
                  <div className="col-12">
                    <label className="form-label small fw-semibold">Address line 2</label>
                    <input className="form-control" value={form.addressLine2} onChange={update('addressLine2')} />
                  </div>
                  <div className="col-4">
                    <label className="form-label small fw-semibold">City</label>
                    <input className="form-control" value={form.city} onChange={update('city')} />
                  </div>
                  <div className="col-8">
                    <label className="form-label small fw-semibold">Branch</label>
                    <select
                      className="form-select"
                      value={form.branchCode}
                      onChange={selectBranch}
                      required
                      disabled={branchesLoading}
                    >
                      <option value="">
                        {branchesLoading ? 'Loading branches...' : 'Select a branch'}
                      </option>
                      {branches.map((b) => (
                        <option key={b.branchCode} value={b.branchCode}>
                          {b.branchCode} — {b.branchName}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>

                <LoadingButton type="submit" className="btn btn-accent w-100 mt-4" loading={loading}>
                  Create account
                </LoadingButton>
              </form>

              <div className="text-center small text-muted mt-4">
                Already have an account?{' '}
                <Link to="/login" className="text-decoration-none" style={{ color: 'var(--accent)' }}>
                  Sign in
                </Link>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
