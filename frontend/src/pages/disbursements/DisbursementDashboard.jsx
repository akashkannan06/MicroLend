import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { searchLoanApplications, searchLoans, createLoan } from '../../api/loanApi';
import { 
  getPendingCashApprovals, 
  approveCashDisbursement,
  generateBulkNeftBatch
} from '../../api/disbursementApi';
import DisbursementInitiationModal from './DisbursementInitiationModal';
import './Disbursements.css';

const DisbursementDashboard = () => {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState('CREATE_LOAN');
  const [applications, setApplications] = useState([]);
  const [loans, setLoans] = useState([]);
  const [cashApprovals, setCashApprovals] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [selectedLoanForDisbursement, setSelectedLoanForDisbursement] = useState(null);

  useEffect(() => {
    fetchData();
  }, [activeTab]);

  const fetchData = async () => {
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      if (activeTab === 'CREATE_LOAN') {
        const data = await searchLoanApplications(null, null, 'APPROVED', 0, 50);
        setApplications(data.content || []);
      } else if (activeTab === 'PENDING_DISBURSEMENT') {
        const data = await searchLoans(null, null, 'PENDING_DISBURSEMENT', 0, 50);
        setLoans(data.content || []);
      } else if (activeTab === 'CASH_APPROVALS') {
        const data = await getPendingCashApprovals();
        setCashApprovals(data || []);
      } else if (activeTab === 'BULK_NEFT') {
        // Just empty state for bulk NEFT since we'll generate it on demand
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to fetch data.');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateLoan = async (applicationId) => {
    try {
      setLoading(true);
      await createLoan({ applicationId });
      setSuccess('Loan account created successfully and moved to Pending Disbursement.');
      fetchData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create loan.');
      setLoading(false);
    }
  };

  const handleApproveCash = async (disbursementId) => {
    try {
      setLoading(true);
      await approveCashDisbursement(disbursementId, { approvedBy: user.id });
      setSuccess('Cash disbursement approved successfully.');
      fetchData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to approve cash disbursement.');
      setLoading(false);
    }
  };

  const handleGenerateBulkNeft = async () => {
    if (!user.branchId) {
      setError('User is not associated with a branch.');
      return;
    }
    
    try {
      setLoading(true);
      const blob = await generateBulkNeftBatch({ branchId: user.branchId, generatedBy: user.id });
      
      const url = window.URL.createObjectURL(new Blob([blob]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `neft_batch_${Date.now()}.csv`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      
      setSuccess('Bulk NEFT batch generated successfully.');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate bulk NEFT batch.');
    } finally {
      setLoading(false);
    }
  };

  const hasRole = (roles) => {
    return roles.includes(user?.role);
  };

  return (
    <div className="disbursement-dashboard">
      <h2>Disbursement Management</h2>
      
      {error && <div className="error-message">{error}</div>}
      {success && <div className="success-message">{success}</div>}
      
      <div className="disbursement-tabs">
        <button 
          className={`disbursement-tab ${activeTab === 'CREATE_LOAN' ? 'active' : ''}`}
          onClick={() => setActiveTab('CREATE_LOAN')}
        >
          Ready for Loan Creation
        </button>
        <button 
          className={`disbursement-tab ${activeTab === 'PENDING_DISBURSEMENT' ? 'active' : ''}`}
          onClick={() => setActiveTab('PENDING_DISBURSEMENT')}
        >
          Pending Disbursement
        </button>
        {hasRole(['BRANCH_MANAGER', 'ADMIN']) && (
          <button 
            className={`disbursement-tab ${activeTab === 'CASH_APPROVALS' ? 'active' : ''}`}
            onClick={() => setActiveTab('CASH_APPROVALS')}
          >
            Cash Approvals
          </button>
        )}
        {hasRole(['BRANCH_MANAGER', 'ADMIN']) && (
          <button 
            className={`disbursement-tab ${activeTab === 'BULK_NEFT' ? 'active' : ''}`}
            onClick={() => setActiveTab('BULK_NEFT')}
          >
            Bulk NEFT Generation
          </button>
        )}
      </div>

      <div className="data-table-container">
        {loading ? (
          <div className="empty-state">Loading...</div>
        ) : activeTab === 'CREATE_LOAN' ? (
          applications.length > 0 ? (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Application Number</th>
                  <th>Borrower</th>
                  <th>Product</th>
                  <th>Recommended Amt</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {applications.map(app => (
                  <tr key={app.applicationId}>
                    <td>{app.applicationNumber}</td>
                    <td>{app.borrowerName}</td>
                    <td>{app.productName}</td>
                    <td>₹{app.recommendedAmount || app.appliedAmount}</td>
                    <td>
                      <button 
                        className="action-btn"
                        onClick={() => handleCreateLoan(app.applicationId)}
                      >
                        Create Loan Account
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div className="empty-state">No approved applications ready for loan creation.</div>
          )
        ) : activeTab === 'PENDING_DISBURSEMENT' ? (
          loans.length > 0 ? (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Loan Number</th>
                  <th>Borrower</th>
                  <th>Product</th>
                  <th>Amount</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {loans.map(loan => (
                  <tr key={loan.loanId}>
                    <td>{loan.loanNumber}</td>
                    <td>{loan.borrowerName}</td>
                    <td>{loan.productName}</td>
                    <td>₹{loan.principalAmount}</td>
                    <td>
                      <button 
                        className="action-btn"
                        onClick={() => setSelectedLoanForDisbursement(loan)}
                      >
                        Initiate Disbursement
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div className="empty-state">No loans pending disbursement.</div>
          )
        ) : activeTab === 'CASH_APPROVALS' ? (
          cashApprovals.length > 0 ? (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Ref Number</th>
                  <th>Loan ID</th>
                  <th>Amount</th>
                  <th>Initiated By</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {cashApprovals.map(approval => (
                  <tr key={approval.disbursementId}>
                    <td>{approval.referenceNumber || 'N/A'}</td>
                    <td>{approval.loanId.substring(0, 8)}...</td>
                    <td>₹{approval.amount}</td>
                    <td>{approval.initiatedBy}</td>
                    <td>
                      <button 
                        className="action-btn"
                        onClick={() => handleApproveCash(approval.disbursementId)}
                      >
                        Approve Cash
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div className="empty-state">No cash disbursements pending approval.</div>
          )
        ) : activeTab === 'BULK_NEFT' ? (
          <div className="empty-state" style={{ padding: '60px' }}>
            <p style={{ marginBottom: '20px' }}>Generate a CSV batch file of all pending NEFT/RTGS disbursements for your branch.</p>
            <button 
              className="action-btn" 
              style={{ fontSize: '1.1rem', padding: '12px 24px' }}
              onClick={handleGenerateBulkNeft}
            >
              Generate NEFT Batch
            </button>
          </div>
        ) : null}
      </div>

      {selectedLoanForDisbursement && (
        <DisbursementInitiationModal 
          loan={selectedLoanForDisbursement}
          onClose={() => setSelectedLoanForDisbursement(null)}
          onSuccess={() => {
            setSelectedLoanForDisbursement(null);
            setSuccess('Disbursement initiated successfully.');
            fetchData();
          }}
        />
      )}
    </div>
  );
};

export default DisbursementDashboard;
