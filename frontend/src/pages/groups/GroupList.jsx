import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { MdSearch, MdAdd, MdVisibility, MdChevronLeft, MdChevronRight, MdGroups, MdHolidayVillage } from 'react-icons/md';
import { getGroups } from '../../api/groupApi';
import { getAllVos, createVo } from '../../api/voApi';
import { useAuth } from '../../hooks/useAuth';
import './Groups.css';

const GroupList = () => {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('JLG');
  const [vos, setVos] = useState([]);
  
  // Pagination
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const pageSize = 10;
  
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const canCreate = ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role);

  const fetchGroups = async () => {
    try {
      setLoading(true);
      if (activeTab === 'JLG') {
        const data = await getGroups(currentPage, pageSize);
        setGroups(data.content || []);
        setTotalPages(data.totalPages || 0);
        setTotalElements(data.totalElements || 0);
      } else {
        const data = await getAllVos();
        setVos(data || []);
      }
      setError('');
    } catch (err) {
      console.error('Error fetching data:', err);
      setError('Failed to load data. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchGroups();
  }, [currentPage, activeTab]);

  const getStatusClass = (status) => {
    if (!status) return 'status-inactive';
    if (status === 'GRADUATED') return 'status-graduated';
    if (status === 'PENDING') return 'status-inactive';
    return 'status-active';
  };

  const getStatusText = (group) => {
    if (group.graduationStatus === 'GRADUATED') return 'Graduated';
    if (group.isActive) return 'Active';
    return 'Inactive';
  };

  return (
    <div className="group-container">
      <div className="page-header">
        <div className="header-titles">
          <h1>Groups & Village Organisations</h1>
          <p>Manage borrower groups and higher-level aggregations</p>
        </div>
        {canCreate && activeTab === 'JLG' && (
          <button className="btn-primary" onClick={() => navigate('/groups/new')}>
            <MdAdd size={20} />
            <span>Create New Group</span>
          </button>
        )}
        {canCreate && activeTab === 'VO' && (
          <button className="btn-primary" onClick={() => {
            const voName = prompt("Enter Village Organisation Name:");
            if (voName) {
              createVo({ voName, branchId: user?.branchId })
                .then(() => fetchGroups())
                .catch(e => alert("Failed to create VO"));
            }
          }}>
            <MdAdd size={20} />
            <span>Create New VO</span>
          </button>
        )}
      </div>

      <div className="list-controls" style={{ display: 'flex', gap: '1rem', marginBottom: '1rem', borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
        <button 
          onClick={() => setActiveTab('JLG')}
          style={{ padding: '0.5rem 1rem', background: activeTab === 'JLG' ? '#eff6ff' : 'transparent', color: activeTab === 'JLG' ? '#2563eb' : '#64748b', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
        >
          Joint Liability Groups
        </button>
        <button 
          onClick={() => setActiveTab('VO')}
          style={{ padding: '0.5rem 1rem', background: activeTab === 'VO' ? '#eff6ff' : 'transparent', color: activeTab === 'VO' ? '#2563eb' : '#64748b', border: 'none', borderRadius: '4px', cursor: 'pointer', fontWeight: 'bold' }}
        >
          Village Organisations
        </button>
      </div>

      <div className="list-controls">
        <div className="search-bar">
          <MdSearch size={20} className="search-icon" />
          <input 
            type="text" 
            placeholder="Search by group name or leader..."
            disabled // Not implemented on backend yet
          />
        </div>
      </div>

      {error && <div className="error-message">{error}</div>}

      {activeTab === 'JLG' && (
        <div className="table-card">
          <div className="table-responsive">
          <table className="data-table">
            <thead>
              <tr>
                <th>Group Name</th>
                <th>Leader</th>
                <th>Loan Officer</th>
                <th>Formation Date</th>
                <th>Meetings</th>
                <th>Status</th>
                <th className="actions-col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="7">
                    <div className="table-loading">Loading groups...</div>
                  </td>
                </tr>
              ) : groups.length === 0 ? (
                <tr>
                  <td colSpan="7">
                    <div className="table-empty">
                      <MdGroups size={48} className="empty-icon" />
                      <h3>No groups found</h3>
                      <p>Get started by creating a new Joint Liability Group.</p>
                    </div>
                  </td>
                </tr>
              ) : (
                groups.map((group) => (
                  <tr key={group.groupId}>
                    <td>
                      <div className="name-cell">{group.groupName}</div>
                      <div style={{fontSize: '0.75rem', color: '#64748b'}}>ID: {group.groupId.substring(0, 8)}...</div>
                    </td>
                    <td>{group.groupLeaderName || 'Not Assigned'}</td>
                    <td>{group.loanOfficerName || 'N/A'}</td>
                    <td>{group.formationDate ? new Date(group.formationDate).toLocaleDateString() : 'N/A'}</td>
                    <td>{group.meetingDay} ({group.meetingFrequency})</td>
                    <td>
                      <span className={`status-badge ${getStatusClass(group.graduationStatus || (group.isActive ? 'ACTIVE' : ''))}`}>
                        {getStatusText(group)}
                      </span>
                    </td>
                    <td className="actions-cell">
                      <button 
                        className="icon-btn" 
                        title="View Details"
                        onClick={() => navigate(`/groups/${group.groupId}`)}
                      >
                        <MdVisibility size={18} />
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {!loading && groups.length > 0 && (
          <div className="pagination">
            <div className="page-info">
              Showing {currentPage * pageSize + 1} to {Math.min((currentPage + 1) * pageSize, totalElements)} of {totalElements} entries
            </div>
            <div className="page-controls">
              <button 
                className="page-btn" 
                disabled={currentPage === 0}
                onClick={() => setCurrentPage(prev => prev - 1)}
              >
                <MdChevronLeft size={20} />
              </button>
              <span className="current-page">Page {currentPage + 1} of {totalPages}</span>
              <button 
                className="page-btn" 
                disabled={currentPage >= totalPages - 1}
                onClick={() => setCurrentPage(prev => prev + 1)}
              >
                <MdChevronRight size={20} />
              </button>
            </div>
          </div>
        )}
      </div>
      )}

      {activeTab === 'VO' && (
        <div className="table-card">
          <div className="table-responsive">
            <table className="data-table">
              <thead>
                <tr>
                  <th>VO Name</th>
                  <th>Branch</th>
                  <th>Total SHGs</th>
                  <th>Created At</th>
                  <th className="actions-col">Actions</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr><td colSpan="5"><div className="table-loading">Loading VOs...</div></td></tr>
                ) : vos.length === 0 ? (
                  <tr>
                    <td colSpan="5">
                      <div className="table-empty">
                        <MdHolidayVillage size={48} className="empty-icon" />
                        <h3>No Village Organisations found</h3>
                      </div>
                    </td>
                  </tr>
                ) : (
                  vos.map(vo => (
                    <tr key={vo.voId}>
                      <td style={{ fontWeight: 'bold', color: '#0f172a' }}>{vo.voName}</td>
                      <td>{vo.branchName}</td>
                      <td><span className="status-badge status-active">{vo.shgCount} / 20</span></td>
                      <td>{new Date(vo.createdAt).toLocaleDateString()}</td>
                      <td className="actions-cell">
                        <button className="icon-btn" title="Coming Soon"><MdVisibility size={18} /></button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};

export default GroupList;
