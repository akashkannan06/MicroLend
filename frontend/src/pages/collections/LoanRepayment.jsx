import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  getOutstanding, 
  recordRepayment, 
  generateUpiPaymentLink 
} from '../../api/collectionApi';
import { MdArrowBack, MdSearch, MdWarning, MdCheckCircle, MdPayment, MdLink } from 'react-icons/md';
import './Collections.css';

const LoanRepayment = () => {
  const navigate = useNavigate();

  const [loanIdInput, setLoanIdInput] = useState('');
  const [loanId, setLoanId] = useState('');
  const [outstanding, setOutstanding] = useState(null);
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  // Repayment form state
  const [paymentAmount, setPaymentAmount] = useState('');
  const [paymentDate, setPaymentDate] = useState(new Date().toISOString().split('T')[0]);
  const [receiptNumber, setReceiptNumber] = useState(`REC-${Date.now()}`);
  const [transactionRef, setTransactionRef] = useState('');
  const [paymentMode, setPaymentMode] = useState('CASH');
  
  // UPI Link state
  const [upiLink, setUpiLink] = useState(null);
  const [generatingLink, setGeneratingLink] = useState(false);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!loanIdInput) return;
    
    setLoading(true);
    setError(null);
    setSuccess(null);
    setOutstanding(null);
    setUpiLink(null);
    
    try {
      const data = await getOutstanding(loanIdInput);
      setOutstanding(data);
      setLoanId(loanIdInput);
      setPaymentAmount(data.totalOutstandingAmount || '');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch loan details. Please check the Loan ID.');
    } finally {
      setLoading(false);
    }
  };

  const handleRepaymentSubmit = async (e) => {
    e.preventDefault();
    if (!loanId) return;
    
    setLoading(true);
    setError(null);
    setSuccess(null);
    
    try {
      await recordRepayment(loanId, {
        paymentAmount: parseFloat(paymentAmount),
        paymentDate,
        collectionDate: paymentDate,
        receiptNumber,
        transactionRef: transactionRef || `CASH-${Date.now()}`,
        paymentMode
      });
      setSuccess('Repayment recorded successfully.');
      
      // Refresh outstanding
      const data = await getOutstanding(loanId);
      setOutstanding(data);
      setReceiptNumber(`REC-${Date.now()}`);
      setTransactionRef('');
    } catch (err) {
      if (err.response?.data?.errors) {
        const errorMessages = Object.entries(err.response.data.errors)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join(', ');
        setError(errorMessages);
      } else {
        setError(err.response?.data?.message || 'Failed to record repayment.');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateUpiLink = async () => {
    if (!loanId || !paymentAmount) {
      setError('Please enter a valid payment amount first.');
      return;
    }
    
    setGeneratingLink(true);
    setError(null);
    
    try {
      const data = await generateUpiPaymentLink({
        loanId,
        amount: parseFloat(paymentAmount)
      });
      setUpiLink(data);
      setSuccess('UPI Payment Link generated successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate UPI link.');
    } finally {
      setGeneratingLink(false);
    }
  };

  return (
    <div className="collections-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/collections')} style={{background: 'none', border: 'none', color: 'var(--color-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', marginBottom: '1rem'}}>
            <MdArrowBack size={20} />
            <span>Back to Dashboard</span>
          </button>
          <h1>Direct Loan Repayment</h1>
          <p>Record a direct repayment against a specific loan account.</p>
        </div>
      </div>

      <div className="search-section">
        <form className="search-box" onSubmit={handleSearch}>
          <div style={{ flex: 1, display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            <label style={{ fontSize: '0.9rem', fontWeight: 500, color: 'var(--color-secondary)' }}>Enter Loan ID (UUID) *</label>
            <input 
              type="text" 
              placeholder="e.g. 123e4567-e89b-12d3-a456-426614174000"
              value={loanIdInput}
              onChange={(e) => setLoanIdInput(e.target.value)}
              required
              style={{ fontFamily: 'monospace' }}
            />
          </div>
          <button type="submit" className="btn-primary" disabled={loading} style={{ height: '42px', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <MdSearch size={20} />
            <span>Search Loan</span>
          </button>
        </form>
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

      {outstanding && (
        <div className="loan-details-card">
          <div className="loan-details-header">
            <h3 style={{ margin: 0, color: 'var(--color-secondary)' }}>Outstanding Details</h3>
            <span className="status-badge status-ACTIVE">Found</span>
          </div>
          <div className="loan-details-body">
            
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <div className="amount-highlight">
                <h4>Total Outstanding</h4>
                <div className="amount">₹{outstanding.totalOutstandingAmount || 0}</div>
              </div>
              
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-sm)' }}>
                  <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--color-text-light)' }}>Principal Outstanding</p>
                  <p style={{ margin: '0.25rem 0 0 0', fontWeight: 600 }}>₹{outstanding.principalOutstanding || 0}</p>
                </div>
                <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-sm)' }}>
                  <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--color-text-light)' }}>Interest Outstanding</p>
                  <p style={{ margin: '0.25rem 0 0 0', fontWeight: 600 }}>₹{outstanding.interestOutstanding || 0}</p>
                </div>
                <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-sm)' }}>
                  <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--color-text-light)' }}>Penalties</p>
                  <p style={{ margin: '0.25rem 0 0 0', fontWeight: 600 }}>₹{outstanding.penalties || 0}</p>
                </div>
                <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-sm)' }}>
                  <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--color-text-light)' }}>Overdue Amount</p>
                  <p style={{ margin: '0.25rem 0 0 0', fontWeight: 600, color: outstanding.overdueAmount > 0 ? '#dc2626' : '#16a34a' }}>
                    ₹{outstanding.overdueAmount || 0}
                  </p>
                </div>
              </div>
            </div>

            <div>
              <form onSubmit={handleRepaymentSubmit} style={{ background: 'white', border: '1px solid #e2e8f0', padding: '1.5rem', borderRadius: 'var(--radius-md)' }}>
                <h4 style={{ margin: '0 0 1.5rem 0', color: 'var(--color-secondary)' }}>Record Repayment</h4>
                
                <div className="form-group">
                  <label>Payment Amount (₹) *</label>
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

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label>Receipt Number *</label>
                    <input 
                      type="text" 
                      value={receiptNumber} 
                      onChange={(e) => setReceiptNumber(e.target.value)}
                      required 
                    />
                  </div>
                  <div className="form-group">
                    <label>Payment Date *</label>
                    <input 
                      type="date" 
                      value={paymentDate} 
                      onChange={(e) => setPaymentDate(e.target.value)}
                      required 
                    />
                  </div>
                </div>

                {paymentMode !== 'CASH' && (
                  <div className="form-group">
                    <label>Transaction Reference *</label>
                    <input 
                      type="text" 
                      value={transactionRef} 
                      onChange={(e) => setTransactionRef(e.target.value)}
                      required={paymentMode !== 'CASH'} 
                      placeholder="Bank UTR or UPI Txn ID"
                    />
                  </div>
                )}

                <div style={{ display: 'flex', gap: '1rem', marginTop: '1.5rem' }}>
                  <button type="submit" className="btn-primary" disabled={loading} style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem' }}>
                    <MdPayment size={18} />
                    <span>Submit Payment</span>
                  </button>
                  <button type="button" className="btn-secondary" onClick={handleGenerateUpiLink} disabled={generatingLink || !paymentAmount} style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem' }}>
                    <MdLink size={18} />
                    <span>{generatingLink ? 'Generating...' : 'Generate UPI Link'}</span>
                  </button>
                </div>
              </form>

              {upiLink && (
                <div className="payment-link-box">
                  <h4 style={{ margin: '0 0 0.5rem 0', color: 'var(--color-secondary)' }}>UPI Payment Link Generated</h4>
                  <p style={{ margin: '0 0 1rem 0', fontSize: '0.9rem', color: 'var(--color-text-light)' }}>
                    Amount: ₹{upiLink.amount} | Ref: {upiLink.referenceNumber}
                  </p>
                  {upiLink.qrCodeData ? (
                    <img src={upiLink.qrCodeData} alt="UPI QR Code" style={{ width: '150px', height: '150px' }} />
                  ) : (
                    <div className="qr-placeholder">QR Code Data</div>
                  )}
                  <p style={{ margin: '1rem 0 0 0', fontSize: '0.85rem' }}>
                    <a href={upiLink.paymentUrl} target="_blank" rel="noreferrer" style={{ color: 'var(--color-primary)', wordBreak: 'break-all' }}>
                      {upiLink.paymentUrl}
                    </a>
                  </p>
                  <p style={{ margin: '0.5rem 0 0 0', fontSize: '0.75rem', color: '#16a34a', fontWeight: 600 }}>Status: {upiLink.status}</p>
                </div>
              )}

            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default LoanRepayment;
