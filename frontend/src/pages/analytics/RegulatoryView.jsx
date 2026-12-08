import React, { useState, useEffect } from 'react';
import { exportMfinData, exportBureauData, getRbiPrioritySector, getStateRegulatory, getSubsidyTracking, getShareholderReport } from '../../api/reportingApi';
import { MdDownload, MdDescription, MdOutlineSecurity, MdOutlineAccountBalance, MdOutlineBusiness, MdOutlinePublic, MdRefresh } from 'react-icons/md';

const RegulatoryView = () => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Regulatory Data States
  const [rbiData, setRbiData] = useState([]);
  const [stateData, setStateData] = useState(null);
  const [subsidyData, setSubsidyData] = useState([]);
  const [shareholderData, setShareholderData] = useState(null);
  const [dataLoading, setDataLoading] = useState(false);

  const fetchRegulatoryData = async () => {
    setDataLoading(true);
    try {
      const [rbi, stateReg, subsidy, shareholder] = await Promise.all([
        getRbiPrioritySector(),
        getStateRegulatory(),
        getSubsidyTracking(),
        getShareholderReport().catch(() => null) // Ignore if not admin
      ]);
      setRbiData(rbi || []);
      setStateData(stateReg);
      setSubsidyData(subsidy || []);
      setShareholderData(shareholder);
    } catch (err) {
      console.error("Error fetching regulatory data", err);
    } finally {
      setDataLoading(false);
    }
  };

  useEffect(() => {
    fetchRegulatoryData();
  }, []);

  // Form states for MFIN
  const [mfinYear, setMfinYear] = useState(new Date().getFullYear());
  const [mfinQuarter, setMfinQuarter] = useState(Math.floor((new Date().getMonth() + 3) / 3));

  // Form states for Bureau
  const [bureauYear, setBureauYear] = useState(new Date().getFullYear());
  const [bureauMonth, setBureauMonth] = useState(new Date().getMonth() + 1);

  const downloadBlob = (blob, filename) => {
    const url = window.URL.createObjectURL(new Blob([blob]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
  };

  const handleExportMfin = async () => {
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      const blob = await exportMfinData(mfinYear, mfinQuarter);
      downloadBlob(blob, `mfin_report_Q${mfinQuarter}_${mfinYear}.csv`);
      setSuccess('MFIN Report downloaded successfully.');
    } catch (err) {
      setError('Failed to export MFIN data. Ensure the quarter data exists.');
    } finally {
      setLoading(false);
    }
  };

  const handleExportBureau = async () => {
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      const blob = await exportBureauData(bureauYear, bureauMonth);
      downloadBlob(blob, `bureau_data_${bureauYear}_${bureauMonth}.csv`);
      setSuccess('Bureau Data exported successfully.');
    } catch (err) {
      setError('Failed to export Bureau data.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h3 style={{ marginTop: 0, marginBottom: '24px', color: 'var(--text-primary)' }}>Regulatory Exports</h3>
      
      {error && <div className="error-message" style={{ marginBottom: '24px' }}>{error}</div>}
      {success && <div className="success-message" style={{ marginBottom: '24px' }}>{success}</div>}

      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '16px' }}>
        <button className="secondary-btn" onClick={fetchRegulatoryData} disabled={dataLoading} style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <MdRefresh /> Refresh Regulatory Data
        </button>
      </div>

      <div style={{ display: 'grid', gap: '24px', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))' }}>
        
        {/* MFIN Export */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(59, 130, 246, 0.1)', color: '#3b82f6', marginBottom: 0 }}>
              <MdDescription size={24} />
            </div>
            <h3 style={{ margin: 0 }}>MFIN Reporting</h3>
          </div>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '24px' }}>
            Generate the quarterly MFIN report containing portfolio quality, active clients, and gross loan portfolio aggregations.
          </p>
          
          <div className="filters-bar">
            <div className="filter-group">
              <label>Year</label>
              <input 
                type="number" 
                className="filter-control" 
                value={mfinYear} 
                onChange={(e) => setMfinYear(e.target.value)} 
              />
            </div>
            <div className="filter-group">
              <label>Quarter</label>
              <select 
                className="filter-control" 
                value={mfinQuarter} 
                onChange={(e) => setMfinQuarter(e.target.value)}
              >
                <option value="1">Q1</option>
                <option value="2">Q2</option>
                <option value="3">Q3</option>
                <option value="4">Q4</option>
              </select>
            </div>
          </div>

          <button 
            className="btn-primary" 
            onClick={handleExportMfin} 
            disabled={loading}
            style={{ display: 'flex', alignItems: 'center', gap: '8px' }}
          >
            <MdDownload /> Download MFIN CSV
          </button>
        </div>

        {/* Bureau Export */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(139, 92, 246, 0.1)', color: '#8b5cf6', marginBottom: 0 }}>
              <MdOutlineSecurity size={24} />
            </div>
            <h3 style={{ margin: 0 }}>Credit Bureau Data</h3>
          </div>
          <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', marginBottom: '24px' }}>
            Export detailed loan-level data for monthly credit bureau (Equifax, Highmark, Experian, CIBIL) submission.
          </p>
          
          <div className="filters-bar">
            <div className="filter-group">
              <label>Year</label>
              <input 
                type="number" 
                className="filter-control" 
                value={bureauYear} 
                onChange={(e) => setBureauYear(e.target.value)} 
              />
            </div>
            <div className="filter-group">
              <label>Month</label>
              <select 
                className="filter-control" 
                value={bureauMonth} 
                onChange={(e) => setBureauMonth(e.target.value)}
              >
                {Array.from({ length: 12 }, (_, i) => (
                  <option key={i + 1} value={i + 1}>{new Date(0, i).toLocaleString('default', { month: 'long' })}</option>
                ))}
              </select>
            </div>
          </div>

          <button 
            className="btn-primary" 
            onClick={handleExportBureau} 
            disabled={loading}
            style={{ display: 'flex', alignItems: 'center', gap: '8px', background: '#8b5cf6' }}
          >
            <MdDownload /> Export Bureau CSV
          </button>
        </div>

      </div>

      <hr style={{ margin: '32px 0', borderColor: 'var(--border-color)' }} />

      <h3 style={{ marginTop: 0, marginBottom: '24px', color: 'var(--text-primary)' }}>Regulatory Compliance Dashboards</h3>

      <div style={{ display: 'grid', gap: '24px', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))' }}>
        
        {/* RBI Priority Sector */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(16, 185, 129, 0.1)', color: '#10b981', marginBottom: 0 }}>
              <MdOutlineAccountBalance size={24} />
            </div>
            <h3 style={{ margin: 0 }}>RBI Priority Sector</h3>
          </div>
          {rbiData.length === 0 ? (
            <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>No priority sector data available. Click Refresh.</div>
          ) : (
            <table className="data-table" style={{ width: '100%' }}>
              <thead>
                <tr>
                  <th>Sector</th>
                  <th>Loans</th>
                  <th>Amount (₹)</th>
                </tr>
              </thead>
              <tbody>
                {rbiData.map((row, i) => (
                  <tr key={i}>
                    <td>{row.sector}</td>
                    <td>{row.loanCount}</td>
                    <td>{row.totalAmount?.toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* State Regulatory */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(245, 158, 11, 0.1)', color: '#f59e0b', marginBottom: 0 }}>
              <MdOutlinePublic size={24} />
            </div>
            <h3 style={{ margin: 0 }}>State Regulatory</h3>
          </div>
          {!stateData ? (
            <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>No state data available.</div>
          ) : (
            <div style={{ display: 'grid', gap: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>State Name:</span>
                <strong>{stateData.stateName}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Active Borrowers:</span>
                <strong>{stateData.activeBorrowers}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Total Portfolio:</span>
                <strong>₹{stateData.totalPortfolio?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Overdue Portfolio:</span>
                <strong style={{ color: 'var(--error-color)' }}>₹{stateData.overduePortfolio?.toLocaleString()}</strong>
              </div>
            </div>
          )}
        </div>

        {/* Subsidy Tracking */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(59, 130, 246, 0.1)', color: '#3b82f6', marginBottom: 0 }}>
              <MdDescription size={24} />
            </div>
            <h3 style={{ margin: 0 }}>Subsidy Tracking</h3>
          </div>
          {subsidyData.length === 0 ? (
            <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>No subsidy data available.</div>
          ) : (
            <table className="data-table" style={{ width: '100%' }}>
              <thead>
                <tr>
                  <th>Scheme Name</th>
                  <th>Loans</th>
                  <th>Total Amount (₹)</th>
                </tr>
              </thead>
              <tbody>
                {subsidyData.map((row, i) => (
                  <tr key={i}>
                    <td>{row.schemeName}</td>
                    <td>{row.loanCount}</td>
                    <td>{row.totalAmount?.toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* Shareholder Report */}
        <div className="chart-card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '16px' }}>
            <div className="metric-icon" style={{ background: 'rgba(139, 92, 246, 0.1)', color: '#8b5cf6', marginBottom: 0 }}>
              <MdOutlineBusiness size={24} />
            </div>
            <h3 style={{ margin: 0 }}>Shareholder Report</h3>
          </div>
          {!shareholderData ? (
            <div style={{ padding: '24px', textAlign: 'center', color: 'var(--text-secondary)' }}>No shareholder data available.</div>
          ) : (
            <div style={{ display: 'grid', gap: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Total AUM:</span>
                <strong>₹{shareholderData.totalAum?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Net Income:</span>
                <strong style={{ color: 'var(--success-color)' }}>₹{shareholderData.netIncome?.toLocaleString()}</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>Return on Assets (ROA):</span>
                <strong>{shareholderData.returnOnAssets}%</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>PAR 30:</span>
                <strong style={{ color: 'var(--warning-color)' }}>{shareholderData.par30}%</strong>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ color: 'var(--text-secondary)' }}>PAR 90:</span>
                <strong style={{ color: 'var(--error-color)' }}>{shareholderData.par90}%</strong>
              </div>
            </div>
          )}
        </div>

      </div>
    </div>
  );
};

export default RegulatoryView;
