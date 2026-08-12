import { useEffect, useState } from 'react';
import StatusBadge from '../shared/StatusBadge';
import DecisionActions from '../shared/DecisionActions';
import { ErrorAlert, EmptyState } from '../shared/Alerts';
import DeactivationActionModal from '../shared/DeactivationActionModal';


function deriveStatus(employee) {
  if (employee.userStatus) return employee.userStatus;
  if (employee.isActive) return 'ACTIVE';
  if (employee.approvedBy) return 'REJECTED';
  return 'PENDING';
}

export default function EmployeeDirectoryTable({ fetchAll, onDecide, onDirectDeactivate, onSelect, selectedEmployeeId, filterStatus }) {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deactivatingId, setDeactivatingId] = useState(null);
  const [deactError, setDeactError] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      setEmployees((await fetchAll()) || []);
    } catch (err) {
      setError(err.message || 'Failed to load employees');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="card">
      <div className="card-header">All employees</div>
        <div className="card-body">
        <ErrorAlert message={error} />
        {loading ? (
          <div className="text-muted small">Loading…</div>
        ) : employees.length === 0 ? (
          <EmptyState title="No employees yet" />
        ) : (
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Employee code</th>
                  <th>Department</th>
                  <th>Job title</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {employees.filter((e) => {
                  if (filterStatus && deriveStatus(e) !== filterStatus) return false;
                  return true;
                }).map((e) => {
                  const status = deriveStatus(e);
                  const isDeactivating = deactivatingId === e.employeeId;
                  return (
                    <tr
                      key={e.employeeId}
                      className={`rail rail-${status.toLowerCase()} ${
                        String(selectedEmployeeId) === String(e.employeeId) ? 'table-active' : ''
                      }`}
                      style={{ cursor: onSelect ? 'pointer' : undefined }}
                      onClick={() => onSelect && onSelect(e.employeeId)}
                    >
                      <td className="mono">{e.employeeCode}</td>
                      <td>{e.department || '—'}</td>
                      <td>{e.jobTitle || '—'}</td>
                      <td><StatusBadge status={status} /></td>
                      <td onClick={(e) => e.stopPropagation()}>
                        {onDirectDeactivate ? (
                          status === 'ACTIVE' && e.userStatus !== 'DEACTIVATION_PENDING' ? (
                            <>
                              <button
                                type="button"
                                className="btn btn-sm btn-outline-danger"
                                onClick={() => {
                                  setDeactError('');
                                  setDeactivatingId(e.employeeId);
                                }}
                              >
                                Deactivate
                              </button>
                              <DeactivationActionModal
                                isOpen={isDeactivating}
                                onClose={() => {
                                  setDeactivatingId(null);
                                  setDeactError('');
                                }}
                                title="Direct Employee Deactivation"
                                entityName={e.employeeCode}
                                actionType="direct"
                                onDirectDeactivate={async (remarks) => {
                                  setDeactError('');
                                  try {
                                    await onDirectDeactivate(e.employeeId, { remarks });
                                    await load();
                                  } catch (err) {
                                    setDeactError(err.message || 'Failed to deactivate employee');
                                    throw err;
                                  }
                                }}
                                error={deactError}
                              />
                            </>
                          ) : (
                            <span className="text-muted small">
                              {e.userStatus === 'DEACTIVATION_PENDING' ? 'Deactivation pending' : 'No action'}
                            </span>
                          )
                        ) : status === 'PENDING' ? (
                          <DecisionActions
                            onDecide={async ({ decision, remarks }) => {
                              await onDecide(e.employeeId, { decision, remarks });
                              await load();
                            }}
                          />
                        ) : (
                          <span className="text-muted small">No action</span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
