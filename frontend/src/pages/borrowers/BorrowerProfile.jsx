import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getBorrowerById } from '../../api/borrowerApi';
import { MdArrowBack, MdEdit, MdWarning, MdPerson, MdCheckCircle, MdMenu, MdAccountBalance } from 'react-icons/md';
import KycBankingTab from './components/KycBankingTab';
import RiskIntelligenceTab from './components/RiskIntelligenceTab';
import './BorrowerProfile.css';

const formatCurrency = (value) => {
  if (value == null) return '₹0';
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0
  }).format(value);
};

const formatDate = (dateStr) => {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleDateString('en-IN', {
    year: 'numeric', month: 'long', day: 'numeric'
  });
};

const BorrowerProfile = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [borrower, setBorrower] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [activeTab, setActiveTab] = useState('details');

  useEffect(() => {
    const fetchBorrower = async () => {
      try {
        setLoading(true);
        const data = await getBorrowerById(id);
        setBorrower(data);
      } catch (err) {
        setError('Failed to load borrower profile.');
      } finally {
        setLoading(false);
      }
    };
    fetchBorrower();
  }, [id]);

  if (loading) {
    return (
      <div className="profile-container">
        <div className="table-loading">
          <div className="spinner"></div>
          <p>Loading profile...</p>
        </div>
      </div>
    );
  }

  if (error || !borrower) {
    return (
      <div className="profile-container">
        <div className="error-banner">
          <MdWarning size={20} />
          <span>{error || 'Borrower not found'}</span>
        </div>
        <button className="btn-secondary" onClick={() => navigate('/borrowers')} style={{ marginTop: '1rem', width: 'fit-content' }}>
          Back to List
        </button>
      </div>
    );
  }

  return (
    <div className="profile-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/borrowers')}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>Borrower Profile</h1>
          <p>Detailed view of borrower information.</p>
        </div>
        <button className="btn-primary" onClick={() => navigate(`/borrowers/${borrower.id}/edit`)}>
          <MdEdit size={20} />
          <span>Edit Profile</span>
        </button>
      </div>

      <div className="profile-layout">
        {/* Left Column: Summary Card */}
        <div className="profile-sidebar">
          <div className="profile-card">
            <div className="profile-avatar">
              <MdPerson size={64} />
            </div>
            <h2 className="profile-name">{borrower.fullName}</h2>
            <p className="profile-brn">{borrower.brn}</p>
            
            <div className="profile-badge-container">
               <span className={`status-badge kyc-${borrower.kycStatus?.toLowerCase() || 'pending'}`}>
                 {borrower.kycStatus || 'PENDING'}
               </span>
            </div>

            <div className="profile-quick-info">
              <div className="info-row">
                <span className="info-label">Mobile</span>
                <span className="info-value">{borrower.mobile}</span>
              </div>
              <div className="info-row">
                <span className="info-label">Gender</span>
                <span className="info-value">{borrower.gender}</span>
              </div>
              <div className="info-row">
                <span className="info-label">DOB</span>
                <span className="info-value">{formatDate(borrower.dateOfBirth)}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="profile-content">
          <div className="profile-tabs" style={{ display: 'flex', gap: '16px', marginBottom: '24px', borderBottom: '1px solid #e2e8f0' }}>
            <button 
                className={`tab-btn ${activeTab === 'details' ? 'active' : ''}`}
                onClick={() => setActiveTab('details')}
                style={{ background: 'none', border: 'none', padding: '12px 16px', borderBottom: activeTab === 'details' ? '2px solid #3b82f6' : '2px solid transparent', color: activeTab === 'details' ? '#3b82f6' : '#64748b', fontWeight: 600, cursor: 'pointer', fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '8px' }}
            >
                <MdPerson /> Profile Details
            </button>
            <button 
                className={`tab-btn ${activeTab === 'kyc' ? 'active' : ''}`}
                onClick={() => setActiveTab('kyc')}
                style={{ background: 'none', border: 'none', padding: '12px 16px', borderBottom: activeTab === 'kyc' ? '2px solid #3b82f6' : '2px solid transparent', color: activeTab === 'kyc' ? '#3b82f6' : '#64748b', fontWeight: 600, cursor: 'pointer', fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '8px' }}
            >
                <MdAccountBalance /> KYC & Banking
            </button>
            <button 
                className={`tab-btn ${activeTab === 'risk' ? 'active' : ''}`}
                onClick={() => setActiveTab('risk')}
                style={{ background: 'none', border: 'none', padding: '12px 16px', borderBottom: activeTab === 'risk' ? '2px solid #3b82f6' : '2px solid transparent', color: activeTab === 'risk' ? '#3b82f6' : '#64748b', fontWeight: 600, cursor: 'pointer', fontSize: '1rem', display: 'flex', alignItems: 'center', gap: '8px' }}
            >
                <MdWarning /> Risk & Intelligence
            </button>
          </div>

          {activeTab === 'details' && (
            <>
              <div className="content-card">
                <div className="card-header">
                  <h3>Address Information</h3>
                </div>
                <div className="info-grid">
                  <div className="info-group">
                    <span className="info-label">Village / Locality</span>
                    <span className="info-value">{borrower.addressVillage}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">District</span>
                    <span className="info-value">{borrower.addressDistrict}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">State</span>
                    <span className="info-value">{borrower.addressState}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">Pincode</span>
                    <span className="info-value">{borrower.pincode}</span>
                  </div>
                </div>
              </div>

              <div className="content-card">
                <div className="card-header">
                  <h3>Financial Information</h3>
                </div>
                <div className="info-grid">
                  <div className="info-group">
                    <span className="info-label">Occupation</span>
                    <span className="info-value">{borrower.occupationType}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">Monthly Income</span>
                    <span className="info-value">{formatCurrency(borrower.incomeMonthly)}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">Household Members</span>
                    <span className="info-value">{borrower.householdMembers}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">Annual Expenses</span>
                    <span className="info-value">{formatCurrency(borrower.householdAnnualExpenses)}</span>
                  </div>
                </div>
              </div>

              <div className="content-card">
                <div className="card-header">
                  <h3>Credit Bureau Information</h3>
                </div>
                <div className="info-grid">
                  <div className="info-group">
                    <span className="info-label">CIBIL Score</span>
                    <span className="info-value">{borrower.cibilScore || 'Not Available'}</span>
                  </div>
                  <div className="info-group">
                    <span className="info-label">Last Checked</span>
                    <span className="info-value">{formatDate(borrower.creditBureauDate)}</span>
                  </div>
                </div>
              </div>
            </>
          )}

          {activeTab === 'kyc' && (
             <KycBankingTab borrower={borrower} />
          )}

          {activeTab === 'risk' && (
             <RiskIntelligenceTab borrower={borrower} />
          )}

        </div>
      </div>
    </div>
  );
};

export default BorrowerProfile;
