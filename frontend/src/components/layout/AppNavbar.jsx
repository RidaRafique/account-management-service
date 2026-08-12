import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useLayout } from '../../context/LayoutContext';

export default function AppNavbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const { toggleSidebar, sidebarOpen } = useLayout();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  const homeByRole = {
    CLIENT: '/client',
    EMPLOYEE: '/employee',
    ADMIN: '/admin',
  };

  function handleOpenProfile() {
    if (!user) return;
    const homePath = homeByRole[user.role] || '/login';
    const isOnHomePath = location.pathname === homePath;
    navigate(isOnHomePath ? location.pathname : homePath, {
      state: { openProfile: true },
      replace: isOnHomePath,
    });
  }

  return (
    <nav className="navbar app-navbar">
      <div className="navbar-inner">
        <button
          type="button"
          className="hamburger-btn"
          onClick={toggleSidebar}
          aria-label="Toggle sidebar"
          title="Toggle sidebar"
        >
          <span className="hamburger-line" />
          <span className="hamburger-line" />
          <span className="hamburger-line" />
        </button>

        {!sidebarOpen && (
          <Link className="navbar-brand brand" to={user ? homeByRole[user.role] : '/login'}>
            <span className="brand-mark">$</span>Faysal Bank
          </Link>
        )}

        {user && (
          <div className="navbar-right ms-auto">
            <button
              type="button"
              className="profile-icon-btn"
              onClick={handleOpenProfile}
              aria-label="Open profile"
              title="Profile"
            >
              <span className="profile-icon-head" aria-hidden="true" />
              <span className="profile-icon-body" aria-hidden="true" />
            </button>
            <span className="navbar-username">{user.fullName}</span>
          </div>
        )}
      </div>
    </nav>
  );
}
