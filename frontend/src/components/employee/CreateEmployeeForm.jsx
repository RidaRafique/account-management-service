import { useState } from 'react';
import { registerEmployee } from '../../api/authApi';
import LoadingButton from '../shared/LoadingButton';
import { ErrorAlert } from '../shared/Alerts';

const initialForm = {
  username: '',
  password: '',
  email: '',
  phoneNumber: '',
  fullName: '',
  department: '',
  jobTitle: '',
  managerId: '',
};

export default function CreateEmployeeForm({ onCreated }) {
  const [form, setForm] = useState(initialForm);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  function update(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const employee = await registerEmployee({
        ...form,
        managerId: form.managerId ? Number(form.managerId) : null,
      });
      onCreated(employee, form);
    } catch (err) {
      setError(err.message || 'Could not create employee');
    } finally {
      setLoading(false);
    }
  }

  return (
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
          <div className="col-4">
            <label className="form-label small fw-semibold">Department</label>
            <input className="form-control" value={form.department} onChange={update('department')} />
          </div>
          <div className="col-4">
            <label className="form-label small fw-semibold">Job title</label>
            <input className="form-control" value={form.jobTitle} onChange={update('jobTitle')} />
          </div>
          <div className="col-4">
            <label className="form-label small fw-semibold">Manager ID (optional)</label>
            <input className="form-control" value={form.managerId} onChange={update('managerId')} />
          </div>
        </div>

        <LoadingButton type="submit" className="btn btn-accent mt-3" loading={loading}>
          Create employee
        </LoadingButton>
      </form>
    </>
  );
}
