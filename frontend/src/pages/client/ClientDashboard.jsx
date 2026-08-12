import { useEffect, useState, useCallback } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  getMyProfile,
  getClientAccounts,
  getClientTransactionHistory,
  createTransaction,
  getTransferRecipients,
  requestAccount,
  requestClientDeactivation,
  requestAccountDeactivation,
} from '../../api/clientApi';
import StatusBadge from '../../components/shared/StatusBadge';
import Money from '../../components/shared/Money';
import LoadingButton from '../../components/shared/LoadingButton';
import { ErrorAlert, SuccessAlert, EmptyState } from '../../components/shared/Alerts';
import AppSidebar from '../../components/layout/AppSidebar';
import MetricCard from '../../components/shared/MetricCard';
import ProfileSummary from '../../components/shared/ProfileSummary';
import ProfileDeactivationButton from '../../components/shared/ProfileDeactivationButton';
import { formatDateTime } from '../../utils/dateTime';

const TXN_TYPES = ['DEPOSIT', 'WITHDRAWAL', 'TRANSFER'];
const ACCOUNT_TYPES = ['SAVINGS', 'CURRENT', 'LOAN', 'WALLET'];

const PROFILE_SECTIONS = [
  {
    title: 'Personal Information',
    fields: [
      { key: 'fullName', label: 'Name' },
      { key: 'clientId', label: 'Client ID' },
      { key: 'username', label: 'Username' },
      { key: 'email', label: 'Email' },
      { key: 'phoneNumber', label: 'Phone' },
      { key: 'nationalId', label: 'National ID' },
      { key: 'dateOfBirth', label: 'Date of birth' },
    ],
  },
  {
    title: 'Verification & Location',
    fields: [
      { key: 'kycStatus', label: 'KYC status', render: (v) => <StatusBadge status={v} /> },
      { key: 'addressLine1', label: 'Address' },
      { key: 'city', label: 'City' },
      { key: 'branchName', label: 'Branch' },
    ],
  },
];

export default function ClientDashboard() {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const clientId = user.userId;

  const [tab, setTab] = useState('overview');
  const [profile, setProfile] = useState(null);
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setError('');
    try {
      const [profileRes, accountsRes, txnRes] = await Promise.all([
        getMyProfile(),
        getClientAccounts(clientId),
        getClientTransactionHistory(clientId),
      ]);
      setProfile(profileRes);
      setAccounts(accountsRes || []);
      setTransactions(txnRes || []);
    } catch (err) {
      setError(err.message || 'Failed to load your account data');
    } finally {
      setLoading(false);
    }
  }, [clientId]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    if (location.state?.openProfile) {
      setTab('profile');
      navigate(location.pathname, { replace: true, state: null });
    }
  }, [location.pathname, location.state, navigate]);

  if (loading) {
    return (
      <div className="container-fluid px-4 py-5 text-center text-muted">
        <span className="spinner-border spinner-border-sm me-2" /> Loading your account…
      </div>
    );
  }

  const activeAccountCount = accounts.filter((a) => a.status === 'ACTIVE').length;
  const pendingAccountCount = accounts.filter((a) => a.status === 'PENDING').length;
  const pendingTransactionCount = transactions.filter((t) => (t.status || '').startsWith('PENDING')).length;
  const completedTransactionCount = transactions.filter((t) => t.status === 'COMPLETED').length;
  const pendingAccounts = accounts.filter((a) => a.status === 'PENDING');
  const pendingTransactions = transactions.filter((t) => (t.status || '').startsWith('PENDING'));
  const lastTxnDate = transactions
    .filter((t) => t.status === 'COMPLETED' && t.executedAt)
    .sort((a, b) => new Date(b.executedAt) - new Date(a.executedAt))[0]?.executedAt;
  const accountDiversity = new Set(accounts.filter((a) => a.status === 'ACTIVE').map((a) => a.accountType)).size;
  const totalPendingWork = pendingAccountCount + pendingTransactionCount;

  const NAV_ITEMS = [
    { key: 'overview', label: 'Overview' },
    { key: 'accounts', label: 'Accounts', count: pendingAccountCount },
    { key: 'transactions', label: 'Transactions', count: pendingTransactionCount },
  ];

  return (
    <div className="container-fluid px-4 py-4">
      <div className="dashboard-shell">
        <AppSidebar items={NAV_ITEMS} activeKey={tab} onSelect={setTab} />

        <div className="dashboard-main">
          <div className="page-header">
            <div className="page-eyebrow">Client</div>
            <h1 className="h3 mb-0">Welcome, {user.fullName}</h1>
          </div>

          <ErrorAlert message={error} />

          {tab === 'overview' && (
            <div className="overview-stack">
              <div className="overview-hero-grid">
                <MetricCard
                  label="Active accounts"
                  value={activeAccountCount}
                  tone="emerald"
                  hint="Available for transactions"
                />
                <MetricCard
                  label="Pending requests"
                  value={totalPendingWork}
                  tone="amber"
                  hint="Accounts and transactions in review"
                />
                <MetricCard
                  label="Completed transactions"
                  value={completedTransactionCount}
                  hint="Successfully processed"
                />
              </div>

              <div className="overview-panels">
                <div className="card overview-panel">
                  <div className="card-header">Statistics</div>
                  <div className="card-body">
                    <div className="overview-kpi-list">
                      <div className="overview-kpi-item"><span>Pending accounts</span><strong className="mono">{pendingAccountCount}</strong></div>
                      <div className="overview-kpi-item"><span>Pending transactions</span><strong className="mono">{pendingTransactionCount}</strong></div>
                      <div className="overview-kpi-item"><span>Last transaction</span><strong className="mono">{lastTxnDate ? formatDateTime(lastTxnDate) : '—'}</strong></div>
                      <div className="overview-kpi-item"><span>Account diversity</span><strong className="mono">{accountDiversity}</strong></div>
                    </div>
                    <div className="small text-muted mt-2">
                      {accountDiversity === 0
                        ? 'No active account types yet.'
                        : accounts
                          .filter((a) => a.status === 'ACTIVE')
                          .map((a) => a.accountType)
                          .filter((v, i, arr) => arr.indexOf(v) === i)
                          .join(' · ')}
                    </div>
                  </div>
                </div>

                <div className="card overview-panel">
                  <div className="card-header">Pending tasks</div>
                  <div className="card-body d-flex flex-column gap-3">
                    <div>
                      <div className="small text-muted mb-2">Accounts awaiting approval</div>
                      {pendingAccounts.length === 0 ? (
                        <div className="small text-muted">No account requests pending.</div>
                      ) : (
                        <div className="overview-token-row">
                          {pendingAccounts.slice(0, 4).map((account) => (
                            <span key={account.accountId} className="overview-token mono">{account.accountNumber}</span>
                          ))}
                        </div>
                      )}
                    </div>

                    <div>
                      <div className="small text-muted mb-2">Transactions awaiting review</div>
                      {pendingTransactions.length === 0 ? (
                        <div className="small text-muted">No transactions in review.</div>
                      ) : (
                        <div className="overview-token-row">
                          {pendingTransactions.slice(0, 4).map((transaction) => (
                            <span key={transaction.transactionId} className="overview-token mono">{transaction.requestReference || transaction.transactionId}</span>
                          ))}
                        </div>
                      )}
                    </div>

                    <div className="d-flex gap-2 flex-wrap">
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('accounts')}>
                        Manage accounts
                      </button>
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('transactions')}>
                        Manage transactions
                      </button>
                    </div>
                  </div>
                </div>
              </div>

            </div>
          )}

          {tab === 'profile' && (
            <ProfileSummary
              title="Your profile"
              profile={profile}
              sections={PROFILE_SECTIONS}
              onRequestDeactivation={
                profile?.status === 'ACTIVE' ? (
                  <ProfileDeactivationButton
                    entityType="client"
                    entityName={profile?.fullName || 'Client'}
                    onRequest={() => requestClientDeactivation()}
                    status={profile?.status}
                  />
                ) : null
              }
            />
          )}

          {tab === 'accounts' && (
            <div className="d-flex flex-column gap-4">
              <AccountsCard
                accounts={accounts}
                onRequestAccountDeactivation={async (accountId) => {
                  try {
                    await requestAccountDeactivation(accountId);
                    setError('');
                    alert('Account deactivation requested successfully.');
                    await load();
                  } catch (err) {
                    setError(err.message || 'Failed to request account deactivation');
                  }
                }}
              />
              <RequestAccountCard clientId={clientId} onCreated={load} />
            </div>
          )}

          {tab === 'transactions' && (
            <div className="d-flex flex-column gap-4">
              <NewTransactionCard accounts={accounts} clientId={clientId} onCreated={load} />
              <TransactionHistoryCard transactions={transactions} />
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function AccountsCard({ accounts, onRequestAccountDeactivation }) {
  return (
    <div className="card">
      <div className="card-header">Your accounts</div>
      <div className="card-body">
        {accounts.length === 0 ? (
          <EmptyState
            title="No accounts yet"
            hint="Request one below — an employee will review it."
          />
        ) : (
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
                {accounts.map((a) => (
                  <tr key={a.accountId} className={`rail rail-${a.status?.toLowerCase()}`}>
                    <td className="mono">{a.accountNumber}</td>
                    <td>{a.accountType}</td>
                    <td><Money amount={a.availableBalance} currencyCode={a.currencyCode} /></td>
                    <td><StatusBadge status={a.status} /></td>
                    <td style={{ textAlign: 'right' }}>
                      {a.status === 'ACTIVE' && (
                        <button
                          type="button"
                          className="btn btn-sm btn-link text-danger"
                          onClick={() => onRequestAccountDeactivation(a.accountId)}
                          title="Request deactivation"
                        >
                          Deactivate
                        </button>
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

function RequestAccountCard({ clientId, onCreated }) {
  const [accountType, setAccountType] = useState('SAVINGS');
  const [currencyCode, setCurrencyCode] = useState('PKR');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      const account = await requestAccount({
        clientId: Number(clientId),
        accountType,
        currencyCode,
      });
      setSuccess(`Account requested (${account.accountNumber}) — pending employee approval.`);
      onCreated();
    } catch (err) {
      setError(err.message || 'Could not request account');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="card">
      <div className="card-header">Request a new account</div>
      <div className="card-body">
        <ErrorAlert message={error} />
        <SuccessAlert message={success} />

        <form onSubmit={handleSubmit} className="d-flex gap-3 align-items-end flex-wrap">
          <div>
            <label className="form-label small fw-semibold">Account type</label>
            <select className="form-select" value={accountType} onChange={(e) => setAccountType(e.target.value)}>
              {ACCOUNT_TYPES.map((t) => (
                <option key={t} value={t}>{t}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="form-label small fw-semibold">Currency</label>
            <input
              className="form-control"
              style={{ width: 100 }}
              value={currencyCode}
              onChange={(e) => setCurrencyCode(e.target.value.toUpperCase())}
              maxLength={3}
              required
            />
          </div>
          <LoadingButton type="submit" className="btn btn-accent" loading={loading}>
            Request account
          </LoadingButton>
        </form>
      </div>
    </div>
  );
}

function NewTransactionCard({ accounts, clientId, onCreated }) {
  const activeAccounts = accounts.filter((a) => a.status === 'ACTIVE');
  const [type, setType] = useState('DEPOSIT');
  const [fromAccountId, setFromAccountId] = useState('');
  const [toAccountId, setToAccountId] = useState('');
  const [toAccountNumber, setToAccountNumber] = useState('');
  const [transferRecipients, setTransferRecipients] = useState([]);
  const [recipientsLoading, setRecipientsLoading] = useState(false);
  const [recipientType, setRecipientType] = useState('saved');
  const [searchQuery, setSearchQuery] = useState('');
  const [amount, setAmount] = useState('');
  const [currencyCode, setCurrencyCode] = useState('PKR');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

   useEffect(() => {
     if (type === 'TRANSFER') {
       setRecipientsLoading(true);
       setRecipientType('saved');
       setSearchQuery('');
       getTransferRecipients(Number(clientId))
         .then(setTransferRecipients)
         .catch(() => setTransferRecipients([]))
         .finally(() => setRecipientsLoading(false));
     } else {
       setTransferRecipients([]);
     }
   }, [type, clientId]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);
    try {
      await createTransaction({
        clientId: Number(clientId),
        requestedBy: Number(clientId),
        transactionType: type,
        fromAccountId: fromAccountId ? Number(fromAccountId) : null,
        toAccountId: type !== 'TRANSFER' && toAccountId ? Number(toAccountId) : null,
        toAccountNumber: type === 'TRANSFER' ? toAccountNumber || null : null,
        amount: Number(amount),
        currencyCode,
      });
      setSuccess('Transaction request submitted — pending employee verification.');
      setAmount('');
      onCreated();
    } catch (err) {
      setError(err.message || 'Could not submit transaction');
    } finally {
      setLoading(false);
    }
  }

  if (activeAccounts.length === 0) {
    return (
      <div className="card">
        <div className="card-header">New transaction</div>
        <div className="card-body">
          <EmptyState
            title="No active accounts"
            hint="You need at least one ACTIVE account before requesting a transaction."
          />
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <div className="card-header">New transaction</div>
      <div className="card-body">
        <ErrorAlert message={error} />
        <SuccessAlert message={success} />

        <form onSubmit={handleSubmit}>
          <div className="row g-3 align-items-start">
            <div className="col-md-2">
              <label className="form-label small fw-semibold">Type</label>
              <select className="form-select" value={type} onChange={(e) => setType(e.target.value)}>
                {TXN_TYPES.map((t) => (
                  <option key={t} value={t}>{t}</option>
                ))}
              </select>
            </div>

            {type === 'DEPOSIT' && (
              <div className="col-md-4">
                <label className="form-label small fw-semibold">To account</label>
                <select className="form-select" value={toAccountId} onChange={(e) => setToAccountId(e.target.value)} required>
                  <option value="">Select…</option>
                  {activeAccounts.map((a) => (
                    <option key={a.accountId} value={a.accountId}>{a.accountNumber}</option>
                  ))}
                </select>
              </div>
            )}

            {(type === 'WITHDRAWAL' || type === 'TRANSFER') && (
              <div className="col-md-4">
                <label className="form-label small fw-semibold">From account</label>
                <select className="form-select" value={fromAccountId} onChange={(e) => setFromAccountId(e.target.value)} required>
                  <option value="">Select…</option>
                  {activeAccounts.map((a) => (
                    <option key={a.accountId} value={a.accountId}>{a.accountNumber}</option>
                  ))}
                </select>
              </div>
            )}

            <div className="col-md-3">
              <label className="form-label small fw-semibold">Amount</label>
              <input type="text" className="form-control" value={amount} onChange={(e) => setAmount(e.target.value.replace(/[^0-9.]/g, ''))} required placeholder="0.00" />
            </div>

            <div className="col-md-3">
              <label className="form-label small fw-semibold">Currency</label>
              <input className="form-control" value={currencyCode} onChange={(e) => setCurrencyCode(e.target.value.toUpperCase())} maxLength={3} required />
            </div>
          </div>

          {type === 'TRANSFER' && (
            <div className="row g-3 mt-3">
              <div className="col-md-8">
                <label className="form-label small fw-semibold">Recipient</label>
                <div className="recipient-segmented">
                  <button
                    type="button"
                    className={`recipient-pill ${recipientType === 'saved' ? 'recipient-pill-active' : ''}`}
                    onClick={() => { setRecipientType('saved'); setToAccountNumber(''); setSearchQuery(''); }}
                  >
                    Saved Recipient
                  </button>
                  <button
                    type="button"
                    className={`recipient-pill ${recipientType === 'new' ? 'recipient-pill-active' : ''}`}
                    onClick={() => { setRecipientType('new'); setToAccountNumber(''); setSearchQuery(''); }}
                  >
                    New Recipient
                  </button>
                </div>
                {recipientType === 'saved' && (
                  <>
                    <input
                      className="form-control mt-2"
                      placeholder="Search saved recipients…"
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                    />
                    <div className="recipient-cards mt-2">
                      {transferRecipients.length === 0 ? (
                        <div className="text-muted small">No saved recipients.</div>
                      ) : (
                        transferRecipients
                          .filter((r) => r.toLowerCase().includes(searchQuery.toLowerCase()))
                          .map((r) => (
                            <button
                              key={r}
                              type="button"
                              className={`recipient-card ${toAccountNumber === r ? 'recipient-card-selected' : ''}`}
                              onClick={() => setToAccountNumber(r)}
                            >
                              <span className="recipient-card-icon">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                                  <rect x="1" y="4" width="22" height="16" rx="2" ry="2"></rect>
                                  <line x1="1" y1="10" x2="23" y2="10"></line>
                                </svg>
                              </span>
                              <span className="recipient-card-number mono">{r}</span>
                              {toAccountNumber === r && (
                                <span className="recipient-card-check">
                                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                  </svg>
                                </span>
                              )}
                            </button>
                          ))
                      )}
                    </div>
                  </>
                )}
                {recipientType === 'new' && (
                  <div className="mt-2">
                    <div className="recipient-input-wrapper">
                      <span className="recipient-input-icon">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                          <rect x="1" y="4" width="22" height="16" rx="2" ry="2"></rect>
                          <line x1="1" y1="10" x2="23" y2="10"></line>
                        </svg>
                      </span>
                      <input
                        className="form-control"
                        placeholder="Enter recipient account number"
                        value={toAccountNumber}
                        onChange={(e) => setToAccountNumber(e.target.value)}
                        required
                      />
                    </div>
                    <div className="form-text mt-1">Example: SAV-PKR-XXXXXXXXXXXX</div>
                  </div>
                )}
              </div>
            </div>
          )}

          <LoadingButton type="submit" className="btn btn-accent mt-3" loading={loading}>
            Submit request
          </LoadingButton>
        </form>
      </div>
    </div>
  );
}

function TransactionHistoryCard({ transactions }) {
  return (
    <div className="card">
      <div className="card-header">Transaction history</div>
      <div className="card-body">
        {transactions.length === 0 ? (
          <EmptyState title="No transactions yet" />
        ) : (
          <div className="table-responsive">
            <table className="table table-ledger mb-0">
              <thead>
                <tr>
                  <th>Reference</th>
                  <th>Type</th>
                  <th>Amount</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {transactions.map((t) => (
                  <tr key={t.transactionId} className={`rail rail-${t.status?.toLowerCase()}`}>
                    <td className="mono">{t.requestReference}</td>
                    <td>{t.transactionType}</td>
                    <td><Money amount={t.amount} currencyCode={t.currencyCode} /></td>
                    <td><StatusBadge status={t.status} /></td>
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
