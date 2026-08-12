import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../api/authApi';
import { useAuth } from '../context/AuthContext';
import { ErrorAlert } from '../components/shared/Alerts';
import LoadingButton from '../components/shared/LoadingButton';

const HOME_BY_ROLE = { CLIENT: '/client', EMPLOYEE: '/employee', ADMIN: '/admin' };

export default function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { loginAs } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const sessionUser = await login({ username, password });
      if (!sessionUser) throw new Error('Invalid username or password');
      loginAs(sessionUser);
      navigate(HOME_BY_ROLE[sessionUser.role] || '/login');
    } catch (err) {
      setError(err.message || 'Invalid username or password');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-shell">
      <div className="card auth-card">
        <div className="card-body p-4">
          <div className="page-eyebrow mb-2">Sign in</div>
          <h1 className="h4 mb-4">Account Management Console</h1>

          <ErrorAlert message={error} />

          <form onSubmit={handleSubmit}>
            <div className="mb-3">
              <label className="form-label small fw-semibold">Username</label>
              <input
                className="form-control"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                autoFocus
                required
              />
            </div>
            <div className="mb-4">
              <label className="form-label small fw-semibold">Password</label>
              <input
                type="password"
                className="form-control"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
            <LoadingButton
              type="submit"
              className="btn btn-accent w-100"
              loading={loading}
            >
              Sign in
            </LoadingButton>
          </form>

          <div className="text-center small text-muted mt-4">
            New client?{' '}
            <Link to="/register" className="text-decoration-none" style={{ color: 'var(--accent)' }}>
              Register an account
            </Link>
          </div>
          <div className="text-center small text-muted mt-2">
            New employee?{' '}
            <Link to="/employee-onboarding" className="text-decoration-none" style={{ color: 'var(--accent)' }}>
              Create an employee account
            </Link>
          </div>
          <div className="text-center small text-muted mt-2">
            Admins are seeded directly in the database — there's no self-service admin signup.
          </div>
        </div>
      </div>
    </div>
  );
}
