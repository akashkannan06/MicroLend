import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  getLoanApplication, 
  submitLoanApplication, 
  recommendLoanApplication, 
  reviewLoanApplication,
  createLoan
} from '../../api/loanApi';
import { useAuth } from '../../hooks/useAuth';
import { MdArrowBack, MdCheckCircle, MdWarning, MdInfo } from 'react-icons/md';
import './LoanApplicationDetails.css';

const LoanApplicationDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [app, setApp] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  // Action form states
  const [actionLoading, setActionLoading] = useState(false);
  const [recommendData, setRecommendData] = useState({ recommendedAmount: '', siteVisitNotes: '', siteVisitDate: '', recommendation: 'APPROVE' });
  const [reviewData, setReviewData] = useState({ decision: 'APPROVE', remarks: '', rejectionReasonCode: '' });

  const fetchApp = async () => {
    try {
      setLoading(true);
      const data = await getLoanApplication(id);
      setApp(data);
      setRecommendData(prev => ({ ...prev, recommendedAmount: data.appliedAmount }));
    } catch (err) {
      setError('Failed to fetch application details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApp();
  }, [id]);

  const handleAction = async (actionFn, successMsg) => {
    try {
      setActionLoading(true);
      setError(null);
      setSuccess(null);
      await actionFn();
      setSuccess(successMsg);
      await fetchApp();
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Action failed.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleSubmitApp = () => handleAction(() => submitLoanApplication(id), 'Application submitted successfully.');
  
  const handleRecommend = (e) => {
    e.preventDefault();
    handleAction(() => recommendLoanApplication(id, recommendData), 'Recommendation submitted successfully.');
  };
  
  const handleReview = (e) => {
    e.preventDefault();
    handleAction(() => reviewLoanApplication(id, reviewData), 'Review submitted successfully.');
  };

  const handleCreateLoan = () => {
    handleAction(() => createLoan({ applicationId: id }), 'Loan generated successfully! Pending disbursement.');
  };

  if (loading) return <div className="app-details-container"><div className="table-loading"><div className="spinner"></div></div></div>;
  if (!app) return <div className="app-details-container"><div className="error-banner">Application not found.</div></div>;

  const canRecommend = app.status === 'SUBMITTED' && user?.role === 'LOAN_OFFICER';
  const canReview = app.status === 'UNDER_REVIEW' && ['BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'ADMIN'].includes(user?.role);
  const canCreateLoan = app.status === 'APPROVED' && ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role);

  return (
    <div className="app-details-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/loan-applications')}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>Application {app.applicationNumber}</h1>
          <p>Status: <span className={`status-badge status-${app.status?.toLowerCase()}`}>{app.status}</span></p>
        </div>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="details-grid">
        <div className="main-content">
          <div className="details-card">
            <h3>Application Information</h3>
            <div className="info-grid">
              <div className="info-item">
                <span className="info-label">Borrower</span>
                <span className="info-value">{app.borrowerName}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Product</span>
                <span className="info-value">{app.productName}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Applied Amount</span>
                <span className="info-value">₹{app.appliedAmount?.toLocaleString()}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Tenure</span>
                <span className="info-value">{app.tenureMonths} Months</span>
              </div>
              <div className="info-item">
                <span className="info-label">Purpose</span>
                <span className="info-value">{app.purpose}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Created Date</span>
                <span className="info-value">{new Date(app.createdAt).toLocaleDateString()}</span>
              </div>
            </div>
          </div>

          {(app.recommendedAmount || app.siteVisitNotes) && (
            <div className="details-card" style={{ marginTop: '1.5rem' }}>
              <h3>Officer Recommendation</h3>
              <div className="info-grid">
                <div className="info-item">
                  <span className="info-label">Recommended Amt</span>
                  <span className="info-value">₹{app.recommendedAmount?.toLocaleString()}</span>
                </div>
                <div className="info-item">
                  <span className="info-label">Site Visit Date</span>
                  <span className="info-value">{app.siteVisitDate}</span>
                </div>
                <div className="info-item">
                  <span className="info-label">Recommendation</span>
                  <span className="info-value">{app.loanOfficerRecommendation}</span>
                </div>
              </div>
              <div className="info-item" style={{ marginTop: '1rem' }}>
                <span className="info-label">Notes</span>
                <span className="info-value">{app.siteVisitNotes}</span>
              </div>
            </div>
          )}
        </div>

        <div className="action-sidebar">
          {app.status === 'DRAFT' && ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <div className="details-card action-form">
              <h3>Submit Application</h3>
              <p className="info-label">Please verify all KYC and borrower documents before submitting.</p>
              <button className="btn-primary" onClick={handleSubmitApp} disabled={actionLoading}>
                {actionLoading ? 'Processing...' : 'Submit Application'}
              </button>
            </div>
          )}

          {canRecommend && (
            <form className="details-card action-form" onSubmit={handleRecommend}>
              <h3>Add Recommendation</h3>
              <div className="form-group">
                <label className="info-label">Recommended Amount</label>
                <input 
                  type="number" 
                  value={recommendData.recommendedAmount}
                  onChange={e => setRecommendData({...recommendData, recommendedAmount: e.target.value})}
                  required
                />
              </div>
              <div className="form-group">
                <label className="info-label">Site Visit Date</label>
                <input 
                  type="date" 
                  value={recommendData.siteVisitDate}
                  onChange={e => setRecommendData({...recommendData, siteVisitDate: e.target.value})}
                  required
                />
              </div>
              <div className="form-group">
                <label className="info-label">Recommendation</label>
                <select 
                  value={recommendData.recommendation}
                  onChange={e => setRecommendData({...recommendData, recommendation: e.target.value})}
                >
                  <option value="APPROVE">Approve</option>
                  <option value="REJECT">Reject</option>
                </select>
              </div>
              <div className="form-group">
                <label className="info-label">Site Visit Notes</label>
                <textarea 
                  value={recommendData.siteVisitNotes}
                  onChange={e => setRecommendData({...recommendData, siteVisitNotes: e.target.value})}
                  required
                />
              </div>
              <button type="submit" className="btn-primary" disabled={actionLoading}>
                {actionLoading ? 'Saving...' : 'Submit Recommendation'}
              </button>
            </form>
          )}

          {canReview && (
            <form className="details-card action-form" onSubmit={handleReview}>
              <h3>Review Application</h3>
              <div className="form-group">
                <label className="info-label">Decision</label>
                <select 
                  value={reviewData.decision}
                  onChange={e => setReviewData({...reviewData, decision: e.target.value})}
                >
                  <option value="APPROVE">Approve</option>
                  <option value="REJECT">Reject</option>
                  <option value="SEND_BACK">Send Back to Draft</option>
                </select>
              </div>
              
              {reviewData.decision === 'REJECT' && (
                <div className="form-group">
                  <label className="info-label">Rejection Code</label>
                  <input 
                    type="text" 
                    placeholder="e.g. LOW_CIBIL, HIGH_RISK"
                    value={reviewData.rejectionReasonCode}
                    onChange={e => setReviewData({...reviewData, rejectionReasonCode: e.target.value})}
                    required
                  />
                </div>
              )}
              
              <div className="form-group">
                <label className="info-label">Remarks</label>
                <textarea 
                  value={reviewData.remarks}
                  onChange={e => setReviewData({...reviewData, remarks: e.target.value})}
                  required
                />
              </div>
              <button type="submit" className="btn-primary" disabled={actionLoading}>
                {actionLoading ? 'Processing...' : 'Submit Review'}
              </button>
            </form>
          )}

          {canCreateLoan && (
            <div className="details-card action-form">
              <h3>Generate Loan</h3>
              <div className="alert-info">
                <MdInfo size={24} />
                <span>Application is approved. Generate the loan to lock in product rates and create the EMI schedule.</span>
              </div>
              <button className="btn-primary" onClick={handleCreateLoan} disabled={actionLoading}>
                {actionLoading ? 'Generating...' : 'Generate Loan'}
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default LoanApplicationDetails;
