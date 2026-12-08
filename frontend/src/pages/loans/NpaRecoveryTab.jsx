import React, { useState, useEffect } from 'react';
import { 
  getLoanDelinquency, 
  getEwsScore, 
  getLoanRecoveryPlans, 
  getLoanRestructuringRequests,
  generateLegalNotice,
  submitWriteOffRequest,
  submitRestructuringRequest,
  createRecoveryPlan
} from '../../api/npaApi';
import { useAuth } from '../../hooks/useAuth';
import { MdWarning, MdGavel, MdMoneyOff, MdAutorenew, MdAssignment, MdClose, MdCheckCircle } from 'react-icons/md';
import './NpaRecoveryTab.css';

const Modal = ({ isOpen, onClose, title, children }) => {
  if (!isOpen) return null;
  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <div className="modal-header">
          <h3>{title}</h3>
          <button className="close-btn" onClick={onClose}><MdClose size={20} /></button>
        </div>
        {children}
      </div>
    </div>
  );
};

const NpaRecoveryTab = ({ loanId, loanStatus }) => {
  const { user } = useAuth();
  
  const [delinquency, setDelinquency] = useState(null);
  const [ews, setEws] = useState(null);
  const [recoveryPlans, setRecoveryPlans] = useState([]);
  const [restructuringReqs, setRestructuringReqs] = useState([]);
  
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  const [actionLoading, setActionLoading] = useState(false);

  // Modals state
  const [isWriteOffOpen, setWriteOffOpen] = useState(false);
  const [isRestructuringOpen, setRestructuringOpen] = useState(false);
  const [isRecoveryPlanOpen, setRecoveryPlanOpen] = useState(false);
  
  // Forms state
  const [writeOffData, setWriteOffData] = useState({ reason: '', amount: '' });
  const [restructuringData, setRestructuringData] = useState({ hardshipReason: '', revisedTenureMonths: 12 });
  const [recoveryPlanData, setRecoveryPlanData] = useState({ 
    assignedOfficerId: user.id, 
    actionPlanDate: new Date().toISOString().split('T')[0], 
    strategy: '', 
    followUpDate: '',
    remarks: ''
  });

  const fetchData = async () => {
    setLoading(true);
    try {
      // Delinquency might throw 404 if no record exists, so we catch errors individually
      let delData = null;
      try {
        delData = await getLoanDelinquency(loanId);
        setDelinquency(delData);
      } catch(err) {
        console.warn("No delinquency record");
      }

      try {
        const ewsData = await getEwsScore(loanId);
        setEws(ewsData);
      } catch(err) {
        console.warn("No EWS score");
      }

      try {
        const plans = await getLoanRecoveryPlans(loanId);
        setRecoveryPlans(plans);
      } catch(err) {
        console.warn("No recovery plans");
      }

      try {
        const reqs = await getLoanRestructuringRequests(loanId);
        setRestructuringReqs(reqs);
      } catch(err) {
        console.warn("No restructuring reqs");
      }

    } catch (err) {
      setError('Failed to fetch NPA & Recovery details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
    // eslint-disable-next-line
  }, [loanId]);

  const handleAction = async (actionFn, successMsg, closeModalFn) => {
    try {
      setActionLoading(true);
      setError(null);
      setSuccess(null);
      await actionFn();
      setSuccess(successMsg);
      if (closeModalFn) closeModalFn();
      await fetchData();
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Action failed.');
      if (closeModalFn) closeModalFn();
    } finally {
      setActionLoading(false);
    }
  };

  const handleGenerateNotice = () => {
    if (window.confirm("Are you sure you want to generate a Legal Notice for this loan?")) {
      handleAction(() => generateLegalNotice(loanId), "Legal Notice generated successfully.");
    }
  };

  const handleWriteOff = (e) => {
    e.preventDefault();
    handleAction(() => submitWriteOffRequest({ loanId, ...writeOffData }), "Write-off request submitted successfully.", () => setWriteOffOpen(false));
  };

  const handleRestructuring = (e) => {
    e.preventDefault();
    handleAction(() => submitRestructuringRequest({ loanId, ...restructuringData }), "Restructuring request submitted successfully.", () => setRestructuringOpen(false));
  };

  const handleRecoveryPlan = (e) => {
    e.preventDefault();
    handleAction(() => createRecoveryPlan({ loanId, ...recoveryPlanData }), "Recovery plan created successfully.", () => setRecoveryPlanOpen(false));
  };

  if (loading) return <div className="table-loading"><div className="spinner"></div></div>;

  return (
    <div className="npa-recovery-container">
      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}
      
      <h3 className="section-title">Delinquency Profile</h3>
      {delinquency ? (
        <div className="delinquency-profile">
          <div className="delinquency-card">
            <span className="label">Days Past Due (DPD)</span>
            <span className="value">{delinquency.daysPastDue} Days</span>
          </div>
          <div className="delinquency-card high-risk">
            <span className="label">Overdue Amount</span>
            <span className="value">₹{delinquency.overdueAmount?.toLocaleString()}</span>
          </div>
          <div className="delinquency-card">
            <span className="label">DPD Bucket</span>
            <span className="value">{delinquency.dpdBucket}</span>
          </div>
          <div className="delinquency-card warning">
            <span className="label">NPA Classification</span>
            <span className="value">{delinquency.npaClassification}</span>
          </div>
          {ews && (
            <div className={`delinquency-card ${ews.riskLevel === 'HIGH' ? 'high-risk' : ''}`}>
              <span className="label">EWS Risk Level</span>
              <span className="value">{ews.riskLevel} (Score: {ews.totalScore})</span>
            </div>
          )}
        </div>
      ) : (
        <div className="alert-info">No delinquency record found for this loan.</div>
      )}

      {loanStatus !== 'CLOSED' && loanStatus !== 'WRITTEN_OFF' && (
        <div className="npa-actions-bar">
          {['BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <button 
              className="btn-secondary" 
              onClick={handleGenerateNotice}
              disabled={!delinquency || delinquency.daysPastDue < 90 || actionLoading}
              title="Requires DPD >= 90"
            >
              <MdGavel size={20} />
              <span>Generate Legal Notice</span>
            </button>
          )}

          {['BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <button className="btn-secondary" style={{ color: '#b91c1c', borderColor: '#b91c1c' }} onClick={() => setWriteOffOpen(true)} disabled={actionLoading}>
              <MdMoneyOff size={20} />
              <span>Request Write-Off</span>
            </button>
          )}

          {['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <button className="btn-secondary" onClick={() => setRestructuringOpen(true)} disabled={actionLoading}>
              <MdAutorenew size={20} />
              <span>Request Restructuring</span>
            </button>
          )}

          {['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <button className="btn-primary" onClick={() => setRecoveryPlanOpen(true)} disabled={actionLoading}>
              <MdAssignment size={20} />
              <span>Create Recovery Plan</span>
            </button>
          )}
        </div>
      )}

      <h3 className="section-title">Recovery Action Plans</h3>
      <div className="table-responsive list-section">
        <table className="data-table">
          <thead>
            <tr>
              <th>Date</th>
              <th>Strategy</th>
              <th>Follow Up Date</th>
              <th>Assigned To</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {recoveryPlans.map(plan => (
              <tr key={plan.planId}>
                <td>{plan.actionPlanDate}</td>
                <td>{plan.strategy}</td>
                <td>{plan.followUpDate}</td>
                <td>{plan.assignedOfficer?.username || 'Unknown'}</td>
                <td><span className={`status-badge status-${plan.status?.toLowerCase()}`}>{plan.status}</span></td>
              </tr>
            ))}
            {recoveryPlans.length === 0 && (
              <tr><td colSpan="5" style={{ textAlign: 'center', padding: '2rem' }}>No recovery plans created yet.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <h3 className="section-title">Restructuring Requests</h3>
      <div className="table-responsive list-section">
        <table className="data-table">
          <thead>
            <tr>
              <th>Reason</th>
              <th>Revised Tenure</th>
              <th>Requested By</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {restructuringReqs.map(req => (
              <tr key={req.requestId}>
                <td>{req.hardshipReason}</td>
                <td>{req.revisedTenureMonths} Months</td>
                <td>{req.requestedBy?.username || 'Unknown'}</td>
                <td><span className={`status-badge status-${req.status?.toLowerCase()}`}>{req.status}</span></td>
              </tr>
            ))}
            {restructuringReqs.length === 0 && (
              <tr><td colSpan="4" style={{ textAlign: 'center', padding: '2rem' }}>No restructuring requests found.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {/* Modals */}
      <Modal isOpen={isWriteOffOpen} onClose={() => setWriteOffOpen(false)} title="Request Write-Off">
        <form onSubmit={handleWriteOff}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label className="info-label">Amount (₹)</label>
              <input type="number" required value={writeOffData.amount} onChange={e => setWriteOffData({...writeOffData, amount: e.target.value})} />
            </div>
            <div className="form-group">
              <label className="info-label">Reason</label>
              <textarea required value={writeOffData.reason} onChange={e => setWriteOffData({...writeOffData, reason: e.target.value})} rows="3"></textarea>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setWriteOffOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" style={{ backgroundColor: '#b91c1c' }} disabled={actionLoading}>{actionLoading ? 'Submitting...' : 'Submit Request'}</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={isRestructuringOpen} onClose={() => setRestructuringOpen(false)} title="Request Restructuring">
        <form onSubmit={handleRestructuring}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label className="info-label">Hardship Reason</label>
              <textarea required value={restructuringData.hardshipReason} onChange={e => setRestructuringData({...restructuringData, hardshipReason: e.target.value})} rows="3"></textarea>
            </div>
            <div className="form-group">
              <label className="info-label">Revised Tenure (Months)</label>
              <input type="number" required min="1" value={restructuringData.revisedTenureMonths} onChange={e => setRestructuringData({...restructuringData, revisedTenureMonths: e.target.value})} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setRestructuringOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Submitting...' : 'Submit Request'}</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={isRecoveryPlanOpen} onClose={() => setRecoveryPlanOpen(false)} title="Create Recovery Plan">
        <form onSubmit={handleRecoveryPlan}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label className="info-label">Strategy</label>
              <textarea required value={recoveryPlanData.strategy} onChange={e => setRecoveryPlanData({...recoveryPlanData, strategy: e.target.value})} rows="2" placeholder="Describe the recovery strategy..."></textarea>
            </div>
            <div className="form-group">
              <label className="info-label">Follow-up Date</label>
              <input type="date" required value={recoveryPlanData.followUpDate} onChange={e => setRecoveryPlanData({...recoveryPlanData, followUpDate: e.target.value})} min={new Date().toISOString().split('T')[0]} />
            </div>
            <div className="form-group">
              <label className="info-label">Remarks (Optional)</label>
              <textarea value={recoveryPlanData.remarks} onChange={e => setRecoveryPlanData({...recoveryPlanData, remarks: e.target.value})} rows="2"></textarea>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setRecoveryPlanOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Creating...' : 'Create Plan'}</button>
          </div>
        </form>
      </Modal>

    </div>
  );
};

export default NpaRecoveryTab;
