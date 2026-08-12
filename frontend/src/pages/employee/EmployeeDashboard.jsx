import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  getAllClients,
  decideClientRegistration,
  getClientAccounts,
  getClientTransactions,
  getClientProfile,
  decideAccount,
  getPendingAccounts,
  getPendingTransactions,
  getPendingClients,
  decideTransaction,
  getMyProfile,
  getEmployeeDashboardStats,
  getPendingClientDeactivations,
  getPendingAccountDeactivations,
  requestEmployeeDeactivation,
} from '../../api/employeeApi';
import ClientLookupPanel from '../../components/shared/ClientLookupPanel';
import ClientDirectoryTable from '../../components/employee/ClientDirectoryTable';
import PendingAccountsQueue from '../../components/employee/PendingAccountsQueue';
import PendingTransactionsQueue from '../../components/employee/PendingTransactionsQueue';
import PendingClientDeactivationsQueue from '../../components/employee/PendingClientDeactivationsQueue';
import PendingAccountDeactivationsQueue from '../../components/employee/PendingAccountDeactivationsQueue';
import AppSidebar from '../../components/layout/AppSidebar';
import MetricCard from '../../components/shared/MetricCard';
import ProfileSummary from '../../components/shared/ProfileSummary';
import ProfileDeactivationButton from '../../components/shared/ProfileDeactivationButton';
import StatusBadge from '../../components/shared/StatusBadge';

const PROFILE_SECTIONS = [
  {
    title: 'Personal Information',
    fields: [
      { key: 'fullName', label: 'Name' },
      { key: 'username', label: 'Username' },
      { key: 'email', label: 'Email' },
      { key: 'phoneNumber', label: 'Phone' },
    ],
  },
  {
    title: 'Employment',
    fields: [
      { key: 'employeeCode', label: 'Employee code' },
      { key: 'department', label: 'Department' },
      { key: 'jobTitle', label: 'Job title' },
      { key: 'status', label: 'Status', render: (v) => <StatusBadge status={v} /> },
      { key: 'hiredAt', label: 'Hire date' },
      { key: 'lastLoginAt', label: 'Last login' },
    ],
  },
];

export default function EmployeeDashboard() {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [tab, setTab] = useState('overview');
  const [selectedClientId, setSelectedClientId] = useState(null);
  const [pendingClientCount, setPendingClientCount] = useState(0);
  const [pendingAccountCount, setPendingAccountCount] = useState(0);
  const [pendingTransactionCount, setPendingTransactionCount] = useState(0);
  const [totalClientCount, setTotalClientCount] = useState(0);
  const [pendingClientDeactivationCount, setPendingClientDeactivationCount] = useState(0);
  const [pendingAccountDeactivationCount, setPendingAccountDeactivationCount] = useState(0);
  const [pendingClients, setPendingClients] = useState([]);
  const [pendingAccounts, setPendingAccounts] = useState([]);
  const [pendingTransactions, setPendingTransactions] = useState([]);
  const [pendingClientDeactivations, setPendingClientDeactivations] = useState([]);
  const [pendingAccountDeactivations, setPendingAccountDeactivations] = useState([]);
  const [stats, setStats] = useState({ verifiedClients: 0, activeAccounts: 0, completedTransactions: 0, totalAccounts: 0 });
  const [profile, setProfile] = useState(null);
  const [profileError, setProfileError] = useState('');
  const [profileLoading, setProfileLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      getPendingClients(),
      getPendingAccounts(),
      getPendingTransactions(),
      getAllClients(),
      getPendingClientDeactivations(),
      getPendingAccountDeactivations(),
      getEmployeeDashboardStats(),
    ])
      .then(([
        pendingClientsRes,
        pendingAccountsRes,
        pendingTransactionsRes,
        allClientsRes,
        pendingClientDeactivationsRes,
        pendingAccountDeactivationsRes,
        statsRes,
      ]) => {
        const clientsPending = pendingClientsRes || [];
        const accountsPending = pendingAccountsRes || [];
        const transactionsPending = pendingTransactionsRes || [];
        const allClients = allClientsRes || [];
        const clientDeactivationQueue = pendingClientDeactivationsRes || [];
        const accountDeactivationQueue = pendingAccountDeactivationsRes || [];

        setPendingClients(clientsPending);
        setPendingAccounts(accountsPending);
        setPendingTransactions(transactionsPending);
        setPendingClientDeactivations(clientDeactivationQueue);
        setPendingAccountDeactivations(accountDeactivationQueue);

        setPendingClientCount(clientsPending.length);
        setPendingAccountCount(accountsPending.length);
        setPendingTransactionCount(transactionsPending.length);
        setTotalClientCount(allClients.length);
        setPendingClientDeactivationCount(clientDeactivationQueue.length);
        setPendingAccountDeactivationCount(accountDeactivationQueue.length);
        setStats(statsRes || {});
      })
      .catch(() => {});
  }, [tab]);

  useEffect(() => {
    setProfileLoading(true);
    getMyProfile()
      .then(setProfile)
      .catch((err) => setProfileError(err.message || 'Failed to load profile'))
      .finally(() => setProfileLoading(false));
  }, []);

  useEffect(() => {
    if (location.state?.openProfile) {
      setTab('profile');
      navigate(location.pathname, { replace: true, state: null });
    }
  }, [location.pathname, location.state, navigate]);

const NAV_ITEMS = [
     { key: 'overview', label: 'Overview' },
     { key: 'pending-clients', label: 'Client approvals', count: pendingClientCount },
     { key: 'clients', label: 'All clients' },
     { key: 'accounts', label: 'Accounts', count: pendingAccountCount },
     { key: 'transactions', label: 'Transactions', count: pendingTransactionCount },
     { key: 'client-deactivations', label: 'Client deactivations', count: pendingClientDeactivationCount },
     { key: 'account-deactivations', label: 'Account deactivations', count: pendingAccountDeactivationCount },
   ];

  const totalPendingWork = pendingClientCount + pendingAccountCount + pendingTransactionCount;
  const totalDeactivationQueue = pendingClientDeactivationCount + pendingAccountDeactivationCount;

  return (
    <div className="container-fluid px-4 py-4">
      <div className="dashboard-shell">
        <AppSidebar items={NAV_ITEMS} activeKey={tab} onSelect={setTab} />

        <div className="dashboard-main">
          <div className="page-header">
            <div className="page-eyebrow">Employee</div>
            <h1 className="h3 mb-0">Welcome, {user.fullName}</h1>
          </div>

          {tab === 'overview' && (
            <div className="overview-stack">
              <div className="overview-hero-grid">
                <MetricCard
                  label="Pending workload"
                  value={totalPendingWork}
                  tone="amber"
                  hint="Client, account, and transaction reviews"
                />
                <MetricCard
                  label="Completed transactions"
                  value={stats.completedTransactions ?? 0}
                  tone="emerald"
                  hint="Processed successfully"
                />
                <MetricCard
                  label="Deactivation requests"
                  value={totalDeactivationQueue}
                  tone="amber"
                  hint="Client and account requests"
                />
              </div>

              <div className="overview-panels">
                <div className="card overview-panel">
                  <div className="card-header">Statistics</div>
                  <div className="card-body">
                    <div className="overview-kpi-list">
                      <div className="overview-kpi-item"><span>Total clients</span><strong className="mono">{totalClientCount}</strong></div>
                      <div className="overview-kpi-item"><span>Active clients</span><strong className="mono">{stats.verifiedClients ?? 0}</strong></div>
                      <div className="overview-kpi-item"><span>Total accounts</span><strong className="mono">{stats.totalAccounts ?? 0}</strong></div>
                      <div className="overview-kpi-item"><span>Active accounts</span><strong className="mono">{stats.activeAccounts ?? 0}</strong></div>
                      <div className="overview-kpi-item"><span>Pending transaction checks</span><strong className="mono">{pendingTransactionCount}</strong></div>
                    </div>
                  </div>
                </div>

                <div className="card overview-panel">
                  <div className="card-header">Pending tasks</div>
                  <div className="card-body d-flex flex-column gap-3">
                    <div className="overview-kpi-list">
                      <div className="overview-kpi-item"><span>Client approvals</span><strong className="mono">{pendingClientCount}</strong></div>
                      <div className="overview-kpi-item"><span>Account approvals</span><strong className="mono">{pendingAccountCount}</strong></div>
                      <div className="overview-kpi-item"><span>Transaction verification</span><strong className="mono">{pendingTransactionCount}</strong></div>
                      <div className="overview-kpi-item"><span>Client deactivations</span><strong className="mono">{pendingClientDeactivationCount}</strong></div>
                      <div className="overview-kpi-item"><span>Account deactivations</span><strong className="mono">{pendingAccountDeactivationCount}</strong></div>
                    </div>

                    <div className="d-flex gap-2 flex-wrap">
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('pending-clients')}>
                        Review clients
                      </button>
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('accounts')}>
                        Review accounts
                      </button>
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('transactions')}>
                        Review transactions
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
              loading={profileLoading}
              error={profileError}
              onRequestDeactivation={
                profile?.status === 'ACTIVE' ? (
                  <ProfileDeactivationButton
                    entityType="employee"
                    entityName={profile?.fullName || 'Employee'}
                    onRequest={() => requestEmployeeDeactivation()}
                    status={profile?.status}
                  />
                ) : null
              }
            />
          )}

          {tab === 'pending-clients' && (
            <ClientDirectoryTable
              fetchAll={getAllClients}
              filterStatus="PENDING"
              onDecide={(clientId, payload) =>
                decideClientRegistration(clientId, { ...payload, reviewedBy: Number(user.userId) })
              }
              onSelect={setSelectedClientId}
              selectedClientId={selectedClientId}
            />
          )}

          {tab === 'clients' && (
            <div className="d-flex flex-column gap-4">
              <ClientLookupPanel
                presetClientId={selectedClientId}
                fetchProfile={getClientProfile}
                fetchAccounts={getClientAccounts}
                fetchTransactions={getClientTransactions}
                onAccountDecision={(accountId, payload) =>
                  decideAccount(accountId, { ...payload, reviewedBy: Number(user.userId) })
                }
                onTransactionDecision={(transactionId, payload) =>
                   decideTransaction(transactionId, { ...payload, reviewedBy: Number(user.userId) })
                }
                transactionActionStatuses={['PENDING_EMPLOYEE']}
              />
              <ClientDirectoryTable
                fetchAll={getAllClients}
                onDecide={(clientId, payload) =>
                  decideClientRegistration(clientId, { ...payload, reviewedBy: Number(user.userId) })
                }
                onSelect={setSelectedClientId}
                selectedClientId={selectedClientId}
              />
            </div>
          )}

          {tab === 'accounts' && (
            <PendingAccountsQueue
              fetchPending={getPendingAccounts}
              onDecide={(accountId, payload) =>
                decideAccount(accountId, { ...payload, reviewedBy: Number(user.userId) })
              }
            />
          )}

          {tab === 'transactions' && (
            <PendingTransactionsQueue
              fetchPending={getPendingTransactions}
              onDecide={(transactionId, payload) =>
                decideTransaction(transactionId, { ...payload, reviewedBy: Number(user.userId) })
              }
            />
          )}

          {tab === 'client-deactivations' && (
            <PendingClientDeactivationsQueue userId={user.userId} />
          )}

          {tab === 'account-deactivations' && (
            <PendingAccountDeactivationsQueue userId={user.userId} />
          )}
        </div>
      </div>
    </div>
  );
}
