import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { searchLoanApplications } from '../../api/loanApi';
import { MdAdd, MdVisibility, MdChevronLeft, MdChevronRight, MdWarning } from 'react-icons/md';
import './LoanApplicationList.css';

const LoanApplicationList = () => {
  const navigate = useNavigate();
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const fetchApplications = async (status = '', pageNum = 0) => {
    try {
      setLoading(true);
      setError(null);
      // We don't filter by branchId or borrowerId currently, just status.
      const data = await searchLoanApplications(null, null, status || null, pageNum, 10);
      setApplications(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
      setPage(data.number);
    } catch (err) {
      setError('Failed to fetch applications. Please try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchApplications(statusFilter, 0);
  }, [statusFilter]);

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      fetchApplications(statusFilter, newPage);
    }
  };

  return (
    <div className="app-list-container">
      <div className="page-header">
        <div className="header-titles">
          <h1>Loan Applications</h1>
          <p>Track and manage the loan origination pipeline.</p>
        </div>
        <button className="btn-primary" onClick={() => navigate('/loan-applications/new')}>
          <MdAdd size={20} />
          <span>New Application</span>
        </button>
      </div>

      <div className="filter-bar">
        <select 
          value={statusFilter} 
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="">All Statuses</option>
          <option value="DRAFT">Draft</option>
          <option value="SUBMITTED">Submitted</option>
          <option value="UNDER_REVIEW">Under Review</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
          <option value="DISBURSED">Disbursed</option>
        </select>
        {/* We can add borrower search here later if needed */}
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
            <p>Loading applications...</p>
          </div>
        ) : applications.length === 0 ? (
          <div className="table-empty">
            <h3>No Applications Found</h3>
            <p>No applications match your current filters.</p>
          </div>
        ) : (
          <>
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>App Number</th>
                    <th>Borrower Name</th>
                    <th>Product</th>
                    <th className="amt-cell">Applied Amount</th>
                    <th>Status</th>
                    <th>Date Created</th>
                    <th className="actions-col">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {applications.map((app) => (
                    <tr key={app.applicationId}>
                      <td className="brn-cell">{app.applicationNumber}</td>
                      <td className="name-cell">{app.borrowerName}</td>
                      <td>{app.productName}</td>
                      <td className="amt-cell">₹{app.appliedAmount?.toLocaleString()}</td>
                      <td>
                        <span className={`status-badge status-${app.status?.toLowerCase()}`}>
                          {app.status}
                        </span>
                      </td>
                      <td>{new Date(app.createdAt).toLocaleDateString()}</td>
                      <td className="actions-cell">
                        <button 
                          className="icon-btn" 
                          title="View Details"
                          onClick={() => navigate(`/loan-applications/${app.applicationId}`)}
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
                Showing {applications.length > 0 ? page * 10 + 1 : 0} to {Math.min((page + 1) * 10, totalElements)} of {totalElements} entries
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

export default LoanApplicationList;
