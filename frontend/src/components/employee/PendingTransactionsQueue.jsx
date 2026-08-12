import { useEffect, useState } from 'react';
import DecisionActions from '../shared/DecisionActions';
import { ErrorAlert, EmptyState } from '../shared/Alerts';

export default function PendingTransactionsQueue({ fetchPending, onDecide }) {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      setTransactions((await fetchPending()) || []);
    } catch (err) {
      setError(err.message || 'Failed to load pending transactions');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  return (
    <div className="card">
      <div className="card-header">Transactions awaiting verification</div>
      <div className="card-body">
        <ErrorAlert message={error} />
        {loading ? (
          <div className="text-muted small">Loading…</div>
        ) : transactions.length === 0 ? (
          <EmptyState title="No transactions pending verification" />
        ) : (
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Reference</th>
                  <th>Client ID</th>
                  <th>Type</th>
                  <th>Amount</th>
                  <th>Currency</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {transactions.map((t) => (
                  <tr key={t.transactionId} className="rail rail-pending">
                    <td className="mono">{t.requestReference}</td>
                    <td className="mono">{t.clientId}</td>
                    <td>{t.transactionType}</td>
                    <td className="mono">{t.amount}</td>
                    <td className="mono">{t.currencyCode}</td>
                    <td>
                      <DecisionActions
                        onDecide={async ({ decision, remarks }) => {
                          try {
                            await onDecide(t.transactionId, { decision, remarks });
                            await load();
                          } catch (err) {
                            setError(err.message || 'Action failed');
                          }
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
