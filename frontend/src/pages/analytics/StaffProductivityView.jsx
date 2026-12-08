import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { getLoanOfficerProductivity, getStaffDashboard } from '../../api/reportingApi';
import { MdPerson, MdCheckCircle, MdTrendingUp, MdAccountBalanceWallet } from 'react-icons/md';

const StaffProductivityView = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [myDashboard, setMyDashboard] = useState(null);
  const [officerList, setOfficerList] = useState([]);
  const [error, setError] = useState('');

  const isAdminOrManager = ['ADMIN', 'BRANCH_MANAGER'].includes(user?.role);
  const branchId = user?.branchId || null;

  useEffect(() => {
    fetchData();
  }, [user]);

  const fetchData = async () => {
    setLoading(true);
    setError('');
    try {
      // Get personal dashboard
      if (user?.id) {
        const dashboard = await getStaffDashboard(user.id);
        setMyDashboard(dashboard);
      }

      // If manager/admin, get the list of all officers in branch
      if (isAdminOrManager) {
        const officers = await getLoanOfficerProductivity(branchId);
        setOfficerList(officers || []);
      }
    } catch (err) {
      console.error(err);
      setError('Failed to load staff productivity data.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-overlay">
        <div className="spinner"></div>
        <p>Loading productivity metrics...</p>
      </div>
    );
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  return (
    <div>
      <h3 style={{ marginTop: 0, marginBottom: '24px', color: 'var(--text-primary)' }}>My Performance (This Month)</h3>
      
      <div className="metrics-grid">
        <div className="metric-card">
          <div className="metric-icon" style={{ background: 'rgba(59, 130, 246, 0.1)', color: '#3b82f6' }}>
            <MdAccountBalanceWallet size={24} />
          </div>
          <div className="metric-title">Active Portfolio Managed</div>
          <div className="metric-value">₹{myDashboard?.activeAum?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-neutral">
            {myDashboard?.activeLoanCount || '0'} Active Loans
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-icon" style={{ background: 'rgba(16, 185, 129, 0.1)', color: '#10b981' }}>
            <MdCheckCircle size={24} />
          </div>
          <div className="metric-title">Collection Efficiency</div>
          <div className="metric-value">{myDashboard?.currentMonthCollectionEfficiency || '0'}%</div>
          <div className="metric-trend trend-up">
            Target: 95%
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-icon" style={{ background: 'rgba(139, 92, 246, 0.1)', color: '#8b5cf6' }}>
            <MdTrendingUp size={24} />
          </div>
          <div className="metric-title">Disbursed This Month</div>
          <div className="metric-value">₹{myDashboard?.currentMonthDisbursement?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-up">
            Target Achievement: {myDashboard?.targetAchievementPercentage || '0'}%
          </div>
        </div>
      </div>

      {isAdminOrManager && (
        <>
          <h3 style={{ marginTop: '32px', marginBottom: '24px', color: 'var(--text-primary)' }}>Branch Loan Officers</h3>
          
          <div className="data-table-container">
            {officerList.length > 0 ? (
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Officer Name</th>
                    <th>Applications Processed</th>
                    <th>Disbursed Amount (₹)</th>
                    <th>Collection Efficiency</th>
                  </tr>
                </thead>
                <tbody>
                  {officerList.map((officer) => (
                    <tr key={officer.officerId}>
                      <td style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                        <div style={{ width: '32px', height: '32px', borderRadius: '50%', background: 'var(--bg-hover)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-secondary)' }}>
                          <MdPerson />
                        </div>
                        <span style={{ fontWeight: 500 }}>{officer.officerName}</span>
                      </td>
                      <td>{officer.applicationsProcessed}</td>
                      <td>₹{officer.disbursedAmount?.toLocaleString()}</td>
                      <td>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                          <div style={{ flex: 1, height: '8px', background: 'var(--bg-hover)', borderRadius: '4px', overflow: 'hidden' }}>
                            <div style={{ 
                              height: '100%', 
                              background: officer.collectionEfficiency >= 95 ? '#10b981' : officer.collectionEfficiency >= 85 ? '#f59e0b' : '#ef4444',
                              width: `${Math.min(100, officer.collectionEfficiency || 0)}%` 
                            }}></div>
                          </div>
                          <span style={{ fontSize: '0.85rem', fontWeight: 600 }}>{officer.collectionEfficiency}%</span>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            ) : (
              <div style={{ padding: '48px', textAlign: 'center', color: 'var(--text-secondary)' }}>
                No officer productivity data found for this branch.
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
};

export default StaffProductivityView;
