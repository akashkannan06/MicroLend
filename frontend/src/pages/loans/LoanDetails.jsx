import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  getLoan, 
  getEmiSchedule, 
  getOutstanding, 
  getRepaymentHistory,
  initiateDisbursement,
  approveDisbursement,
  recordRepayment,
  prepayLoan,
  forecloseLoan
} from '../../api/loanApi';
import { useAuth } from '../../hooks/useAuth';
import { MdArrowBack, MdCheckCircle, MdWarning, MdClose, MdPayment, MdMoneyOff } from 'react-icons/md';
import NpaRecoveryTab from './NpaRecoveryTab';
import RestructuringTab from './RestructuringTab';
import './LoanDetails.css';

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

const LoanDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [loan, setLoan] = useState(null);
  const [schedule, setSchedule] = useState([]);
  const [repayments, setRepayments] = useState([]);
  const [outstanding, setOutstanding] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  const [activeTab, setActiveTab] = useState('SCHEDULE');
  
  // Modals state
  const [isDisburseModalOpen, setDisburseModalOpen] = useState(false);
  const [isRepayModalOpen, setRepayModalOpen] = useState(false);
  const [isForecloseModalOpen, setForecloseModalOpen] = useState(false);
  
  const [actionLoading, setActionLoading] = useState(false);
  
  // Forms state
  const [disburseData, setDisburseData] = useState({ mode: 'CASH', bankAccountId: '' });
  const [repayData, setRepayData] = useState({ paymentAmount: '', paymentMode: 'CASH', transactionRef: '', receiptNumber: '', paymentDate: new Date().toISOString().split('T')[0], collectionDate: new Date().toISOString().split('T')[0] });
  const [forecloseData, setForecloseData] = useState({ paymentMode: 'CASH', transactionRef: '' });

  const fetchData = async () => {
    try {
      setLoading(true);
      const [loanData, scheduleData, outstandingData, repaymentData] = await Promise.all([
        getLoan(id),
        getEmiSchedule(id),
        getOutstanding(id),
        getRepaymentHistory(id, 0, 100) // fetch up to 100 for view
      ]);
      setLoan(loanData);
      setSchedule(scheduleData);
      setOutstanding(outstandingData);
      setRepayments(repaymentData.content);
    } catch (err) {
      setError('Failed to fetch loan details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [id]);

  const handleAction = async (actionFn, successMsg, closeModalFn) => {
    try {
      setActionLoading(true);
      setError(null);
      setSuccess(null);
      await actionFn();
      setSuccess(successMsg);
      closeModalFn();
      await fetchData();
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Action failed.');
      closeModalFn();
    } finally {
      setActionLoading(false);
    }
  };

  const handleInitiateDisbursement = (e) => {
    e.preventDefault();
    handleAction(() => initiateDisbursement({ loanId: id, mode: disburseData.mode, initiatedBy: user.id }), 'Disbursement initiated. Pending approval.', () => setDisburseModalOpen(false));
  };
  
  const handleApproveDisbursement = () => {
    // We assume there's a pending cash disbursement transaction ID. 
    // In a real app we'd fetch transactions and get the ID. For mock purposes, if loan is PENDING_DISBURSEMENT and we are Admin, we might just approve the first one, but the API requires disbursementId.
    // Let's assume the user initiated it and it's pending. Without the ID, we can't call it here properly unless we fetched disbursements. 
    // For simplicity, we will just show an info message that approval requires transaction view.
    alert("Approval requires Disbursement ID. (Backend API requires disbursementId)");
  };

  const handleRepayment = (e) => {
    e.preventDefault();
    handleAction(() => recordRepayment(id, repayData), 'Repayment recorded successfully.', () => setRepayModalOpen(false));
  };

  const handleForeclose = (e) => {
    e.preventDefault();
    handleAction(() => forecloseLoan(id, forecloseData), 'Loan foreclosed successfully.', () => setForecloseModalOpen(false));
  };

  if (loading) return <div className="loan-details-container"><div className="table-loading"><div className="spinner"></div></div></div>;
  if (!loan) return <div className="loan-details-container"><div className="error-banner">Loan not found.</div></div>;

  return (
    <div className="loan-details-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/loans')}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>Loan {loan.loanNumber}</h1>
          <p>Status: <span className={`status-badge loan-${loan.loanStatus?.toLowerCase()}`}>{loan.loanStatus}</span></p>
        </div>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="summary-cards-grid">
        <div className="summary-card">
          <span className="summary-label">Principal Amount</span>
          <span className="summary-value">₹{loan.principalAmount?.toLocaleString()}</span>
        </div>
        <div className="summary-card">
          <span className="summary-label">Outstanding Principal</span>
          <span className="summary-value" style={{ color: '#b91c1c' }}>₹{outstanding?.outstandingPrincipal?.toLocaleString()}</span>
        </div>
        <div className="summary-card">
          <span className="summary-label">Total Paid</span>
          <span className="summary-value" style={{ color: '#15803d' }}>₹{outstanding?.totalPaid?.toLocaleString()}</span>
        </div>
        <div className="summary-card">
          <span className="summary-label">Installments</span>
          <span className="summary-value" style={{ color: '#0284c7' }}>{outstanding?.paidInstallments} / {outstanding?.totalInstallments}</span>
        </div>
      </div>

      <div className="loan-actions-bar">
        {loan.loanStatus === 'PENDING_DISBURSEMENT' && user?.role === 'LOAN_OFFICER' && (
          <button className="btn-primary" onClick={() => setDisburseModalOpen(true)}>
            <MdPayment size={20} />
            <span>Initiate Disbursement</span>
          </button>
        )}
        
        {loan.loanStatus === 'ACTIVE' && ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
          <>
            <button className="btn-primary" onClick={() => setRepayModalOpen(true)}>
              <MdPayment size={20} />
              <span>Record Repayment</span>
            </button>
            
            {['BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
              <button className="btn-secondary" style={{ color: '#b91c1c', borderColor: '#b91c1c' }} onClick={() => setForecloseModalOpen(true)}>
                <MdMoneyOff size={20} />
                <span>Foreclose Loan</span>
              </button>
            )}
          </>
        )}
      </div>

      <div className="tabs-container">
        <div className="tabs-header">
          <button className={`tab-btn ${activeTab === 'SCHEDULE' ? 'active' : ''}`} onClick={() => setActiveTab('SCHEDULE')}>EMI Schedule</button>
          <button className={`tab-btn ${activeTab === 'HISTORY' ? 'active' : ''}`} onClick={() => setActiveTab('HISTORY')}>Repayment History</button>
          {['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role) && (
            <>
              <button className={`tab-btn ${activeTab === 'NPA' ? 'active' : ''}`} onClick={() => setActiveTab('NPA')}>NPA & Recovery</button>
              <button className={`tab-btn ${activeTab === 'RESTRUCTURING' ? 'active' : ''}`} onClick={() => setActiveTab('RESTRUCTURING')}>Restructuring</button>
            </>
          )}
        </div>
        
        <div className="tab-content">
          {activeTab === 'SCHEDULE' && (
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Installment #</th>
                    <th>Due Date</th>
                    <th className="amt-cell">Principal Due</th>
                    <th className="amt-cell">Interest Due</th>
                    <th className="amt-cell">Total Due</th>
                    <th className="amt-cell">Total Paid</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {schedule.map(emi => (
                    <tr key={emi.emiId}>
                      <td>{emi.installmentNumber}</td>
                      <td>{emi.dueDate}</td>
                      <td className="amt-cell">₹{emi.principalDue?.toLocaleString()}</td>
                      <td className="amt-cell">₹{emi.interestDue?.toLocaleString()}</td>
                      <td className="amt-cell">₹{emi.totalDue?.toLocaleString()}</td>
                      <td className="amt-cell">₹{emi.totalPaid?.toLocaleString()}</td>
                      <td>
                        <span className={`emi-status emi-${emi.paymentStatus?.toLowerCase()}`}>
                          {emi.paymentStatus}
                        </span>
                      </td>
                    </tr>
                  ))}
                  {schedule.length === 0 && (
                    <tr><td colSpan="7" style={{ textAlign: 'center', padding: '2rem' }}>No schedule generated yet.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          )}

          {activeTab === 'HISTORY' && (
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Receipt No</th>
                    <th>Date</th>
                    <th>Mode</th>
                    <th className="amt-cell">Principal</th>
                    <th className="amt-cell">Interest</th>
                    <th className="amt-cell">Total Amount</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {repayments.map(txn => (
                    <tr key={txn.transactionId}>
                      <td>{txn.receiptNumber}</td>
                      <td>{txn.paymentDate}</td>
                      <td>{txn.paymentMode}</td>
                      <td className="amt-cell">₹{txn.principalComponent?.toLocaleString()}</td>
                      <td className="amt-cell">₹{txn.interestComponent?.toLocaleString()}</td>
                      <td className="amt-cell" style={{ fontWeight: 'bold' }}>₹{txn.paymentAmount?.toLocaleString()}</td>
                      <td>{txn.status}</td>
                    </tr>
                  ))}
                  {repayments.length === 0 && (
                    <tr><td colSpan="7" style={{ textAlign: 'center', padding: '2rem' }}>No repayments recorded yet.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          )}

          {activeTab === 'NPA' && (
            <NpaRecoveryTab loanId={id} loanStatus={loan.loanStatus} />
          )}

          {activeTab === 'RESTRUCTURING' && (
            <RestructuringTab loanId={id} onScheduleUpdated={fetchData} />
          )}
        </div>
      </div>

      {/* MODALS */}
      
      <Modal isOpen={isDisburseModalOpen} onClose={() => setDisburseModalOpen(false)} title="Initiate Disbursement">
        <form onSubmit={handleInitiateDisbursement}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label className="info-label">Mode</label>
              <select value={disburseData.mode} onChange={e => setDisburseData({...disburseData, mode: e.target.value})}>
                <option value="CASH">CASH</option>
                <option value="NEFT">NEFT</option>
              </select>
            </div>
            {disburseData.mode !== 'CASH' && (
              <div className="form-group">
                <label className="info-label">Bank Account ID</label>
                <input type="text" required value={disburseData.bankAccountId} onChange={e => setDisburseData({...disburseData, bankAccountId: e.target.value})} />
              </div>
            )}
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setDisburseModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Initiating...' : 'Initiate'}</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={isRepayModalOpen} onClose={() => setRepayModalOpen(false)} title="Record Repayment">
        <form onSubmit={handleRepayment}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label className="info-label">Amount (₹)</label>
              <input type="number" required value={repayData.paymentAmount} onChange={e => setRepayData({...repayData, paymentAmount: e.target.value})} />
            </div>
            <div className="form-group">
              <label className="info-label">Payment Mode</label>
              <select value={repayData.paymentMode} onChange={e => setRepayData({...repayData, paymentMode: e.target.value})}>
                <option value="CASH">CASH</option>
                <option value="UPI">UPI</option>
                <option value="NEFT">NEFT</option>
                <option value="CHEQUE">CHEQUE</option>
              </select>
            </div>
            <div className="form-group">
              <label className="info-label">Transaction Ref</label>
              <input type="text" required value={repayData.transactionRef} onChange={e => setRepayData({...repayData, transactionRef: e.target.value})} />
            </div>
            <div className="form-group">
              <label className="info-label">Receipt Number</label>
              <input type="text" required value={repayData.receiptNumber} onChange={e => setRepayData({...repayData, receiptNumber: e.target.value})} />
            </div>
            <div className="form-group">
              <label className="info-label">Collection Date</label>
              <input type="date" required value={repayData.collectionDate} onChange={e => setRepayData({...repayData, collectionDate: e.target.value})} max={new Date().toISOString().split('T')[0]} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setRepayModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Saving...' : 'Record Payment'}</button>
          </div>
        </form>
      </Modal>

      <Modal isOpen={isForecloseModalOpen} onClose={() => setForecloseModalOpen(false)} title="Foreclose Loan">
        <form onSubmit={handleForeclose}>
          <div className="modal-body action-form">
            <div className="alert-info">
              <MdWarning size={24} style={{ color: '#b91c1c' }} />
              <span style={{ color: '#b91c1c' }}>Warning: This will calculate foreclosure charges and close the loan immediately. Ensure you have collected the total outstanding amount first.</span>
            </div>
            <div className="form-group">
              <label className="info-label">Payment Mode</label>
              <select value={forecloseData.paymentMode} onChange={e => setForecloseData({...forecloseData, paymentMode: e.target.value})}>
                <option value="CASH">CASH</option>
                <option value="UPI">UPI</option>
                <option value="NEFT">NEFT</option>
              </select>
            </div>
            <div className="form-group">
              <label className="info-label">Transaction Ref</label>
              <input type="text" required value={forecloseData.transactionRef} onChange={e => setForecloseData({...forecloseData, transactionRef: e.target.value})} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setForecloseModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" style={{ backgroundColor: '#b91c1c' }} disabled={actionLoading}>{actionLoading ? 'Processing...' : 'Foreclose Now'}</button>
          </div>
        </form>
      </Modal>

    </div>
  );
};

export default LoanDetails;
