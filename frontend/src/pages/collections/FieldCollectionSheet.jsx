import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
import { 
  getDailySheet, 
  generateDailySheet, 
  recordCollection, 
  recordMissedCollection 
} from '../../api/collectionApi';
import { MdArrowBack, MdCalendarToday, MdRefresh, MdWarning, MdCheckCircle, MdPayment, MdCancel, MdMap } from 'react-icons/md';
import './Collections.css';

const FieldCollectionSheet = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [date, setDate] = useState(new Date().toISOString().split('T')[0]);
  const [plans, setPlans] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  // Modal State
  const [activePlan, setActivePlan] = useState(null);
  const [paymentAmount, setPaymentAmount] = useState('');
  const [paymentMode, setPaymentMode] = useState('CASH');
  const [transactionRef, setTransactionRef] = useState('');
  const [notes, setNotes] = useState('');
  const [submitting, setSubmitting] = useState(false);

  // We use the logged-in user's actual ID as officerId
  // In a real system, the token provides this, or we fallback to user.id if it's available.
  const officerId = user?.id || '00000000-0000-0000-0000-000000000000'; 

  const fetchPlans = async () => {
    if (!officerId) return;
    setLoading(true);
    setError(null);
    try {
      const data = await getDailySheet(officerId, date);
      setPlans(data || []);
    } catch (err) {
      console.error(err);
      setError('Failed to fetch daily sheet. Make sure it is generated.');
      setPlans([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPlans();
  }, [date, officerId]);

  const handleGenerateSheet = async () => {
    setLoading(true);
    setError(null);
    setSuccess(null);
    try {
      const data = await generateDailySheet(officerId, date);
      setPlans(data || []);
      setSuccess('Daily sheet generated successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate sheet.');
    } finally {
      setLoading(false);
    }
  };

  const handleRecordSubmit = async (e) => {
    e.preventDefault();
    if (!activePlan) return;
    
    setSubmitting(true);
    setError(null);
    
    try {
      await recordCollection(activePlan.planId, {
        paymentAmount: parseFloat(paymentAmount),
        paymentMode,
        transactionRef: transactionRef || undefined,
        notes: notes || undefined
      });
      setSuccess('Collection recorded successfully.');
      setActivePlan(null);
      fetchPlans(); // Refresh
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to record collection.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleMarkMissed = async (planId) => {
    if (!window.confirm('Are you sure you want to mark this collection as missed?')) return;
    setLoading(true);
    setError(null);
    try {
      await recordMissedCollection(planId, {
        reason: 'Officer unable to collect / Customer unavailable',
        gpsLat: 0.0,
        gpsLng: 0.0
      });
      setSuccess('Collection marked as missed.');
      fetchPlans(); // Refresh
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to mark collection as missed.');
      setLoading(false);
    }
  };

  const openRecordModal = (plan) => {
    setActivePlan(plan);
    setPaymentAmount(plan.expectedAmount);
    setPaymentMode('CASH');
    setTransactionRef('');
    setNotes('');
  };

  return (
    <div className="collections-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/collections')} style={{background: 'none', border: 'none', color: 'var(--color-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', marginBottom: '1rem'}}>
            <MdArrowBack size={20} />
            <span>Back to Dashboard</span>
          </button>
          <h1>Field Collection Sheet</h1>
          <p>Manage your daily collection targets and record field collections.</p>
        </div>
      </div>

      <div className="controls-bar">
        <div className="date-picker-group">
          <MdCalendarToday size={20} color="var(--color-text-light)" />
          <label>Select Date:</label>
          <input 
            type="date" 
            value={date}
            onChange={(e) => setDate(e.target.value)}
          />
        </div>
        <button className="btn-primary" onClick={handleGenerateSheet} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <MdRefresh size={20} />
          <span>Generate Sheet</span>
        </button>
      </div>

      {error && (
        <div className="error-banner" style={{ backgroundColor: '#fee2e2', color: '#991b1b', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}

      {success && (
        <div className="success-banner" style={{ backgroundColor: '#dcfce7', color: '#166534', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <MdCheckCircle size={20} />
          <span>{success}</span>
        </div>
      )}

      <div className="table-card">
        <div className="table-responsive">
          <table className="data-table">
            <thead>
              <tr>
                <th>Borrower</th>
                <th>Loan No.</th>
                <th>EMI Details</th>
                <th>Expected Amount</th>
                <th>Status</th>
                <th className="actions-col" style={{textAlign: 'right'}}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading && plans.length === 0 ? (
                <tr>
                  <td colSpan="6">
                    <div className="table-loading">Loading collection plans...</div>
                  </td>
                </tr>
              ) : plans.length === 0 ? (
                <tr>
                  <td colSpan="6">
                    <div className="table-empty">
                      <MdMap size={48} className="empty-icon" style={{ opacity: 0.3, color: '#94a3b8' }} />
                      <h3>No plans found for {date}</h3>
                      <p>Click "Generate Sheet" to create the collection plan for today.</p>
                    </div>
                  </td>
                </tr>
              ) : (
                plans.map((plan) => (
                  <tr key={plan.planId}>
                    <td>
                      <div className="name-cell">{plan.borrowerName}</div>
                    </td>
                    <td>{plan.loanNumber || plan.loanId?.substring(0, 8)}</td>
                    <td>Inst. #{plan.installmentNumber}</td>
                    <td style={{ fontWeight: 600 }}>₹{plan.expectedAmount}</td>
                    <td>
                      <span className={`status-badge status-${plan.status || 'PENDING'}`}>
                        {plan.status || 'PENDING'}
                      </span>
                    </td>
                    <td className="actions-cell">
                      {(!plan.status || plan.status === 'PENDING') && (
                        <>
                          <button 
                            className="btn-primary" 
                            style={{ padding: '0.35rem 0.75rem', fontSize: '0.8rem', display: 'flex', alignItems: 'center', gap: '0.25rem' }}
                            onClick={() => openRecordModal(plan)}
                          >
                            <MdPayment size={14} /> Record
                          </button>
                          <button 
                            className="btn-secondary" 
                            style={{ padding: '0.35rem 0.75rem', fontSize: '0.8rem', backgroundColor: '#fee2e2', color: '#991b1b', border: 'none' }}
                            onClick={() => handleMarkMissed(plan.planId)}
                          >
                            <MdCancel size={14} /> Missed
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Record Payment Modal */}
      {activePlan && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Record Collection</h3>
              <button className="close-btn" onClick={() => setActivePlan(null)}>✕</button>
            </div>
            <form onSubmit={handleRecordSubmit}>
              <div className="modal-body">
                <div style={{ marginBottom: '1.5rem', padding: '1rem', backgroundColor: '#f8fafc', borderRadius: 'var(--radius-md)', border: '1px solid #e2e8f0' }}>
                  <p style={{ margin: '0 0 0.5rem 0' }}><strong>Borrower:</strong> {activePlan.borrowerName}</p>
                  <p style={{ margin: '0 0 0.5rem 0' }}><strong>Expected:</strong> ₹{activePlan.expectedAmount}</p>
                </div>

                <div className="form-group">
                  <label>Amount Collected (₹) *</label>
                  <input 
                    type="number" 
                    step="0.01"
                    min="1"
                    value={paymentAmount} 
                    onChange={(e) => setPaymentAmount(e.target.value)}
                    required 
                  />
                </div>

                <div className="form-group">
                  <label>Payment Mode *</label>
                  <select 
                    value={paymentMode} 
                    onChange={(e) => setPaymentMode(e.target.value)}
                  >
                    <option value="CASH">Cash</option>
                    <option value="UPI">UPI / Digital</option>
                    <option value="BANK_TRANSFER">Bank Transfer</option>
                  </select>
                </div>

                {paymentMode !== 'CASH' && (
                  <div className="form-group">
                    <label>Transaction Reference *</label>
                    <input 
                      type="text" 
                      value={transactionRef} 
                      onChange={(e) => setTransactionRef(e.target.value)}
                      required={paymentMode !== 'CASH'} 
                    />
                  </div>
                )}

                <div className="form-group">
                  <label>Notes</label>
                  <input 
                    type="text" 
                    value={notes} 
                    onChange={(e) => setNotes(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" className="btn-secondary" onClick={() => setActivePlan(null)} disabled={submitting}>Cancel</button>
                <button type="submit" className="btn-primary" disabled={submitting}>
                  {submitting ? 'Recording...' : 'Record Payment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default FieldCollectionSheet;
