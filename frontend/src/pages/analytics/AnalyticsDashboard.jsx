import React, { useState } from 'react';
import { useAuth } from '../../hooks/useAuth';
import PortfolioView from './PortfolioView';
import StaffProductivityView from './StaffProductivityView';
import RegulatoryView from './RegulatoryView';
import CustomReportsView from './CustomReportsView';
import './Analytics.css';

const AnalyticsDashboard = () => {
  const { user } = useAuth();
  
  // Default tab depends on role
  const isAdminOrManager = ['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE'].includes(user?.role);
  
  const [activeTab, setActiveTab] = useState(isAdminOrManager ? 'PORTFOLIO' : 'STAFF');

  const hasRole = (roles) => {
    return roles.includes(user?.role);
  };

  return (
    <div className="analytics-container">
      <div className="analytics-header">
        <h2>Reporting & Analytics</h2>
      </div>

      <div className="analytics-tabs">
        {hasRole(['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE']) && (
          <button 
            className={`analytics-tab ${activeTab === 'PORTFOLIO' ? 'active' : ''}`}
            onClick={() => setActiveTab('PORTFOLIO')}
          >
            Portfolio Overview
          </button>
        )}
        
        {hasRole(['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE', 'LOAN_OFFICER']) && (
          <button 
            className={`analytics-tab ${activeTab === 'STAFF' ? 'active' : ''}`}
            onClick={() => setActiveTab('STAFF')}
          >
            Staff Productivity
          </button>
        )}

        {hasRole(['ADMIN', 'COMPLIANCE']) && (
          <button 
            className={`analytics-tab ${activeTab === 'REGULATORY' ? 'active' : ''}`}
            onClick={() => setActiveTab('REGULATORY')}
          >
            Regulatory & Exports
          </button>
        )}

        {hasRole(['ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE']) && (
          <button 
            className={`analytics-tab ${activeTab === 'CUSTOM' ? 'active' : ''}`}
            onClick={() => setActiveTab('CUSTOM')}
          >
            Custom Reports
          </button>
        )}
      </div>

      <div className="analytics-content">
        {activeTab === 'PORTFOLIO' && <PortfolioView />}
        {activeTab === 'STAFF' && <StaffProductivityView />}
        {activeTab === 'REGULATORY' && <RegulatoryView />}
        {activeTab === 'CUSTOM' && <CustomReportsView />}
      </div>
    </div>
  );
};

export default AnalyticsDashboard;
