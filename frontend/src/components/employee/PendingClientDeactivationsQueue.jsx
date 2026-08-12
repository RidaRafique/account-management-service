import { useEffect, useState } from 'react';
import {
  getPendingClientDeactivations,
  approveClientDeactivation,
} from '../../api/employeeApi';
import StatusBadge from '../shared/StatusBadge';
import DeactivationActionModal from '../shared/DeactivationActionModal';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function PendingClientDeactivationsQueue({ userId }) {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedClient, setSelectedClient] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  async function loadQueue() {
    setError('');
    setLoading(true);
    try {
      const data = await getPendingClientDeactivations();
      setClients(data || []);
    } catch (err) {
      setError(err.message || 'Failed to load pending client deactivations');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadQueue();
  }, []);

  async function handleApprove(remarks) {
    if (!selectedClient) return;
    await approveClientDeactivation(selectedClient.clientId, {
      decision: 'APPROVED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedClient(null);
  }

  async function handleReject(remarks) {
    if (!selectedClient) return;
    await approveClientDeactivation(selectedClient.clientId, {
      decision: 'REJECTED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedClient(null);
  }

  function openModal(client) {
    setSelectedClient(client);
    setIsModalOpen(true);
  }

  if (loading) {
    return <div className="text-muted small">Loading pending client deactivations…</div>;
  }

  if (clients.length === 0) {
    return (
      <EmptyState
        title="No pending client deactivations"
        hint="All client deactivation requests have been processed."
      />
    );
  }

  return (
    <>
      <div className="card">
        <div className="card-header">Client deactivation requests</div>
        <div className="card-body">
          <ErrorAlert message={error} />
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Client</th>
                  <th>Email</th>
                  <th>KYC Status</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {clients.map((client) => (
                  <tr key={client.clientId} className="rail rail-pending">
                    <td>{client.fullName}</td>
                    <td>{client.email}</td>
                    <td>
                      <StatusBadge status={client.kycStatus} />
                    </td>
                    <td>
                      <StatusBadge status="DEACTIVATION_PENDING" />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-sm btn-link"
                        onClick={() => openModal(client)}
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
          setSelectedClient(null);
        }}
        title="Review Client Deactivation Request"
        entityName={selectedClient?.fullName || 'Client'}
        actionType="decide"
        onApprove={handleApprove}
        onReject={handleReject}
      />
    </>
  );
}
