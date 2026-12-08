import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { getParMetrics, getDelinquencyTrends, getDailyPortfolio, getBranchPnl, getDailyReconciliation } from '../../api/reportingApi';
import { 
  PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer
} from 'recharts';
import { MdTrendingUp, MdTrendingDown, MdAccountBalanceWallet, MdWarning, MdCalculate, MdAccountBalance } from 'react-icons/md';

const COLORS = ['#10b981', '#f59e0b', '#f97316', '#ef4444'];

const PortfolioView = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [portfolioData, setPortfolioData] = useState(null);
  const [parMetrics, setParMetrics] = useState(null);
  const [trends, setTrends] = useState(null);
  const [pnlData, setPnlData] = useState(null);
  const [reconData, setReconData] = useState(null);
  const [error, setError] = useState('');

  // Default to user's branch if they have one, else null for organization-wide
  const branchId = user?.branchId || null;

  useEffect(() => {
    fetchData();
  }, [branchId]);

  const fetchData = async () => {
    setLoading(true);
    setError('');
    try {
      // In a real app we might fetch these in parallel
      const portfolio = await getDailyPortfolio(null, null, branchId);
      const metrics = await getParMetrics(branchId);
      
      // For trends, let's just fetch the last 30 days
      const endDate = new Date().toISOString().split('T')[0];
      const startDateObj = new Date();
      startDateObj.setDate(startDateObj.getDate() - 30);
      const startDate = startDateObj.toISOString().split('T')[0];
      
      const trendsData = await getDelinquencyTrends({ branchId, startDate, endDate });

      const currentYear = new Date().getFullYear();
      const currentMonth = new Date().getMonth() + 1; // 1-12
      
      let pnl = null;
      let recon = null;

      try {
        if (branchId) {
          pnl = await getBranchPnl(branchId, currentYear, currentMonth);
        }
        recon = await getDailyReconciliation({ branchId, startDate: endDate, endDate: endDate });
      } catch (e) {
        console.warn("Could not fetch PnL or Recon data", e);
      }

      setPortfolioData(portfolio);
      setParMetrics(metrics);
      setTrends(trendsData);
      setPnlData(pnl);
      setReconData(recon);
    } catch (err) {
      console.error(err);
      setError('Failed to load portfolio metrics.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-overlay">
        <div className="spinner"></div>
        <p>Loading portfolio data...</p>
      </div>
    );
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  // Formatting for Donut Chart
  const pieData = parMetrics ? [
    { name: 'Standard (On Time)', value: parseFloat(parMetrics.totalOutstandingPortfolio) - parseFloat(parMetrics.par30Amount || 0) },
    { name: 'PAR 30 (1-30 Days)', value: parseFloat(parMetrics.par30Amount || 0) - parseFloat(parMetrics.par60Amount || 0) },
    { name: 'PAR 60 (31-60 Days)', value: parseFloat(parMetrics.par60Amount || 0) - parseFloat(parMetrics.par90Amount || 0) },
    { name: 'PAR 90+ (61+ Days)', value: parseFloat(parMetrics.par90Amount || 0) }
  ] : [];



  return (
    <div>
      <div className="metrics-grid">
        <div className="metric-card">
          <div className="metric-icon">
            <MdAccountBalanceWallet size={24} />
          </div>
          <div className="metric-title">Total AUM</div>
          <div className="metric-value">₹{portfolioData?.totalAum?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-up">
            <MdTrendingUp /> +4.2% from last month
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-icon">
            <MdTrendingUp size={24} />
          </div>
          <div className="metric-title">Monthly Disbursements</div>
          <div className="metric-value">₹{portfolioData?.disbursements?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-up">
            <MdTrendingUp /> +1.8% from last month
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-icon" style={{ background: 'rgba(16, 185, 129, 0.1)', color: '#10b981' }}>
            <MdTrendingDown size={24} />
          </div>
          <div className="metric-title">Monthly Collections</div>
          <div className="metric-value">₹{portfolioData?.collections?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-neutral">
            <MdTrendingDown /> -0.5% from last month
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-icon" style={{ background: 'rgba(239, 68, 68, 0.1)', color: '#ef4444' }}>
            <MdWarning size={24} />
          </div>
          <div className="metric-title">PAR &gt; 30 Days</div>
          <div className="metric-value">₹{parMetrics?.par30Amount?.toLocaleString() || '0'}</div>
          <div className="metric-trend trend-down">
            <MdWarning /> {parMetrics?.par30Ratio || '0'}% of total portfolio
          </div>
        </div>
      </div>

      <div className="charts-grid">
        <div className="chart-card">
          <h3>Portfolio Quality Distribution</h3>
          <div className="chart-container">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={pieData}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={100}
                  fill="#8884d8"
                  paddingAngle={5}
                  dataKey="value"
                  stroke="none"
                >
                  {pieData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => `₹${value.toLocaleString()}`} />
                <Legend verticalAlign="bottom" height={36}/>
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="chart-card">
          <h3>Delinquency Overview</h3>
          <div className="metrics-grid" style={{ gridTemplateColumns: 'repeat(2, 1fr)', marginTop: '24px' }}>
            <div className="metric-card" style={{ padding: '16px' }}>
              <div className="metric-title">Delinquent Loans</div>
              <div className="metric-value" style={{ fontSize: '1.4rem' }}>{trends?.delinquentLoansCount || 0}</div>
            </div>
            <div className="metric-card" style={{ padding: '16px' }}>
              <div className="metric-title">Total Overdue Amount</div>
              <div className="metric-value" style={{ fontSize: '1.4rem', color: '#f59e0b' }}>₹{trends?.totalOverdueAmount?.toLocaleString() || '0'}</div>
            </div>
            <div className="metric-card" style={{ padding: '16px' }}>
              <div className="metric-title">Total NPAs</div>
              <div className="metric-value" style={{ fontSize: '1.4rem' }}>{trends?.npaCount || 0}</div>
            </div>
            <div className="metric-card" style={{ padding: '16px' }}>
              <div className="metric-title">NPA Outstanding Amount</div>
              <div className="metric-value" style={{ fontSize: '1.4rem', color: '#ef4444' }}>₹{trends?.npaOutstandingAmount?.toLocaleString() || '0'}</div>
            </div>
          </div>
        </div>
      </div>

      <div className="charts-grid" style={{ marginTop: '24px' }}>
        {/* Branch P&L */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(59, 130, 246, 0.1)', color: '#3b82f6', marginBottom: 0 }}>
              <MdCalculate size={24} />
            </div>
            <h3 style={{ margin: 0 }}>Branch P&L (Current Month)</h3>
          </div>
          {!pnlData ? (
             <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>
                {branchId ? 'No P&L data available for this branch this month.' : 'Select a branch to view P&L.'}
             </div>
          ) : (
            <div style={{ display: 'grid', gap: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Interest Income:</span>
                <strong style={{ color: 'var(--success-color)' }}>₹{pnlData.interestIncome?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Fees Income:</span>
                <strong style={{ color: 'var(--success-color)' }}>₹{pnlData.feesIncome?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Operating Expenses:</span>
                <strong style={{ color: 'var(--error-color)' }}>₹{pnlData.operatingExpenses?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Provisions:</span>
                <strong style={{ color: 'var(--warning-color)' }}>₹{pnlData.provisions?.toLocaleString()}</strong>
              </div>
              <hr style={{ border: 'none', borderTop: '1px solid var(--border-color)' }} />
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '1.2rem' }}>
                <strong>Net Income:</strong>
                <strong style={{ color: pnlData.netIncome >= 0 ? 'var(--success-color)' : 'var(--error-color)' }}>
                  ₹{pnlData.netIncome?.toLocaleString()}
                </strong>
              </div>
            </div>
          )}
        </div>

        {/* Daily Reconciliation */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(139, 92, 246, 0.1)', color: '#8b5cf6', marginBottom: 0 }}>
              <MdAccountBalance size={24} />
            </div>
            <h3 style={{ margin: 0 }}>Daily Reconciliation (Today)</h3>
          </div>
          {!reconData ? (
            <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>No reconciliation data available.</div>
          ) : (
            <div style={{ display: 'grid', gap: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Total Cash Collections:</span>
                <strong>₹{reconData.totalCashCollections?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Total Digital Collections:</span>
                <strong>₹{reconData.totalDigitalCollections?.toLocaleString()}</strong>
              </div>
              <hr style={{ border: 'none', borderTop: '1px solid var(--border-color)' }} />
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Expected Cash at Branch:</span>
                <strong>₹{reconData.expectedCashAtBranch?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Actual Cash at Branch:</span>
                <strong>₹{reconData.actualCashAtBranch?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Cash Variance:</span>
                <strong style={{ color: reconData.cashVariance === 0 ? 'var(--success-color)' : 'var(--error-color)' }}>
                  ₹{reconData.cashVariance?.toLocaleString()}
                </strong>
              </div>
              <hr style={{ border: 'none', borderTop: '1px solid var(--border-color)' }} />
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Successful Disbursements:</span>
                <strong>₹{reconData.totalDisbursementsSuccessful?.toLocaleString()}</strong>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default PortfolioView;
