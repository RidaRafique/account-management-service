import { useEffect, useState } from 'react';
import StatusBadge from './StatusBadge';
import Money from './Money';
import DecisionActions from './DecisionActions';
import { ErrorAlert, EmptyState } from './Alerts';


export default function ClientLookupPanel({
  fetchProfile,
  fetchAccounts,
  fetchTransactions,
  onAccountDecision,
  onTransactionDecision,
  transactionActionStatuses = [],
  presetClientId = null,
}) {
  const [clientIdInput, setClientIdInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [profile, setProfile] = useState(null);
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [looked, setLooked] = useState(false);

  async function runLookup(id) {
    if (!id) return;
    setError('');
    setLoading(true);
    setLooked(true);
    try {
      const [profileRes, accountsRes, txnRes] = await Promise.all([
        fetchProfile(id),
        fetchAccounts(id),
        fetchTransactions(id),
      ]);
      setProfile(profileRes);
      setAccounts(accountsRes || []);
      setTransactions(txnRes || []);
    } catch (err) {
      setProfile(null);
      setAccounts([]);
      setTransactions([]);
      setError(err.message || 'Client not found');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (presetClientId) {
      setClientIdInput(String(presetClientId));
      runLookup(presetClientId);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [presetClientId]);

  function handleLookup(e) {
    e.preventDefault();
    runLookup(clientIdInput);
  }

  async function refresh() {
    if (!clientIdInput) return;
    const [accountsRes, txnRes] = await Promise.all([
      fetchAccounts(clientIdInput),
      fetchTransactions(clientIdInput),
    ]);
    setAccounts(accountsRes || []);
    setTransactions(txnRes || []);
  }

  return (
    <div className="d-flex flex-column gap-4">
      <div className="card">
        <div className="card-header">Look up client</div>
        <div className="card-body">
          <form className="d-flex gap-2" onSubmit={handleLookup}>
            <input
              className="form-control"
              style={{ maxWidth: 220 }}
              placeholder="Client ID"
              value={clientIdInput}
              onChange={(e) => setClientIdInput(e.target.value)}
              inputMode="numeric"
            />
            <button className="btn btn-accent" type="submit" disabled={loading}>
              {loading ? 'Looking up…' : 'Look up'}
            </button>
          </form>
        </div>
      </div>

      {looked && <ErrorAlert message={error} />}

      {profile && (
        <div className="card">
          <div className="card-header">Profile</div>
          <div className="card-body">
            <dl className="row mb-0 small">
              <dt className="col-3 text-muted fw-normal">Username</dt>
              <dd className="col-9">{profile.username || '—'}</dd>
              <dt className="col-3 text-muted fw-normal">KYC status</dt>
              <dd className="col-9"><StatusBadge status={profile.kycStatus} /></dd>
              <dt className="col-3 text-muted fw-normal">City / Branch</dt>
              <dd className="col-9">{profile.city || '—'} &middot; {profile.branchName || '—'}</dd>
            </dl>
          </div>
        </div>
      )}

      {looked && !error && (
        <div className="card">
          <div className="card-header">Accounts</div>
          <div className="card-body">
            {accounts.length === 0 ? (
              <EmptyState title="No accounts for this client" />
            ) : (
              <div className="table-responsive">
                <table className="table table-ledger mb-0">
                  <thead>
                    <tr>
                      <th>Account</th>
                      <th>Type</th>
                      <th>Balance</th>
                      <th>Status</th>
                      {onAccountDecision && <th>Action</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {accounts.map((a) => (
                      <tr key={a.accountId} className={`rail rail-${a.status?.toLowerCase()}`}>
                        <td className="mono">{a.accountNumber}</td>
                        <td>{a.accountType}</td>
                        <td><Money amount={a.availableBalance} currencyCode={a.currencyCode} /></td>
                        <td><StatusBadge status={a.status} /></td>
                        {onAccountDecision && (
                          <td>
                            {a.status === 'PENDING' ? (
                              <DecisionActions
                                onDecide={async ({ decision, remarks }) => {
                                  await onAccountDecision(a.accountId, { decision, remarks });
                                  await refresh();
                                }}
                              />
                            ) : (
                              <span className="text-muted small">No action</span>
                            )}
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}

      {looked && !error && (
        <div className="card">
          <div className="card-header">Transactions</div>
          <div className="card-body">
            {transactions.length === 0 ? (
              <EmptyState title="No transactions for this client" />
            ) : (
              <div className="table-responsive">
                <table className="table table-ledger mb-0">
                  <thead>
                    <tr>
                      <th>Reference</th>
                      <th>Type</th>
                      <th>Amount</th>
                      <th>Status</th>
                      {onTransactionDecision && <th>Action</th>}
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map((t) => (
                      <tr key={t.transactionId} className={`rail rail-${t.status?.toLowerCase()}`}>
                        <td className="mono">{t.requestReference}</td>
                        <td>{t.transactionType}</td>
                        <td><Money amount={t.amount} currencyCode={t.currencyCode} /></td>
                        <td><StatusBadge status={t.status} /></td>
                        {onTransactionDecision && (
                          <td>
                            {transactionActionStatuses.includes(t.status) ? (
                              <DecisionActions
                                onDecide={async ({ decision, remarks }) => {
                                  await onTransactionDecision(t.transactionId, { decision, remarks });
                                  await refresh();
                                }}
                              />
                            ) : (
                              <span className="text-muted small">No action</span>
                            )}
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
