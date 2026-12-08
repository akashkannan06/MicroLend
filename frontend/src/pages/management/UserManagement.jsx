import React, { useState, useEffect } from 'react';
import { getAllUsers, registerUser, updateUser, getAllBranches } from '../../api/staffApi';
import { MdAdd, MdEdit, MdWarning, MdCheckCircle, MdClose, MdSchool } from 'react-icons/md';
import { getAllPrograms, createProgram } from '../../api/trainingApi';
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

const UserManagement = () => {
  const [users, setUsers] = useState([]);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);
  
  const [activeTab, setActiveTab] = useState('USERS');
  const [programs, setPrograms] = useState([]);
  
  const [filterRole, setFilterRole] = useState('');
  const [filterBranch, setFilterBranch] = useState('');

  const [isModalOpen, setModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  
  const initialFormState = { id: null, name: '', username: '', password: '', role: 'LOAN_OFFICER', branchId: '', mobile: '', email: '', active: true };
  const [formData, setFormData] = useState(initialFormState);
  const [actionLoading, setActionLoading] = useState(false);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [usersData, branchesData, programsData] = await Promise.all([
        getAllUsers(filterRole, filterBranch),
        getAllBranches(),
        getAllPrograms()
      ]);
      setUsers(usersData);
      setBranches(branchesData);
      setPrograms(programsData);
    } catch (err) {
      setError('Failed to fetch data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
    // eslint-disable-next-line
  }, [filterRole, filterBranch]);

  const handleOpenModal = (user = null) => {
    if (user) {
      setIsEditing(true);
      setFormData({ 
        id: user.id, 
        name: user.name, 
        username: user.username,
        password: '', // do not populate password on edit
        role: user.role, 
        branchId: user.branchId || '',
        mobile: user.mobile || '',
        email: user.email || '',
        active: user.active
      });
    } else {
      setIsEditing(false);
      setFormData(initialFormState);
    }
    setModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setActionLoading(true);
    setError(null);
    setSuccess(null);

    try {
      if (isEditing) {
        const payload = {
          name: formData.name,
          mobile: formData.mobile,
          email: formData.email,
          role: formData.role,
          active: formData.active,
          branchId: formData.branchId || null
        };
        await updateUser(formData.id, payload);
        setSuccess('User updated successfully');
      } else {
        // Register newly created user
        const regPayload = {
          username: formData.username,
          password: formData.password,
          name: formData.name,
          mobile: formData.mobile,
          email: formData.email,
          role: formData.role
        };
        // Wait, auth register doesn't return user ID explicitly if it just returns JWT, but it returns username. 
        // We will fetch users to get ID and then update branch.
        await registerUser(regPayload);
        
        // If branchId is provided, we need to assign it.
        // We'll refetch users, find this user, and then update them.
        if (formData.branchId) {
          const freshUsers = await getAllUsers('', '');
          const newUser = freshUsers.find(u => u.username === formData.username);
          if (newUser) {
            await updateUser(newUser.id, {
              name: newUser.name,
              mobile: newUser.mobile,
              email: newUser.email,
              role: newUser.role,
              active: newUser.active,
              branchId: formData.branchId
            });
          }
        }
        setSuccess('User created successfully');
      }
      setModalOpen(false);
      fetchData();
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
        <h1>Staff & Training Management</h1>
        {activeTab === 'USERS' && (
          <button className="btn-primary" onClick={() => handleOpenModal()}>
            <MdAdd size={20} />
            <span>Add User</span>
          </button>
        )}
        {activeTab === 'TRAINING' && (
          <button className="btn-primary" onClick={() => {
            const title = prompt("Enter Training Program Title:");
            if (title) {
              const role = prompt("Required Role (e.g., LOAN_OFFICER):");
              createProgram({
                title,
                description: 'Capacity building program',
                startDate: new Date().toISOString().split('T')[0],
                endDate: new Date(new Date().setDate(new Date().getDate() + 5)).toISOString().split('T')[0],
                requiredRole: role
              }).then(() => fetchData()).catch(e => alert("Failed to create program"));
            }
          }}>
            <MdAdd size={20} />
            <span>Create Program</span>
          </button>
        )}
      </div>

      <div className="list-controls" style={{ display: 'flex', gap: '1rem', marginBottom: '1rem', borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
        <button 
          onClick={() => setActiveTab('USERS')}
          style={{ padding: '0.5rem 1rem', background: activeTab === 'USERS' ? '#eff6ff' : 'transparent', color: activeTab === 'USERS' ? '#2563eb' : '#64748b', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
        >
          Staff Directory
        </button>
        <button 
          onClick={() => setActiveTab('TRAINING')}
          style={{ padding: '0.5rem 1rem', background: activeTab === 'TRAINING' ? '#eff6ff' : 'transparent', color: activeTab === 'TRAINING' ? '#2563eb' : '#64748b', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
        >
          Training Programs
        </button>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="filter-bar" style={{ display: 'flex', gap: '1rem', background: '#f8fafc', padding: '1rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginBottom: '1rem' }}>
        <select value={filterRole} onChange={(e) => setFilterRole(e.target.value)} style={{ padding: '0.5rem', borderRadius: '4px', border: '1px solid #cbd5e1' }}>
          <option value="">All Roles</option>
          <option value="ADMIN">ADMIN</option>
          <option value="COMPLIANCE">COMPLIANCE</option>
          <option value="CREDIT_COMMITTEE">CREDIT COMMITTEE</option>
          <option value="BRANCH_MANAGER">BRANCH MANAGER</option>
          <option value="LOAN_OFFICER">LOAN OFFICER</option>
          <option value="BORROWER">BORROWER</option>
        </select>

        <select value={filterBranch} onChange={(e) => setFilterBranch(e.target.value)} style={{ padding: '0.5rem', borderRadius: '4px', border: '1px solid #cbd5e1' }}>
          <option value="">All Branches</option>
          {branches.map(b => (
            <option key={b.id} value={b.id}>{b.name} ({b.code})</option>
          ))}
        </select>
      </div>

      {activeTab === 'USERS' && (
      <div className="table-responsive">
        <table className="data-table">
          <thead>
            <tr>
              <th>Name</th>
              <th>Username</th>
              <th>Role</th>
              <th>Branch</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map(user => (
              <tr key={user.id}>
                <td>{user.name}</td>
                <td>{user.username}</td>
                <td>{user.role}</td>
                <td>{user.branchName || 'None'}</td>
                <td>
                  <span className={`status-badge ${user.active ? 'status-active' : 'status-disabled'}`}>
                    {user.active ? 'ACTIVE' : 'DISABLED'}
                  </span>
                </td>
                <td>
                  <button className="icon-btn" onClick={() => handleOpenModal(user)} title="Edit User">
                    <MdEdit size={18} />
                  </button>
                </td>
              </tr>
            ))}
            {users.length === 0 && (
              <tr><td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>No users found</td></tr>
            )}
          </tbody>
        </table>
      </div>
      )}

      {activeTab === 'TRAINING' && (
        <div className="table-card">
          <div className="table-responsive">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Title</th>
                  <th>Required Role</th>
                  <th>Start Date</th>
                  <th>End Date</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="4"><div className="table-loading">Loading programs...</div></td></tr>
                ) : programs.length === 0 ? (
                  <tr>
                    <td colSpan="4">
                      <div className="table-empty">
                        <MdSchool size={48} className="empty-icon" />
                        <h3>No Training Programs found</h3>
                      </div>
                    </td>
                  </tr>
                ) : (
                  programs.map(prog => (
                    <tr key={prog.programId}>
                      <td style={{ fontWeight: 'bold' }}>{prog.title}</td>
                      <td>{prog.requiredRole || 'ANY'}</td>
                      <td>{prog.startDate}</td>
                      <td>{prog.endDate}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal isOpen={isModalOpen} onClose={() => setModalOpen(false)} title={isEditing ? 'Edit User' : 'Add User'}>
        <form onSubmit={handleSubmit}>
          <div className="modal-body action-form">
            <div className="form-group">
              <label>Name</label>
              <input type="text" required value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} />
            </div>
            {!isEditing && (
              <>
                <div className="form-group">
                  <label>Username</label>
                  <input type="text" required minLength="4" value={formData.username} onChange={e => setFormData({...formData, username: e.target.value})} />
                </div>
                <div className="form-group">
                  <label>Password</label>
                  <input type="password" required minLength="6" value={formData.password} onChange={e => setFormData({...formData, password: e.target.value})} />
                </div>
              </>
            )}
            <div className="form-group">
              <label>Role</label>
              <select required value={formData.role} onChange={e => setFormData({...formData, role: e.target.value})}>
                <option value="ADMIN">ADMIN</option>
                <option value="COMPLIANCE">COMPLIANCE</option>
                <option value="CREDIT_COMMITTEE">CREDIT COMMITTEE</option>
                <option value="BRANCH_MANAGER">BRANCH MANAGER</option>
                <option value="LOAN_OFFICER">LOAN OFFICER</option>
                <option value="BORROWER">BORROWER</option>
              </select>
            </div>
            <div className="form-group">
              <label>Branch Assignment</label>
              <select value={formData.branchId} onChange={e => setFormData({...formData, branchId: e.target.value})}>
                <option value="">None</option>
                {branches.map(b => (
                  <option key={b.id} value={b.id}>{b.name} ({b.code})</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Mobile</label>
              <input type="text" value={formData.mobile} onChange={e => setFormData({...formData, mobile: e.target.value})} />
            </div>
            <div className="form-group">
              <label>Email</label>
              <input type="email" value={formData.email} onChange={e => setFormData({...formData, email: e.target.value})} />
            </div>
            {isEditing && (
              <div className="form-group" style={{ flexDirection: 'row', alignItems: 'center' }}>
                <input type="checkbox" id="activeStatus" checked={formData.active} onChange={e => setFormData({...formData, active: e.target.checked})} style={{ width: 'auto' }} />
                <label htmlFor="activeStatus" style={{ margin: 0 }}>Account Active</label>
              </div>
            )}
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Saving...' : 'Save User'}</button>
          </div>
        </form>
      </Modal>

    </div>
  );
};

export default UserManagement;
