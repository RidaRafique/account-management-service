import { useEffect, useState } from 'react';
import {
  getPendingEmployeeDeactivations,
  approveEmployeeDeactivation,
} from '../../api/adminApi';
import StatusBadge from '../shared/StatusBadge';
import DeactivationActionModal from '../shared/DeactivationActionModal';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function PendingEmployeeDeactivationsQueue({ userId }) {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  async function loadQueue() {
    setError('');
    setLoading(true);
    try {
      const data = await getPendingEmployeeDeactivations();
      setEmployees(data || []);
    } catch (err) {
      setError(err.message || 'Failed to load pending deactivations');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadQueue();
  }, []);

  async function handleApprove(remarks) {
    if (!selectedEmployee) return;
    await approveEmployeeDeactivation(selectedEmployee.employeeId, {
      decision: 'APPROVED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedEmployee(null);
  }

  async function handleReject(remarks) {
    if (!selectedEmployee) return;
    await approveEmployeeDeactivation(selectedEmployee.employeeId, {
      decision: 'REJECTED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedEmployee(null);
  }

  function openModal(employee) {
    setSelectedEmployee(employee);
    setIsModalOpen(true);
  }

  if (loading) {
    return <div className="text-muted small">Loading pending deactivations…</div>;
  }

  if (employees.length === 0) {
    return <EmptyState title="No pending deactivations" hint="All employee deactivation requests have been processed." />;
  }

  return (
    <>
      <div className="card">
        <div className="card-header">Employee deactivation requests</div>
        <div className="card-body">
          <ErrorAlert message={error} />
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Employee</th>
                  <th>Code</th>
                  <th>Department</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {employees.map((emp) => (
                  <tr key={emp.employeeId} className="rail rail-pending">
                    <td>{emp.fullName}</td>
                    <td className="mono">{emp.employeeCode}</td>
                    <td>{emp.department}</td>
                    <td>
                      <StatusBadge status="DEACTIVATION_PENDING" />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-sm btn-link"
                        onClick={() => openModal(emp)}
                      >
                        Review
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <DeactivationActionModal
        isOpen={isModalOpen}
        onClose={() => {
          setIsModalOpen(false);
          setSelectedEmployee(null);
        }}
        title="Review Employee Deactivation Request"
        entityName={selectedEmployee?.fullName || 'Employee'}
        actionType="decide"
        onApprove={handleApprove}
        onReject={handleReject}
      />
    </>
  );
}
