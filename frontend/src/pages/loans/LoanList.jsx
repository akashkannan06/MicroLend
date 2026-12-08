import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { searchLoans } from '../../api/loanApi';
import { MdVisibility, MdChevronLeft, MdChevronRight, MdWarning } from 'react-icons/md';
import './LoanList.css';

const LoanList = () => {
  const navigate = useNavigate();
  const [loans, setLoans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  const [statusFilter, setStatusFilter] = useState('ACTIVE');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const fetchLoans = async (status = '', pageNum = 0) => {
    try {
      setLoading(true);
      setError(null);
      const data = await searchLoans(null, null, status || null, pageNum, 10);
      setLoans(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
      setPage(data.number);
    } catch (err) {
      setError('Failed to fetch loans. Please try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLoans(statusFilter, 0);
  }, [statusFilter]);

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      fetchLoans(statusFilter, newPage);
    }
  };

  return (
    <div className="loan-list-container">
      <div className="page-header">
        <div className="header-titles">
          <h1>Loans</h1>
          <p>Track active and closed loans.</p>
        </div>
      </div>

      <div className="filter-bar">
        <select 
          value={statusFilter} 
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="">All Statuses</option>
          <option value="PENDING_DISBURSEMENT">Pending Disbursement</option>
          <option value="ACTIVE">Active</option>
          <option value="CLOSED">Closed</option>
          <option value="FORECLOSED">Foreclosed</option>
          <option value="WRITTEN_OFF">Written Off</option>
        </select>
      </div>

      {error && (
        <div className="error-banner">
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}

      <div className="table-card">
        {loading ? (
          <div className="table-loading">
            <div className="spinner"></div>
            <p>Loading loans...</p>
          </div>
        ) : loans.length === 0 ? (
          <div className="table-empty">
            <h3>No Loans Found</h3>
            <p>No loans match your current filters.</p>
          </div>
        ) : (
          <>
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Loan Number</th>
                    <th>Borrower Name</th>
                    <th>Product</th>
                    <th className="amt-cell">Principal Amount</th>
                    <th>Status</th>
                    <th>Disbursement Date</th>
                    <th className="actions-col">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {loans.map((loan) => (
                    <tr key={loan.loanId}>
                      <td className="brn-cell">{loan.loanNumber}</td>
                      <td className="name-cell">{loan.borrowerName}</td>
                      <td>{loan.productName}</td>
                      <td className="amt-cell">₹{loan.principalAmount?.toLocaleString()}</td>
                      <td>
                        <span className={`status-badge loan-${loan.loanStatus?.toLowerCase()}`}>
                          {loan.loanStatus}
                        </span>
                      </td>
                      <td>{new Date(loan.disbursementDate).toLocaleDateString()}</td>
                      <td className="actions-cell">
                        <button 
                          className="icon-btn" 
                          title="View Details"
                          onClick={() => navigate(`/loans/${loan.loanId}`)}
                        >
                          <MdVisibility size={18} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination">
              <span className="page-info">
                Showing {loans.length > 0 ? page * 10 + 1 : 0} to {Math.min((page + 1) * 10, totalElements)} of {totalElements} entries
              </span>
              <div className="page-controls">
                <button 
                  className="page-btn" 
                  disabled={page === 0}
                  onClick={() => handlePageChange(page - 1)}
                >
                  <MdChevronLeft size={20} />
                </button>
                <span className="current-page">Page {page + 1} of {totalPages || 1}</span>
                <button 
                  className="page-btn" 
                  disabled={page >= totalPages - 1}
                  onClick={() => handlePageChange(page + 1)}
                >
                  <MdChevronRight size={20} />
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default LoanList;
