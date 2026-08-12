import { useState } from 'react';
import { Link } from 'react-router-dom';
import CreateEmployeeForm from '../components/employee/CreateEmployeeForm';
import { SuccessAlert } from '../components/shared/Alerts';

export default function EmployeeOnboardingPage() {
  const [submitted, setSubmitted] = useState(null); 

  function handleCreated(employee) {
    setSubmitted(employee);
  }

  return (
    <div className="auth-shell py-5">
      <div className="card auth-card" style={{ maxWidth: 620 }}>
        <div className="card-body p-4">
          <div className="page-eyebrow mb-2">Employee onboarding</div>
          <h1 className="h4 mb-2">Create an employee account</h1>

          {submitted ? (
            <>
              <SuccessAlert message="Account created — pending admin approval." />
              <p className="text-muted small mb-4">
                Your employee code is <span className="mono">{submitted.employeeCode}</span>.
                An admin needs to approve your account before you can sign in — check back
                shortly, or ask an admin to review the pending queue.
              </p>
              <Link to="/login" className="btn btn-accent w-100">
                Back to sign in
              </Link>
            </>
          ) : (
            <>
              <p className="text-muted small mb-4">
                For staff opening client accounts and verifying transactions. Your account
                needs admin approval before you can sign in.
              </p>

              <CreateEmployeeForm onCreated={handleCreated} />

              <div className="text-center small text-muted mt-4">
                <Link to="/login" className="text-decoration-none" style={{ color: 'var(--accent)' }}>
                  Back to sign in
                </Link>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
