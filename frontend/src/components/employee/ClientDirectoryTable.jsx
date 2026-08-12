import { useEffect, useState } from 'react';
import StatusBadge from '../shared/StatusBadge';
import DecisionActions from '../shared/DecisionActions';
import DeactivationActionModal from '../shared/DeactivationActionModal';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function ClientDirectoryTable({ fetchAll, onDecide, onDirectDeactivate, onSelect, selectedClientId, filterStatus }) {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [deactivatingId, setDeactivatingId] = useState(null);
  const [deactError, setDeactError] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      setClients((await fetchAll()) || []);
    } catch (err) {
      setError(err.message || 'Failed to load clients');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="card">
      <div className="card-header">All clients</div>
      <div className="card-body">
        <ErrorAlert message={error} />
        {loading ? (
          <div className="text-muted small">Loading…</div>
        ) : clients.length === 0 ? (
          <EmptyState title="No clients yet" />
        ) : (
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Client ID</th>
                  <th>City</th>
                  <th>Branch</th>
                  <th>KYC status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {clients.filter((c) => !filterStatus || c.kycStatus === filterStatus).map((c) => (
                  <tr
                    key={c.clientId}
                    className={`rail rail-${c.kycStatus?.toLowerCase()} ${
                      String(selectedClientId) === String(c.clientId) ? 'table-active' : ''
                    }`}
                    style={{ cursor: onSelect ? 'pointer' : undefined }}
                    onClick={() => onSelect && onSelect(c.clientId)}
                  >
                    <td className="mono">{c.clientId}</td>
                    <td>{c.city || '—'}</td>
                    <td>{c.branchName || '—'}</td>
                    <td><StatusBadge status={c.kycStatus} /></td>
                    <td onClick={(e) => e.stopPropagation()}>
                      {onDirectDeactivate ? (
                        c.kycStatus === 'VERIFIED' && c.userStatus === 'ACTIVE' ? (
                          <>
                            <button
                              type="button"
                              className="btn btn-sm btn-outline-danger"
                              onClick={() => {
                                setDeactError('');
                                setDeactivatingId(c.clientId);
                              }}
                            >
                              Deactivate
                            </button>
                            <DeactivationActionModal
                              isOpen={deactivatingId === c.clientId}
                              onClose={() => {
                                setDeactivatingId(null);
                                setDeactError('');
                              }}
                              title="Direct Client Deactivation"
                              entityName={c.clientId}
                              actionType="direct"
                              onDirectDeactivate={async (remarks) => {
                                setDeactError('');
                                try {
                                  await onDirectDeactivate(c.clientId, { remarks });
                                  await load();
                                } catch (err) {
                                  setDeactError(err.message || 'Failed to deactivate client');
                                  throw err;
                                }
                              }}
                              error={deactError}
                            />
                          </>
                        ) : (
                          <span className="text-muted small">
                            {c.userStatus === 'DEACTIVATION_PENDING' ? 'Deactivation pending' : 'No action'}
                          </span>
                        )
                      ) : c.kycStatus === 'PENDING' ? (
                        <DecisionActions
                          onDecide={async ({ decision, remarks }) => {
                            await onDecide(c.clientId, { decision, remarks });
                            await load();
                          }}
                        />
                      ) : (
                        <span className="text-muted small">No action</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
