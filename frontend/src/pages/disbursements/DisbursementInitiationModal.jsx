import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { initiateDisbursement } from '../../api/disbursementApi';
import { getBorrowerBankAccounts, verifyBankAccount } from '../../api/bankAccountApi';
import './Disbursements.css';

const DisbursementInitiationModal = ({ loan, onClose, onSuccess }) => {
  const { user } = useAuth();
  const [mode, setMode] = useState('CASH');
  const [bankAccounts, setBankAccounts] = useState([]);
  const [selectedAccountId, setSelectedAccountId] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (mode !== 'CASH' && loan) {
      fetchBankAccounts();
    }
  }, [mode, loan]);

  const fetchBankAccounts = async () => {
    try {
      const data = await getBorrowerBankAccounts(loan.borrowerId);
      setBankAccounts(data);
    } catch (err) {
      console.error('Failed to fetch bank accounts:', err);
    }
  };

  const handleVerify = async (accountId) => {
    try {
      setLoading(true);
      setError('');
      await verifyBankAccount(accountId);
      await fetchBankAccounts(); // Refresh to get updated status
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to verify bank account.');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (mode !== 'CASH' && !selectedAccountId) {
      setError('Please select a verified bank account.');
      return;
    }
    
    if (mode !== 'CASH') {
      const selectedAccount = bankAccounts.find(a => a.id === selectedAccountId);
      if (selectedAccount?.verificationStatus !== 'VERIFIED') {
        setError('Selected bank account must be VERIFIED.');
        return;
      }
    }

    try {
      setLoading(true);
      setError('');
      
      const payload = {
        loanId: loan.loanId,
        amount: loan.principalAmount,
        mode: mode,
        initiatedBy: user.id,
        bankAccountId: mode === 'CASH' ? null : selectedAccountId
      };

      await initiateDisbursement(payload);
      onSuccess();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to initiate disbursement.');
      setLoading(false);
    }
  };

  if (!loan) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <h3>Initiate Disbursement</h3>
        {error && <div className="error-message">{error}</div>}
        
        <div className="form-group">
          <label>Loan Number</label>
          <input type="text" className="form-control" value={loan.loanNumber} disabled />
        </div>
        
        <div className="form-group">
          <label>Borrower</label>
          <input type="text" className="form-control" value={loan.borrowerName} disabled />
        </div>
        
        <div className="form-group">
          <label>Disbursement Amount</label>
          <input type="text" className="form-control" value={loan.principalAmount} disabled />
        </div>
        
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Disbursement Mode</label>
            <select 
              className="form-control" 
              value={mode} 
              onChange={(e) => setMode(e.target.value)}
              disabled={loading}
            >
              <option value="CASH">CASH</option>
              <option value="NEFT">NEFT</option>
              <option value="RTGS">RTGS</option>
              <option value="UPI">UPI</option>
            </select>
          </div>
          
          {mode !== 'CASH' && (
            <div className="form-group">
              <label>Select Bank Account</label>
              {bankAccounts.length === 0 ? (
                <p style={{ color: 'var(--text-secondary)' }}>No bank accounts found for borrower.</p>
              ) : (
                bankAccounts.map(account => (
                  <div 
                    key={account.id} 
                    className={`bank-account-card ${selectedAccountId === account.id ? 'selected' : ''}`}
                    onClick={() => setSelectedAccountId(account.id)}
                  >
                    <div className="account-details">
                      <p>{account.bankName} - {account.accountNumber}</p>
                      <small>IFSC: {account.ifscCode}</small>
                    </div>
                    <div>
                      <span className={`status-badge ${account.verificationStatus === 'VERIFIED' ? 'verified' : 'unverified'}`}>
                        {account.verificationStatus}
                      </span>
                      {account.verificationStatus !== 'VERIFIED' && (
                        <button 
                          type="button" 
                          className="action-btn verify-btn"
                          onClick={(e) => {
                            e.stopPropagation();
                            handleVerify(account.id);
                          }}
                          disabled={loading}
                        >
                          Verify
                        </button>
                      )}
                    </div>
                  </div>
                ))
              )}
            </div>
          )}

          <div className="modal-actions">
            <button type="button" className="cancel-btn" onClick={onClose} disabled={loading}>
              Cancel
            </button>
            <button type="submit" className="submit-btn" disabled={loading || (mode !== 'CASH' && !selectedAccountId)}>
              {loading ? 'Processing...' : 'Initiate'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default DisbursementInitiationModal;
