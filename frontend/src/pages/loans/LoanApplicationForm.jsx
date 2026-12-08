import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { createLoanApplication } from '../../api/loanApi';
import { MdArrowBack, MdWarning } from 'react-icons/md';
import './LoanApplicationDetails.css'; // Reusing details css

const LoanApplicationForm = () => {
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState({
    borrowerId: '',
    productId: '',
    branchId: '',
    appliedAmount: '',
    tenureMonths: '',
    purpose: ''
  });
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      setLoading(true);
      setError(null);
      const res = await createLoanApplication(formData);
      navigate(`/loan-applications/${res.applicationId}`);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Failed to create application.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app-details-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/loan-applications')}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>New Loan Application</h1>
        </div>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}

      <div className="details-card">
        <form className="action-form" onSubmit={handleSubmit} style={{ maxWidth: '600px' }}>
          <div className="form-group">
            <label className="info-label">Borrower ID</label>
            <input type="text" required value={formData.borrowerId} onChange={e => setFormData({...formData, borrowerId: e.target.value})} placeholder="UUID" />
          </div>
          <div className="form-group">
            <label className="info-label">Product ID</label>
            <input type="text" required value={formData.productId} onChange={e => setFormData({...formData, productId: e.target.value})} placeholder="UUID" />
          </div>
          <div className="form-group">
            <label className="info-label">Branch ID</label>
            <input type="text" required value={formData.branchId} onChange={e => setFormData({...formData, branchId: e.target.value})} placeholder="UUID" />
          </div>
          <div className="form-group">
            <label className="info-label">Applied Amount (₹)</label>
            <input type="number" required value={formData.appliedAmount} onChange={e => setFormData({...formData, appliedAmount: e.target.value})} />
          </div>
          <div className="form-group">
            <label className="info-label">Tenure (Months)</label>
            <input type="number" required value={formData.tenureMonths} onChange={e => setFormData({...formData, tenureMonths: e.target.value})} />
          </div>
          <div className="form-group">
            <label className="info-label">Purpose</label>
            <input type="text" required value={formData.purpose} onChange={e => setFormData({...formData, purpose: e.target.value})} />
          </div>
          <button type="submit" className="btn-primary" disabled={loading} style={{ marginTop: '1rem' }}>
            {loading ? 'Submitting...' : 'Create Application'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default LoanApplicationForm;
