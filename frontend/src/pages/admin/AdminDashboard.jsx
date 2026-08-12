import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  listEmployees,
  listClients,
  decideEmployee,
  deactivateEmployeeDirectly,
  deactivateClientDirectly,
  deactivateAccountDirectly,
  getClientAccounts,
  getClientTransactions,
  getClientProfile,
  getEmployeeProfile,
  getPendingEmployees,
  getMyProfile,
  getDashboardStats,
  getPendingEmployeeDeactivations,
} from '../../api/adminApi';
import ClientLookupPanel from '../../components/shared/ClientLookupPanel';
import EmployeeLookupPanel from '../../components/shared/EmployeeLookupPanel';
import EmployeeDirectoryTable from '../../components/admin/EmployeeDirectoryTable';
import PendingEmployeeDeactivationsQueue from '../../components/admin/PendingEmployeeDeactivationsQueue';
import ClientDirectoryTable from '../../components/employee/ClientDirectoryTable';
import AppSidebar from '../../components/layout/AppSidebar';
import MetricCard from '../../components/shared/MetricCard';
import ProfileSummary from '../../components/shared/ProfileSummary';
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
    title: 'Account Access',
    fields: [
      { key: 'role', label: 'Role' },
      { key: 'status', label: 'Status', render: (v) => <StatusBadge status={v} /> },
      { key: 'lastLoginAt', label: 'Last login' },
    ],
  },
];

export default function AdminDashboard() {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [tab, setTab] = useState('overview');
  const [selectedClientId, setSelectedClientId] = useState(null);
  const [selectedEmployeeId, setSelectedEmployeeId] = useState(null);
  const [pendingEmployeeCount, setPendingEmployeeCount] = useState(0);
  const [totalEmployeeCount, setTotalEmployeeCount] = useState(0);
  const [totalClientCount, setTotalClientCount] = useState(0);
  const [pendingDeactivationCount, setPendingDeactivationCount] = useState(0);
  const [pendingEmployees, setPendingEmployees] = useState([]);
  const [pendingDeactivations, setPendingDeactivations] = useState([]);
  const [stats, setStats] = useState({ activeEmployees: 0, verifiedClients: 0, activeAccounts: 0, totalAccounts: 0 });
  const [profile, setProfile] = useState(null);
  const [profileError, setProfileError] = useState('');
  const [profileLoading, setProfileLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      getPendingEmployees(),
      listEmployees(),
      listClients(),
      getPendingEmployeeDeactivations(),
      getDashboardStats(),
    ])
      .then(([pendingEmployeesRes, allEmployeesRes, clientsRes, pendingDeactivationsRes, statsRes]) => {
        const pending = pendingEmployeesRes || [];
        const allEmployees = allEmployeesRes || [];
        const clients = clientsRes || [];
        const deactivationQueue = pendingDeactivationsRes || [];

        setPendingEmployees(pending);
        setPendingEmployeeCount(pending.length);
        setTotalEmployeeCount(allEmployees.length - pending.length);
        setTotalClientCount(clients.length);
        setPendingDeactivations(deactivationQueue);
        setPendingDeactivationCount(deactivationQueue.length);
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
    { key: 'pending-employees', label: 'Employee approvals', count: pendingEmployeeCount },
    { key: 'deactivation-requests', label: 'Deactivation requests', count: pendingDeactivationCount },
    { key: 'employees', label: 'All employees' },
    { key: 'clients', label: 'Clients' },
  ];

  const employeeActivationRate = totalEmployeeCount > 0
    ? Math.round(((stats.activeEmployees ?? 0) / totalEmployeeCount) * 100)
    : 0;

  return (
    <div className="container-fluid px-4 py-4">
      <div className="dashboard-shell">
        <AppSidebar items={NAV_ITEMS} activeKey={tab} onSelect={setTab} />

        <div className="dashboard-main">
          <div className="page-header">
            <div className="page-eyebrow">Admin</div>
            <h1 className="h3 mb-0">Welcome, {user.fullName}</h1>
          </div>

          {tab === 'overview' && (
            <div className="overview-stack">
              <div className="overview-hero-grid">
                <MetricCard
                  label="Pending employee approvals"
                  value={pendingEmployeeCount}
                  tone="amber"
                  hint="Awaiting admin review"
                />
                <MetricCard
                  label="Pending deactivation requests"
                  value={pendingDeactivationCount}
                  tone="amber"
                  hint="Requires decision"
                />
                <MetricCard
                  label="Active employees"
                  value={stats.activeEmployees ?? 0}
                  tone="emerald"
                  hint={`${employeeActivationRate}% of onboarded workforce`}
                />
              </div>

              <div className="overview-panels">
                <div className="card overview-panel">
                  <div className="card-header">Statistics</div>
                  <div className="card-body">
                    <div className="overview-kpi-list">
                      <div className="overview-kpi-item"><span>Total employees</span><strong className="mono">{totalEmployeeCount}</strong></div>
                      <div className="overview-kpi-item"><span>Total clients</span><strong className="mono">{totalClientCount}</strong></div>
                      <div className="overview-kpi-item"><span>Verified clients</span><strong className="mono">{stats.verifiedClients ?? 0}</strong></div>
                      <div className="overview-kpi-item"><span>Total accounts</span><strong className="mono">{stats.totalAccounts ?? 0}</strong></div>
                      <div className="overview-kpi-item"><span>Active accounts</span><strong className="mono">{stats.activeAccounts ?? 0}</strong></div>
                    </div>
                  </div>
                </div>

                <div className="card overview-panel">
                  <div className="card-header">Pending tasks</div>
                  <div className="card-body d-flex flex-column gap-3">
                    <div>
                      <div className="small text-muted mb-2">Employee approvals</div>
                      {pendingEmployees.length === 0 ? (
                        <div className="small text-muted">No employees awaiting approval.</div>
                      ) : (
                        <div className="overview-token-row">
                          {pendingEmployees.slice(0, 4).map((employee) => (
                            <span key={employee.employeeId} className="overview-token mono">{employee.employeeCode || employee.employeeId}</span>
                          ))}
                        </div>
                      )}
                    </div>

                    <div>
                      <div className="small text-muted mb-2">Deactivation queue</div>
                      {pendingDeactivations.length === 0 ? (
                        <div className="small text-muted">No pending deactivation requests.</div>
                      ) : (
                        <div className="overview-token-row">
                          {pendingDeactivations.slice(0, 4).map((employee) => (
                            <span key={employee.employeeId} className="overview-token mono">{employee.employeeCode || employee.employeeId}</span>
                          ))}
                        </div>
                      )}
                    </div>

                    <div className="d-flex gap-2 flex-wrap">
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('pending-employees')}>
                        Review approvals
                      </button>
                      <button type="button" className="btn btn-sm btn-navy" onClick={() => setTab('deactivation-requests')}>
                        Review deactivations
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
            />
          )}

          {tab === 'pending-employees' && (
            <EmployeeDirectoryTable
              fetchAll={listEmployees}
              filterStatus="PENDING"
              onDecide={(employeeId, payload) =>
                decideEmployee(employeeId, { ...payload, reviewedBy: Number(user.userId) })
              }
            />
          )}

          {tab === 'deactivation-requests' && (
            <PendingEmployeeDeactivationsQueue userId={user.userId} />
          )}

          {tab === 'employees' && (
            <div className="d-flex flex-column gap-4">
              <EmployeeLookupPanel
                presetEmployeeId={selectedEmployeeId}
                fetchProfile={getEmployeeProfile}
                onDecide={(employeeId, payload) =>
                  decideEmployee(employeeId, { ...payload, reviewedBy: Number(user.userId) })
                }
              />
              <EmployeeDirectoryTable
                fetchAll={listEmployees}
                onDecide={(employeeId, payload) =>
                  decideEmployee(employeeId, { ...payload, reviewedBy: Number(user.userId) })
                }
                onDirectDeactivate={(employeeId, payload) =>
                  deactivateEmployeeDirectly(employeeId, { ...payload, deactivatedBy: Number(user.userId) })
                }
                onSelect={setSelectedEmployeeId}
                selectedEmployeeId={selectedEmployeeId}
              />
            </div>
          )}

          {tab === 'clients' && (
            <div className="d-flex flex-column gap-4">
              <ClientLookupPanel
                presetClientId={selectedClientId}
                fetchProfile={getClientProfile}
                fetchAccounts={getClientAccounts}
                fetchTransactions={getClientTransactions}
              />
              <ClientDirectoryTable
                fetchAll={listClients}
                filterStatus="VERIFIED"
                onDirectDeactivate={(clientId, payload) =>
                  deactivateClientDirectly(clientId, { ...payload, deactivatedBy: Number(user.userId) })
                }
                onSelect={setSelectedClientId}
                selectedClientId={selectedClientId}
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
