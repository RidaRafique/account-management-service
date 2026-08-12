import { useEffect, useState } from 'react';
import {
  getPendingAccountDeactivations,
  approveAccountDeactivation,
} from '../../api/employeeApi';
import StatusBadge from '../shared/StatusBadge';
import Money from '../shared/Money';
import DeactivationActionModal from '../shared/DeactivationActionModal';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function PendingAccountDeactivationsQueue({ userId }) {
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedAccount, setSelectedAccount] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);

  async function loadQueue() {
    setError('');
    setLoading(true);
    try {
      const data = await getPendingAccountDeactivations();
      setAccounts(data || []);
    } catch (err) {
      setError(err.message || 'Failed to load pending account deactivations');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadQueue();
  }, []);

  async function handleApprove(remarks) {
    if (!selectedAccount) return;
    await approveAccountDeactivation(selectedAccount.accountId, {
      decision: 'APPROVED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedAccount(null);
  }

  async function handleReject(remarks) {
    if (!selectedAccount) return;
    await approveAccountDeactivation(selectedAccount.accountId, {
      decision: 'REJECTED',
      remarks,
      reviewedBy: Number(userId),
    });
    await loadQueue();
    setIsModalOpen(false);
    setSelectedAccount(null);
  }

  function openModal(account) {
    setSelectedAccount(account);
    setIsModalOpen(true);
  }

  if (loading) {
    return <div className="text-muted small">Loading pending account deactivations…</div>;
  }

  if (accounts.length === 0) {
    return (
      <EmptyState
        title="No pending account deactivations"
        hint="All account deactivation requests have been processed."
      />
    );
  }

  return (
    <>
      <div className="card">
        <div className="card-header">Account deactivation requests</div>
        <div className="card-body">
          <ErrorAlert message={error} />
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Account</th>
                  <th>Type</th>
                  <th>Balance</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {accounts.map((account) => (
                  <tr key={account.accountId} className="rail rail-pending">
                    <td className="mono">{account.accountNumber}</td>
                    <td>{account.accountType}</td>
                    <td>
                      <Money amount={account.availableBalance} currencyCode={account.currencyCode} />
                    </td>
                    <td>
                      <StatusBadge status="DEACTIVATION_PENDING" />
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        type="button"
                        className="btn btn-sm btn-link"
                        onClick={() => openModal(account)}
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
          setSelectedAccount(null);
        }}
        title="Review Account Deactivation Request"
        entityName={selectedAccount?.accountNumber || 'Account'}
        actionType="decide"
        onApprove={handleApprove}
        onReject={handleReject}
      />
    </>
  );
}
