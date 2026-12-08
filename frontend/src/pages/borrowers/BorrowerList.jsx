import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { getBorrowers, deleteBorrower } from '../../api/borrowerApi';
import { 
  MdSearch, 
  MdPersonAdd, 
  MdChevronLeft, 
  MdChevronRight, 
  MdVisibility,
  MdEdit,
  MdWarning,
  MdDelete
} from 'react-icons/md';
import './BorrowerList.css';

const BorrowerList = () => {
  const navigate = useNavigate();
  const [borrowers, setBorrowers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [borrowerToDelete, setBorrowerToDelete] = useState(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [successMsg, setSuccessMsg] = useState(null);

  const fetchBorrowers = async (search = '', pageNum = 0) => {
    try {
      setLoading(true);
      setError(null);
      const data = await getBorrowers(search, pageNum, 10);
      setBorrowers(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
      setPage(data.number);
    } catch (err) {
      setError('Failed to fetch borrowers. Please try again.');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBorrowers('', 0);
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchBorrowers(searchTerm, 0);
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      fetchBorrowers(searchTerm, newPage);
    }
  };

  const handleDeleteClick = (borrower) => {
    setBorrowerToDelete(borrower);
    setError(null);
    setSuccessMsg(null);
  };

  const confirmDelete = async () => {
    if (!borrowerToDelete) return;
    
    try {
      setIsDeleting(true);
      setError(null);
      setSuccessMsg(null);
      await deleteBorrower(borrowerToDelete.id);
      setSuccessMsg('Borrower deleted successfully.');
      setBorrowerToDelete(null);
      fetchBorrowers(searchTerm, page); // Refresh list
    } catch (err) {
      if (err.response) {
        if (err.response.status === 404) {
          setError('Borrower not found.');
        } else if (err.response.status === 403) {
          setError('You are not authorized to delete borrowers.');
        } else if (err.response.status === 409) {
          setError('Borrower cannot be deleted because financial or operational records are associated with this account.');
        } else if (err.response.data && err.response.data.message) {
          setError(err.response.data.message);
        } else {
          setError('Unable to complete the deletion. Please try again.');
        }
      } else {
        setError('Unable to complete the deletion. Please try again.');
      }
      setBorrowerToDelete(null);
    } finally {
      setIsDeleting(false);
    }
  };

  const cancelDelete = () => {
    setBorrowerToDelete(null);
  };

  return (
    <div className="borrower-list-container">
      <div className="page-header">
        <div className="header-titles">
          <h1>Borrowers</h1>
          <p>Manage and track all registered borrowers in the system.</p>
        </div>
        <button className="btn-primary" onClick={() => navigate('/borrowers/new')}>
          <MdPersonAdd size={20} />
          <span>Register Borrower</span>
        </button>
      </div>

      <div className="list-controls">
        <form className="search-bar" onSubmit={handleSearch}>
          <MdSearch size={20} className="search-icon" />
          <input 
            type="text" 
            placeholder="Search by name, BRN, or mobile..." 
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
          <button type="submit" className="btn-secondary">Search</button>
        </form>
      </div>

      {error && (
        <div className="error-banner">
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}
      
      {successMsg && (
        <div className="success-banner">
          <span>{successMsg}</span>
        </div>
      )}

      <div className="table-card">
        {loading ? (
          <div className="table-loading">
            <div className="spinner"></div>
            <p>Loading borrowers...</p>
          </div>
        ) : borrowers.length === 0 ? (
          <div className="table-empty">
            <MdPersonAdd size={48} className="empty-icon" />
            <h3>No Borrowers Found</h3>
            <p>No borrowers match your current search criteria.</p>
          </div>
        ) : (
          <>
            <div className="table-responsive">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>BRN</th>
                    <th>Full Name</th>
                    <th>Mobile</th>
                    <th>Location</th>
                    <th>KYC Status</th>
                    <th className="actions-col">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {borrowers.map((borrower) => (
                    <tr key={borrower.id}>
                      <td className="brn-cell">{borrower.brn}</td>
                      <td className="name-cell">{borrower.fullName}</td>
                      <td>{borrower.mobile}</td>
                      <td>{borrower.addressVillage}, {borrower.addressDistrict}</td>
                      <td>
                        <span className={`status-badge kyc-${borrower.kycStatus?.toLowerCase() || 'pending'}`}>
                          {borrower.kycStatus || 'PENDING'}
                        </span>
                      </td>
                      <td className="actions-cell">
                        <button 
                          className="icon-btn" 
                          title="View Details"
                          onClick={() => navigate(`/borrowers/${borrower.id}`)}
                        >
                          <MdVisibility size={18} />
                        </button>
                        <button 
                          className="icon-btn" 
                          title="Edit Borrower"
                          onClick={() => navigate(`/borrowers/${borrower.id}/edit`)}
                        >
                          <MdEdit size={18} />
                        </button>
                        <button 
                          className="icon-btn delete-btn" 
                          title="Delete Borrower"
                          onClick={() => handleDeleteClick(borrower)}
                        >
                          <MdDelete size={18} />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="pagination">
              <span className="page-info">
                Showing {borrowers.length > 0 ? page * 10 + 1 : 0} to {Math.min((page + 1) * 10, totalElements)} of {totalElements} entries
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

      {borrowerToDelete && (
        <div className="modal-overlay">
          <div className="delete-modal">
            <div className="modal-header">
              <h3>Delete Borrower?</h3>
            </div>
            <div className="modal-body">
              <p>Are you sure you want to delete <strong>"{borrowerToDelete.fullName}"</strong>?</p>
              <p className="danger-text">This action cannot be undone.</p>
            </div>
            <div className="modal-footer">
              <button 
                className="btn-secondary" 
                onClick={cancelDelete}
                disabled={isDeleting}
              >
                Cancel
              </button>
              <button 
                className="btn-danger" 
                onClick={confirmDelete}
                disabled={isDeleting}
              >
                {isDeleting ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default BorrowerList;
