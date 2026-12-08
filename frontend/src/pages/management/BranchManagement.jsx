import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { getAllBranches, createBranch, updateBranch } from '../../api/staffApi';
import { MdAdd, MdEdit, MdWarning, MdCheckCircle, MdClose, MdShield } from 'react-icons/md';
import './Management.css';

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

const BranchManagement = () => {
  const navigate = useNavigate();
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  const [isModalOpen, setModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [formData, setFormData] = useState({ id: null, name: '', code: '', branchType: 'REGIONAL', parentId: '' });
  const [actionLoading, setActionLoading] = useState(false);

  const fetchBranches = async () => {
    try {
      setLoading(true);
      const data = await getAllBranches();
      setBranches(data);
    } catch (err) {
      setError('Failed to fetch branches');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBranches();
  }, []);

  const handleOpenModal = (branch = null) => {
    if (branch) {
      setIsEditing(true);
      setFormData({ 
        id: branch.id, 
        name: branch.name, 
        code: branch.code, 
        branchType: branch.branchType, 
        parentId: branch.parentId || '' 
      });
    } else {
      setIsEditing(false);
      setFormData({ id: null, name: '', code: '', branchType: 'REGIONAL', parentId: '' });
    }
    setModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setActionLoading(true);
    setError(null);
    setSuccess(null);

    try {
      const payload = { ...formData, parentId: formData.parentId || null };
      if (isEditing) {
        await updateBranch(formData.id, payload);
        setSuccess('Branch updated successfully');
      } else {
        await createBranch(payload);
        setSuccess('Branch created successfully');
      }
      setModalOpen(false);
      fetchBranches();
      setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Operation failed');
      setModalOpen(false);
      setTimeout(() => setError(null), 5000);
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) return <div className="table-loading"><div className="spinner"></div></div>;

  return (
    <div className="management-container">
      <div className="page-header">
        <h1>Branch Management</h1>
        <button className="btn-primary" onClick={() => handleOpenModal()}>
          <MdAdd size={20} />
          <span>Add Branch</span>
        </button>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="table-responsive">
        <table className="data-table">
          <thead>
            <tr>
              <th>Branch Name</th>
              <th>Code</th>
              <th>Type</th>
              <th>Parent Branch</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {branches.map(branch => (
              <tr key={branch.id}>
                <td>{branch.name}</td>
                <td>{branch.code}</td>
                <td>{branch.branchType}</td>
                <td>{branch.parentId ? branches.find(b => b.id === branch.parentId)?.name : 'None'}</td>
                <td>
                  <div style={{ display: 'flex', gap: '8px' }}>
                    <button className="icon-btn" onClick={() => handleOpenModal(branch)} title="Edit Branch">
                      <MdEdit size={18} />
                    </button>
                    <button className="icon-btn" onClick={() => navigate(`/management/branches/${branch.id}/audits`)} title="View Audits" style={{ color: '#3b82f6' }}>
                      <MdShield size={18} />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {branches.length === 0 && (
              <tr><td colSpan="5" style={{ textAlign: 'center', padding: '2rem' }}>No branches found</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <Modal isOpen={isModalOpen} onClose={() => setModalOpen(false)} title={isEditing ? 'Edit Branch' : 'Add Branch'}>
        <form onSubmit={handleSubmit}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label>Branch Name</label>
              <input type="text" required value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} />
            </div>
            <div className="form-group">
              <label>Branch Code</label>
              <input type="text" required value={formData.code} onChange={e => setFormData({...formData, code: e.target.value})} />
            </div>
            <div className="form-group">
              <label>Branch Type</label>
              <select value={formData.branchType} onChange={e => setFormData({...formData, branchType: e.target.value})}>
                <option value="HEAD_OFFICE">HEAD OFFICE</option>
                <option value="REGIONAL">REGIONAL</option>
                <option value="ZONAL">ZONAL</option>
                <option value="LOCAL">LOCAL</option>
              </select>
            </div>
            <div className="form-group">
              <label>Parent Branch</label>
              <select value={formData.parentId} onChange={e => setFormData({...formData, parentId: e.target.value})}>
                <option value="">None (Top Level)</option>
                {branches.filter(b => b.id !== formData.id).map(b => (
                  <option key={b.id} value={b.id}>{b.name} ({b.code})</option>
                ))}
              </select>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Saving...' : 'Save Branch'}</button>
          </div>
        </form>
      </Modal>

    </div>
  );
};

export default BranchManagement;
