import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  getGroupById, 
  addMemberToGroup, 
  removeMemberFromGroup, 
  assignGroupLeader, 
  recordGrt, 
  graduateGroup 
} from '../../api/groupApi';
import { useAuth } from '../../hooks/useAuth';
import { MdArrowBack, MdPersonAdd, MdCheckCircle, MdWarning, MdFlag, MdSchool, MdPersonRemove } from 'react-icons/md';
import './Groups.css';

const GroupDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [group, setGroup] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);

  // Forms states
  const [memberId, setMemberId] = useState('');
  const [grtStatus, setGrtStatus] = useState('APPROVED');

  const canManage = ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role);
  const canGraduate = ['BRANCH_MANAGER', 'ADMIN'].includes(user?.role);

  const fetchGroup = async () => {
    try {
      setLoading(true);
      const data = await getGroupById(id);
      setGroup(data);
      setError(null);
    } catch (err) {
      console.error(err);
      setError('Failed to load group details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchGroup();
  }, [id]);

  const handleAddMember = async (e) => {
    e.preventDefault();
    if (!memberId) return;
    try {
      await addMemberToGroup(id, { borrowerId: memberId });
      setSuccessMsg('Member added successfully.');
      setMemberId('');
      fetchGroup();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add member.');
    }
  };

  const handleRemoveMember = async (e) => {
    e.preventDefault();
    if (!memberId) return;
    try {
      await removeMemberFromGroup(id, memberId);
      setSuccessMsg('Member removed successfully.');
      setMemberId('');
      fetchGroup();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to remove member.');
    }
  };

  const handleAssignLeader = async (e) => {
    e.preventDefault();
    if (!memberId) return;
    try {
      await assignGroupLeader(id, { leaderBorrowerId: memberId });
      setSuccessMsg('Leader assigned successfully.');
      setMemberId('');
      fetchGroup();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to assign leader.');
    }
  };

  const handleRecordGrt = async () => {
    try {
      await recordGrt(id, { status: grtStatus });
      setSuccessMsg(`GRT recorded as ${grtStatus}.`);
      fetchGroup();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to record GRT.');
    }
  };

  const handleGraduate = async () => {
    if (!window.confirm('Are you sure you want to graduate this group?')) return;
    try {
      await graduateGroup(id);
      setSuccessMsg('Group graduated successfully.');
      fetchGroup();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to graduate group.');
    }
  };

  if (loading) {
    return <div className="group-container"><div className="table-loading">Loading group details...</div></div>;
  }

  if (!group) {
    return (
      <div className="group-container">
        <div className="error-banner"><MdWarning /> Group not found.</div>
        <button className="btn-secondary" onClick={() => navigate('/groups')}>Back to Groups</button>
      </div>
    );
  }

  return (
    <div className="group-container">
      <div className="page-header">
        <div className="header-titles">
          <button className="back-btn" onClick={() => navigate('/groups')} style={{background: 'none', border: 'none', color: 'var(--color-primary)', display: 'flex', alignItems: 'center', gap: '0.5rem', cursor: 'pointer', marginBottom: '1rem'}}>
            <MdArrowBack size={20} />
            <span>Back to List</span>
          </button>
          <h1>Group: {group.groupName}</h1>
          <p>Manage group details, members, and status.</p>
        </div>
        {canGraduate && group.graduationStatus !== 'GRADUATED' && (
          <button className="btn-primary" onClick={handleGraduate} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <MdSchool size={20} />
            <span>Graduate Group</span>
          </button>
        )}
      </div>

      {error && (
        <div className="error-banner" style={{ backgroundColor: '#fee2e2', color: '#991b1b', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
          <MdWarning size={20} />
          <span>{error}</span>
        </div>
      )}

      {successMsg && (
        <div className="success-banner" style={{ backgroundColor: '#dcfce7', color: '#166534', padding: '1rem', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem' }}>
          <MdCheckCircle size={20} />
          <span>{successMsg}</span>
        </div>
      )}

      <div className="details-grid">
        {/* Left Column */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          <div className="details-card">
            <div className="card-header">
              <h3>Group Information</h3>
              <span className={`status-badge ${group.isActive ? 'status-active' : 'status-inactive'}`}>
                {group.isActive ? 'Active' : 'Inactive'}
              </span>
            </div>
            <div className="info-list">
              <div className="info-item">
                <span className="info-label">Group ID</span>
                <span className="info-value" style={{fontFamily: 'monospace'}}>{group.groupId}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Type</span>
                <span className="info-value">{group.groupType}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Formation Date</span>
                <span className="info-value">{group.formationDate ? new Date(group.formationDate).toLocaleDateString() : 'N/A'}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Leader</span>
                <span className="info-value" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <MdCheckCircle color="var(--color-primary)" />
                  {group.groupLeaderName || 'Not Assigned'}
                </span>
              </div>
              <div className="info-item">
                <span className="info-label">Loan Officer</span>
                <span className="info-value">{group.loanOfficerName || 'N/A'}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Meeting Schedule</span>
                <span className="info-value">{group.meetingDay} ({group.meetingFrequency})</span>
              </div>
            </div>
          </div>

          <div className="details-card">
            <div className="card-header">
              <h3>Group Recognition Test (GRT)</h3>
            </div>
            <div className="grt-status-box" style={{ marginBottom: '1.5rem' }}>
              <h4>Current Status: {group.grtStatus || 'PENDING'}</h4>
              {group.grtDate && <p style={{ margin: 0, fontSize: '0.85rem', color: 'var(--color-text-light)' }}>Recorded on: {new Date(group.grtDate).toLocaleDateString()}</p>}
            </div>

            {canManage && group.grtStatus !== 'APPROVED' && (
              <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                <select 
                  value={grtStatus} 
                  onChange={(e) => setGrtStatus(e.target.value)}
                  style={{ padding: '0.5rem', borderRadius: 'var(--radius-md)', border: '1px solid #e2e8f0', flex: 1 }}
                >
                  <option value="APPROVED">Approve</option>
                  <option value="REJECTED">Reject</option>
                  <option value="PENDING">Pending</option>
                </select>
                <button className="btn-primary" onClick={handleRecordGrt} style={{ padding: '0.5rem 1rem' }}>
                  <MdFlag size={18} style={{ marginRight: '0.25rem' }}/> Record GRT
                </button>
              </div>
            )}
          </div>
        </div>

        {/* Right Column */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
          <div className="details-card">
            <div className="card-header">
              <h3>Manage Members</h3>
            </div>
            <p style={{ fontSize: '0.9rem', color: 'var(--color-text-light)', marginBottom: '1.5rem' }}>
              Enter a Borrower ID to add/remove members or assign a leader to this group.
            </p>
            
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              <input 
                type="text" 
                placeholder="Borrower ID (UUID)" 
                value={memberId}
                onChange={(e) => setMemberId(e.target.value)}
                style={{ padding: '0.75rem', border: '1px solid #e2e8f0', borderRadius: 'var(--radius-md)', width: '100%', fontFamily: 'monospace' }}
              />
              
              {canManage && (
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <button onClick={handleAddMember} disabled={!memberId} className="btn-primary" style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem', padding: '0.5rem' }}>
                    <MdPersonAdd size={18} /> Add Member
                  </button>
                  <button onClick={handleRemoveMember} disabled={!memberId} className="btn-secondary" style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem', padding: '0.5rem', backgroundColor: '#fee2e2', color: '#991b1b', border: 'none' }}>
                    <MdPersonRemove size={18} /> Remove
                  </button>
                  <button onClick={handleAssignLeader} disabled={!memberId} className="btn-secondary" style={{ flex: 1, display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.5rem', padding: '0.5rem' }}>
                    <MdCheckCircle size={18} /> Assign Leader
                  </button>
                </div>
              )}
            </div>

            <div style={{ marginTop: '2rem', padding: '1rem', backgroundColor: '#f8fafc', borderRadius: 'var(--radius-md)', border: '1px dashed #cbd5e1' }}>
              <p style={{ fontSize: '0.85rem', color: 'var(--color-text-light)', textAlign: 'center', margin: 0 }}>
                Note: Member list is managed from individual borrower profiles. Use the actions above to link a borrower to this group.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default GroupDetails;
