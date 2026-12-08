import React from 'react';
import { useNavigate } from 'react-router-dom';
import { MdMap, MdAccountBalanceWallet } from 'react-icons/md';
import './Collections.css';

const CollectionDashboard = () => {
  const navigate = useNavigate();

  return (
    <div className="collections-container">
      <div className="page-header">
        <div className="header-titles">
          <h1>Collections & Repayments</h1>
          <p>Select a collection workflow below to proceed.</p>
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="action-card" onClick={() => navigate('/collections/field')}>
          <div className="action-icon">
            <MdMap size={32} />
          </div>
          <h3>Field Collection Sheet</h3>
          <p>View daily collection plan, generate sheets, and record field visits for your assigned groups/borrowers.</p>
        </div>

        <div className="action-card" onClick={() => navigate('/collections/direct')}>
          <div className="action-icon">
            <MdAccountBalanceWallet size={32} />
          </div>
          <h3>Direct Loan Repayment</h3>
          <p>Record a direct repayment against a specific Loan ID and generate UPI digital payment links.</p>
        </div>
      </div>
    </div>
  );
};

export default CollectionDashboard;
