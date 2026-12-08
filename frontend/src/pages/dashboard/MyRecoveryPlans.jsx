import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { getOfficerRecoveryPlans, updateRecoveryPlanStatus } from '../../api/npaApi';
import { MdWarning, MdCheckCircle, MdSearch } from 'react-icons/md';
import { Link } from 'react-router-dom';
import './MyRecoveryPlans.css';

const MyRecoveryPlans = () => {
  const { user } = useAuth();
  
  const [plans, setPlans] = useState([]);
  const [filteredPlans, setFilteredPlans] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const fetchPlans = async () => {
    try {
      setLoading(true);
      setError(null);
      // Assuming user.id is the UUID matching the assignedOfficerId
      const data = await getOfficerRecoveryPlans(user.id);
      setPlans(data);
      setFilteredPlans(data);
    } catch (err) {
      setError('Failed to fetch recovery plans.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (user?.id) {
      fetchPlans();
    }
  }, [user]);

  useEffect(() => {
    if (statusFilter === 'ALL') {
      setFilteredPlans(plans);
    } else {
      setFilteredPlans(plans.filter(p => p.status === statusFilter));
    }
  }, [statusFilter, plans]);

  const handleStatusChange = async (planId, newStatus) => {
    try {
      await updateRecoveryPlanStatus(planId, newStatus);
      setSuccess(`Plan status updated to ${newStatus}`);
      fetchPlans();
      setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Failed to update status.');
      setTimeout(() => setError(null), 3000);
    }
  };

  if (loading) return <div className="table-loading"><div className="spinner"></div></div>;

  return (
    <div className="recovery-plans-container">
      <div className="page-header">
        <h1>My Recovery Plans</h1>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="filter-bar">
        <MdSearch size={20} color="#64748b" />
        <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="ALL">All Statuses</option>
          <option value="PENDING">PENDING</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="COMPLETED">COMPLETED</option>
          <option value="FAILED">FAILED</option>
        </select>
      </div>

      <div className="table-responsive">
        <table className="data-table">
          <thead>
            <tr>
              <th>Loan Account</th>
              <th>Action Plan Date</th>
              <th>Strategy</th>
              <th>Follow-up Date</th>
              <th>Status</th>
              <th>Update Status</th>
            </tr>
          </thead>
          <tbody>
            {filteredPlans.map(plan => (
              <tr key={plan.planId}>
                <td>
                  <Link to={`/loans/${plan.loan?.loanId}`} className="text-link">
                    {plan.loan?.loanNumber || plan.loan?.loanId?.substring(0, 8)}
                  </Link>
                </td>
                <td>{plan.actionPlanDate}</td>
                <td>{plan.strategy}</td>
                <td>{plan.followUpDate}</td>
                <td>
                  <span className={`status-badge status-${plan.status?.toLowerCase()}`}>
                    {plan.status}
                  </span>
                </td>
                <td>
                  <select 
                    className="action-select"
                    value={plan.status}
                    onChange={(e) => handleStatusChange(plan.planId, e.target.value)}
                  >
                    <option value="PENDING">PENDING</option>
                    <option value="IN_PROGRESS">IN PROGRESS</option>
                    <option value="COMPLETED">COMPLETED</option>
                    <option value="FAILED">FAILED</option>
                  </select>
                </td>
              </tr>
            ))}
            {filteredPlans.length === 0 && (
              <tr>
                <td colSpan="6" style={{ textAlign: 'center', padding: '3rem', color: '#64748b' }}>
                  No recovery plans found matching the criteria.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default MyRecoveryPlans;
