import { useEffect, useState } from 'react';
import DecisionActions from '../shared/DecisionActions';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function PendingAccountsQueue({ fetchPending, onDecide }) {
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      setAccounts((await fetchPending()) || []);
    } catch (err) {
      setError(err.message || 'Failed to load pending accounts');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="card">
      <div className="card-header">Accounts awaiting approval</div>
      <div className="card-body">
        <ErrorAlert message={error} />
        {loading ? (
          <div className="text-muted small">Loading…</div>
        ) : accounts.length === 0 ? (
          <EmptyState title="No accounts pending review" />
        ) : (
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Account</th>
                  <th>Client ID</th>
                  <th>Type</th>
                  <th>Currency</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {accounts.map((a) => (
                  <tr key={a.accountId} className="rail rail-pending">
                    <td className="mono">{a.accountNumber}</td>
                    <td className="mono">{a.clientId}</td>
                    <td>{a.accountType}</td>
                    <td className="mono">{a.currencyCode}</td>
                    <td>
                      <DecisionActions
                        onDecide={async ({ decision, remarks }) => {
                          await onDecide(a.accountId, { decision, remarks });
                          await load();
                        }}
                      />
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
