import React, { useState } from 'react';
import { Outlet, Link, useLocation } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { 
  MdDashboard, 
  MdPeople, 
  MdAccountBalanceWallet, 
  MdReceipt, 
  MdGroups, 
  MdWarning, 
  MdSecurity, 
  MdAssessment, 
  MdSettings,
  MdLogout,
  MdMenu,
  MdRequestPage,
  MdMessage,
  MdNotifications,
  MdGavel,
  MdBuild,
  MdAttachMoney,
  MdDomainVerification,
  MdOutlineMap
} from 'react-icons/md';
import './MainLayout.css';

const MainLayout = () => {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const toggleSidebar = () => {
    setSidebarOpen(!sidebarOpen);
  };

  const navItems = [
    { path: '/dashboard', label: 'Dashboard', icon: <MdDashboard />, roles: ['ALL'] },
    { path: '/borrowers', label: 'Borrowers', icon: <MdPeople />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'] },
    { path: '/loan-applications', label: 'Applications', icon: <MdRequestPage />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'ADMIN'] },
    { path: '/loans', label: 'Loans', icon: <MdAccountBalanceWallet />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'ADMIN'] },
    { path: '/collections', label: 'Collections', icon: <MdReceipt />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'] },
    { path: '/recovery-plans', label: 'My Recovery Plans', icon: <MdWarning />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'] },
    { path: '/groups', label: 'Groups', icon: <MdGroups />, roles: ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'] },
    { path: '/field-ops', label: 'Field Operations', icon: <MdOutlineMap />, roles: ['ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER'] },
    { path: '/insurance', label: 'Insurance', icon: <MdSecurity />, roles: ['ADMIN', 'BRANCH_MANAGER'] },
    { path: '/accounting', label: 'Accounting & GL', icon: <MdAccountBalanceWallet />, roles: ['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER'] },
    { path: '/analytics', label: 'Reports', icon: <MdAssessment />, roles: ['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE'] },
    { path: '/management/users', label: 'Users', icon: <MdSettings />, roles: ['ADMIN'] },
    { path: '/management/branches', label: 'Branches', icon: <MdSettings />, roles: ['ADMIN'] },
    { path: '/management/officers', label: 'Officers', icon: <MdSettings />, roles: ['ADMIN', 'BRANCH_MANAGER'] },
    { path: '/communication/activity', label: 'Activity Feed', icon: <MdNotifications />, roles: ['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE'] },
    { path: '/communication/sms', label: 'SMS Center', icon: <MdMessage />, roles: ['ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER'] },
    { path: '/communication/legal-notices', label: 'Legal Notices', icon: <MdGavel />, roles: ['ADMIN', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE'] },
    { path: '/settings/loan-products', label: 'Loan Products', icon: <MdBuild />, roles: ['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'CREDIT_COMMITTEE'] },
    { path: '/settings/incentives', label: 'Incentives', icon: <MdAttachMoney />, roles: ['ADMIN', 'BRANCH_MANAGER'] },
    { path: '/settings/branch-operations', label: 'Branch Operations', icon: <MdDomainVerification />, roles: ['ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER'] },
  ];

  // Filter based on roles
  const filteredNav = navItems.filter(item => {
    if (item.roles.includes('ALL')) return true;
    if (!user) return false;
    return item.roles.includes(user.role);
  });

  return (
    <div className="app-container">
      {/* Sidebar */}
      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-header">
          <div className="sidebar-logo">
            <svg width="32" height="32" viewBox="0 0 40 40" fill="none">
              <path d="M20 5C20 5 13 13 13 20C13 27 20 35 20 35C20 35 27 27 27 20C27 13 20 5 20 5Z" fill="white" />
              <circle cx="20" cy="20" r="4" fill="white"/>
            </svg>
          </div>
          <div className="sidebar-brand">
            <h2>MICROFINANCE</h2>
            <p>RLMS</p>
          </div>
        </div>

        <nav className="sidebar-nav">
          <ul>
            {filteredNav.map((item) => (
              <li key={item.path} className={location.pathname.startsWith(item.path) ? 'active' : ''}>
                <Link to={item.path} onClick={() => setSidebarOpen(false)}>
                  <span className="nav-icon">{item.icon}</span>
                  <span className="nav-label">{item.label}</span>
                </Link>
              </li>
            ))}
          </ul>
        </nav>

        <div className="sidebar-footer">
          <button className="logout-btn" onClick={logout}>
            <span className="nav-icon"><MdLogout /></span>
            <span className="nav-label">Logout</span>
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="main-content">
        <header className="topbar">
          <div className="topbar-left">
            <button className="mobile-menu-btn" onClick={toggleSidebar}>
              <MdMenu size={24} />
            </button>
            <div className="page-title">
              {filteredNav.find(item => location.pathname.startsWith(item.path))?.label || 'Dashboard'}
            </div>
          </div>
          
          <div className="topbar-right">
            <div className="search-bar">
              <input type="text" placeholder="Search anything..." />
            </div>
            <div className="user-profile">
              <div className="avatar">
                {user?.username?.charAt(0).toUpperCase() || 'U'}
              </div>
              <div className="user-info">
                <span className="user-name">{user?.username || 'User'}</span>
                <span className="user-role">{user?.role?.replace('_', ' ') || 'Role'}</span>
              </div>
            </div>
          </div>
        </header>

        <main className="page-container">
          <Outlet />
        </main>
      </div>

      {/* Overlay for mobile sidebar */}
      {sidebarOpen && <div className="sidebar-overlay" onClick={toggleSidebar}></div>}
    </div>
  );
};

export default MainLayout;
