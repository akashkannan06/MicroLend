import React, { useState, useEffect } from 'react';
import { getAllUsers, getOfficerDashboard, getAttritionRisk, createOfficerTarget, transferPortfolio } from '../../api/staffApi';
import { calculateIncentives, getOfficerIncentives } from '../../api/incentiveApi';
import { getOfficerAttendance, getAllPrograms, recordAttendance } from '../../api/trainingApi';
import { MdTrendingUp, MdWarning, MdSwapHoriz, MdCheckCircle, MdClose, MdAssignment, MdAttachMoney, MdSchool } from 'react-icons/md';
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

const OfficerPerformance = () => {
  const [officers, setOfficers] = useState([]);
  const [selectedOfficerId, setSelectedOfficerId] = useState('');
  
  const [dashboard, setDashboard] = useState(null);
  const [attritionRisk, setAttritionRisk] = useState(null);
  const [incentives, setIncentives] = useState([]);
  const [trainings, setTrainings] = useState([]);
  
  const [loading, setLoading] = useState(true);
  const [dataLoading, setDataLoading] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  // Modals
  const [isTargetModalOpen, setTargetModalOpen] = useState(false);
  const [isTransferModalOpen, setTransferModalOpen] = useState(false);
  const [isCalcModalOpen, setCalcModalOpen] = useState(false);
  
  const [targetData, setTargetData] = useState({ targetMonth: new Date().getMonth() + 1, targetYear: new Date().getFullYear(), targetDisbursementAmount: '', targetLoanCount: '', targetCollectionEfficiency: 100 });
  const [transferData, setTransferData] = useState({ newOfficerId: '' });
  const [calcData, setCalcData] = useState({ month: new Date().getMonth() + 1, year: new Date().getFullYear() });
  const [actionLoading, setActionLoading] = useState(false);

  useEffect(() => {
    const fetchOfficers = async () => {
      try {
        const users = await getAllUsers('LOAN_OFFICER', '');
        setOfficers(users.filter(u => u.active));
      } catch (err) {
        setError('Failed to fetch officers');
      } finally {
        setLoading(false);
      }
    };
    fetchOfficers();
  }, []);

  useEffect(() => {
    if (!selectedOfficerId) {
      setDashboard(null);
      setAttritionRisk(null);
      setIncentives([]);
      setTrainings([]);
      return;
    }
    
    const fetchOfficerData = async () => {
      setDataLoading(true);
      setError(null);
      try {
        const [dashData, riskData, incData, trainData] = await Promise.all([
          getOfficerDashboard(selectedOfficerId),
          getAttritionRisk(selectedOfficerId),
          getOfficerIncentives(selectedOfficerId),
          getOfficerAttendance(selectedOfficerId)
        ]);
        setDashboard(dashData);
        setAttritionRisk(riskData);
        setIncentives(incData);
        setTrainings(trainData);
      } catch (err) {
        setError('Failed to fetch officer metrics.');
      } finally {
        setDataLoading(false);
      }
    };
    
    fetchOfficerData();
  }, [selectedOfficerId]);

  const handleCreateTarget = async (e) => {
    e.preventDefault();
    setActionLoading(true);
    setError(null);
    setSuccess(null);
    try {
      await createOfficerTarget({
        officerId: selectedOfficerId,
        targetMonth: targetData.targetMonth,
        targetYear: targetData.targetYear,
        targetDisbursementAmount: parseFloat(targetData.targetDisbursementAmount),
        targetLoanCount: parseInt(targetData.targetLoanCount),
        targetCollectionEfficiency: parseFloat(targetData.targetCollectionEfficiency)
      });
      setSuccess('Target created successfully');
      setTargetModalOpen(false);
      setTimeout(() => setSuccess(null), 3000);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Failed to create target');
      setTargetModalOpen(false);
      setTimeout(() => setError(null), 5000);
    } finally {
      setActionLoading(false);
    }
  };

  const handleTransferPortfolio = async (e) => {
    e.preventDefault();
    setActionLoading(true);
    setError(null);
    setSuccess(null);
    try {
      await transferPortfolio({
        oldOfficerId: selectedOfficerId,
        newOfficerId: transferData.newOfficerId
      });
      setSuccess('Portfolio transferred successfully');
      setTransferModalOpen(false);
      setTimeout(() => setSuccess(null), 3000);
      
      // Refresh current officer metrics
      const [dashData, riskData] = await Promise.all([
        getOfficerDashboard(selectedOfficerId),
        getAttritionRisk(selectedOfficerId)
      ]);
      setDashboard(dashData);
      setAttritionRisk(riskData);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Transfer failed');
      setTransferModalOpen(false);
      setTimeout(() => setError(null), 5000);
    } finally {
      setActionLoading(false);
    }
  };

  const handleCalculateIncentives = async (e) => {
    e.preventDefault();
    setActionLoading(true);
    setError(null);
    setSuccess(null);
    try {
      await calculateIncentives(calcData.month, calcData.year);
      setSuccess('Incentives calculated successfully for all targets in ' + calcData.month + '/' + calcData.year);
      setCalcModalOpen(false);
      setTimeout(() => setSuccess(null), 3000);
      
      if (selectedOfficerId) {
        const incData = await getOfficerIncentives(selectedOfficerId);
        setIncentives(incData);
      }
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data?.error || 'Failed to calculate incentives');
      setCalcModalOpen(false);
      setTimeout(() => setError(null), 5000);
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) return <div className="table-loading"><div className="spinner"></div></div>;

  return (
    <div className="management-container">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1>Officer Performance & Retention</h1>
        <button className="btn-primary" style={{ background: '#10b981', display: 'flex', alignItems: 'center', gap: '8px' }} onClick={() => setCalcModalOpen(true)}>
          <MdAttachMoney size={20} />
          <span>Run Monthly Incentives</span>
        </button>
      </div>

      {error && <div className="error-banner"><MdWarning size={20} /><span>{error}</span></div>}
      {success && <div className="success-banner"><MdCheckCircle size={20} /><span>{success}</span></div>}

      <div className="filter-bar" style={{ background: '#f8fafc', padding: '1rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginBottom: '1rem' }}>
        <label style={{ fontWeight: '500', marginRight: '1rem' }}>Select Loan Officer: </label>
        <select value={selectedOfficerId} onChange={e => setSelectedOfficerId(e.target.value)} style={{ padding: '0.5rem', borderRadius: '4px', border: '1px solid #cbd5e1', width: '300px' }}>
          <option value="">-- Select an Officer --</option>
          {officers.map(o => (
            <option key={o.id} value={o.id}>{o.name} ({o.username}) - {o.branchName}</option>
          ))}
        </select>
      </div>

      {dataLoading && <div style={{ textAlign: 'center', padding: '2rem' }}><div className="spinner"></div></div>}

      {!dataLoading && selectedOfficerId && dashboard && attritionRisk && (
        <>
          <div style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem' }}>
            <button className="btn-primary" onClick={() => setTargetModalOpen(true)}>
              <MdAssignment size={20} />
              <span>Set Targets</span>
            </button>
            <button className="btn-secondary" style={{ color: '#b91c1c', borderColor: '#b91c1c' }} onClick={() => setTransferModalOpen(true)}>
              <MdSwapHoriz size={20} />
              <span>Transfer Portfolio</span>
            </button>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '1.5rem' }}>
            {/* KPI Cards */}
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <h3 style={{ margin: '0 0 1rem 0', color: '#64748b', fontSize: '0.875rem' }}>Active Loan Count</h3>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: '#0f172a' }}>{dashboard.activeLoanCount}</div>
            </div>
            
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <h3 style={{ margin: '0 0 1rem 0', color: '#64748b', fontSize: '0.875rem' }}>Assets Under Management</h3>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: '#0f172a' }}>₹{dashboard.activeAum?.toLocaleString()}</div>
            </div>
            
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <h3 style={{ margin: '0 0 1rem 0', color: '#64748b', fontSize: '0.875rem' }}>Collection Efficiency</h3>
              <div style={{ fontSize: '2rem', fontWeight: 'bold', color: dashboard.currentMonthCollectionEfficiency >= 95 ? '#15803d' : '#b91c1c' }}>
                {dashboard.currentMonthCollectionEfficiency}%
              </div>
            </div>
            
            <div style={{ background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <h3 style={{ margin: '0 0 1rem 0', color: '#64748b', fontSize: '0.875rem' }}>Recent Trend</h3>
              <div style={{ fontSize: '1.5rem', fontWeight: 'bold', color: '#0284c7', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <MdTrendingUp /> {dashboard.recentPerformanceTrend}
              </div>
            </div>
          </div>

          <div style={{ marginTop: '2rem', background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
            <h2 style={{ fontSize: '1.25rem', marginTop: 0, borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>Attrition Risk Analysis</h2>
            
            <div style={{ display: 'flex', alignItems: 'center', gap: '2rem', marginTop: '1.5rem' }}>
              <div style={{ textAlign: 'center' }}>
                <div style={{ 
                  width: '120px', height: '120px', borderRadius: '50%', 
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  background: attritionRisk.riskBand === 'HIGH' ? '#fecaca' : attritionRisk.riskBand === 'MEDIUM' ? '#fef08a' : '#bbf7d0',
                  color: attritionRisk.riskBand === 'HIGH' ? '#991b1b' : attritionRisk.riskBand === 'MEDIUM' ? '#854d0e' : '#166534',
                  fontSize: '2.5rem', fontWeight: 'bold', border: '4px solid white', boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1)'
                }}>
                  {attritionRisk.riskScore}
                </div>
                <div style={{ marginTop: '1rem', fontWeight: 'bold', color: '#475569' }}>{attritionRisk.riskBand} RISK</div>
              </div>
              
              <div style={{ flex: 1 }}>
                <p style={{ lineHeight: '1.6', color: '#334155' }}>{attritionRisk.breakdown}</p>
                {attritionRisk.riskBand === 'HIGH' && (
                  <div style={{ marginTop: '1rem', padding: '1rem', background: '#fff1f2', color: '#be123c', borderRadius: '8px', display: 'flex', alignItems: 'flex-start', gap: '0.5rem' }}>
                    <MdWarning size={24} />
                    <p style={{ margin: 0, fontSize: '0.875rem' }}>This officer has a high predicted risk of attrition. Consider scheduling a retention meeting and reviewing compensation incentives immediately.</p>
                  </div>
                )}
              </div>
            </div>
          </div>

          <div style={{ marginTop: '2rem', background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
            <h2 style={{ fontSize: '1.25rem', marginTop: 0, borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem', display: 'flex', alignItems: 'center', gap: '10px' }}>
              <MdAttachMoney color="#10b981" /> Incentives & Payouts
            </h2>
            
            {incentives.length === 0 ? (
              <p style={{ color: '#64748b', textAlign: 'center', padding: '2rem' }}>No incentives calculated for this officer yet.</p>
            ) : (
              <div className="table-responsive" style={{ marginTop: '1rem' }}>
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Target Period</th>
                      <th>Calculated Incentive</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {incentives.sort((a,b) => (b.targetYear - a.targetYear) || (b.targetMonth - a.targetMonth)).map(inc => (
                      <tr key={inc.incentiveId}>
                        <td>{inc.targetMonth} / {inc.targetYear}</td>
                        <td style={{ fontWeight: 'bold', color: '#10b981' }}>₹{inc.calculatedIncentive.toLocaleString()}</td>
                        <td><span className={`status-badge status-${inc.status?.toLowerCase() || 'calculated'}`}>{inc.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div style={{ marginTop: '2rem', background: 'white', padding: '1.5rem', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
            <h2 style={{ fontSize: '1.25rem', marginTop: 0, borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem', display: 'flex', alignItems: 'center', gap: '10px' }}>
              <MdSchool color="#2563eb" /> Training & Certifications
              <button className="btn-secondary" style={{ marginLeft: 'auto', fontSize: '0.875rem', padding: '0.25rem 0.5rem' }} onClick={() => {
                getAllPrograms().then(progs => {
                  const id = prompt("Available Programs:\n" + progs.map(p => p.programId.substring(0,8) + " - " + p.title).join("\n") + "\n\nEnter Program ID to enroll:");
                  if (id) {
                    const actualProg = progs.find(p => p.programId.startsWith(id));
                    if (actualProg) {
                      recordAttendance({ programId: actualProg.programId, officerId: selectedOfficerId, status: 'ENROLLED' })
                        .then(() => getOfficerAttendance(selectedOfficerId).then(setTrainings));
                    }
                  }
                });
              }}>Enroll</button>
            </h2>
            
            {trainings.length === 0 ? (
              <p style={{ color: '#64748b', textAlign: 'center', padding: '2rem' }}>No training records found for this officer.</p>
            ) : (
              <div className="table-responsive" style={{ marginTop: '1rem' }}>
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Program ID</th>
                      <th>Status</th>
                      <th>Certification Date</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {trainings.map(t => (
                      <tr key={t.attendanceId}>
                        <td>{t.programId.substring(0,8)}...</td>
                        <td><span className={`status-badge status-${t.status?.toLowerCase() || 'enrolled'}`}>{t.status}</span></td>
                        <td>{t.certificationDate || 'N/A'}</td>
                        <td>
                          {t.status !== 'COMPLETED' && (
                            <button className="btn-secondary" style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem' }} onClick={() => {
                              recordAttendance({ programId: t.programId, officerId: selectedOfficerId, status: 'COMPLETED', certificationDate: new Date().toISOString().split('T')[0] })
                                .then(() => getOfficerAttendance(selectedOfficerId).then(setTrainings));
                            }}>Mark Complete</button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}

      {!dataLoading && !selectedOfficerId && (
        <div style={{ textAlign: 'center', padding: '4rem', color: '#94a3b8' }}>
          Please select a loan officer to view their dashboard.
        </div>
      )}

      {/* Target Modal */}
      <Modal isOpen={isTargetModalOpen} onClose={() => setTargetModalOpen(false)} title="Set Monthly Target">
        <form onSubmit={handleCreateTarget}>
          <div className="modal-body action-form">
            <div className="form-group" style={{ flexDirection: 'row', gap: '1rem' }}>
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                <label>Month (1-12)</label>
                <input type="number" required min="1" max="12" value={targetData.targetMonth} onChange={e => setTargetData({...targetData, targetMonth: e.target.value})} />
              </div>
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                <label>Year</label>
                <input type="number" required min="2020" value={targetData.targetYear} onChange={e => setTargetData({...targetData, targetYear: e.target.value})} />
              </div>
            </div>
            <div className="form-group">
              <label>Target Disbursement Amount (₹)</label>
              <input type="number" required value={targetData.targetDisbursementAmount} onChange={e => setTargetData({...targetData, targetDisbursementAmount: e.target.value})} />
            </div>
            <div className="form-group">
              <label>Target Loan Count</label>
              <input type="number" required value={targetData.targetLoanCount} onChange={e => setTargetData({...targetData, targetLoanCount: e.target.value})} />
            </div>
            <div className="form-group">
              <label>Target Collection Efficiency (%)</label>
              <input type="number" required min="0" max="100" step="0.01" value={targetData.targetCollectionEfficiency} onChange={e => setTargetData({...targetData, targetCollectionEfficiency: e.target.value})} />
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setTargetModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" disabled={actionLoading}>{actionLoading ? 'Saving...' : 'Create Target'}</button>
          </div>
        </form>
      </Modal>

      {/* Transfer Portfolio Modal */}
      <Modal isOpen={isTransferModalOpen} onClose={() => setTransferModalOpen(false)} title="Transfer Portfolio">
        <form onSubmit={handleTransferPortfolio}>
          <div className="modal-body action-form">
            <div style={{ padding: '1rem', background: '#fffbeb', color: '#b45309', borderRadius: '8px', marginBottom: '1rem' }}>
              <strong>Warning:</strong> This action will permanently move all groups and active loan applications from the current officer to the new officer.
            </div>
            <div className="form-group">
              <label>Select Target Officer</label>
              <select required value={transferData.newOfficerId} onChange={e => setTransferData({ newOfficerId: e.target.value })}>
                <option value="">-- Target Officer --</option>
                {officers.filter(o => o.id !== selectedOfficerId).map(o => (
                  <option key={o.id} value={o.id}>{o.name} ({o.branchName})</option>
                ))}
              </select>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setTransferModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" style={{ background: '#b91c1c' }} disabled={actionLoading}>{actionLoading ? 'Transferring...' : 'Transfer Now'}</button>
          </div>
        </form>
      </Modal>

      {/* Calculate Incentives Modal */}
      <Modal isOpen={isCalcModalOpen} onClose={() => setCalcModalOpen(false)} title="Run Monthly Incentives">
        <form onSubmit={handleCalculateIncentives}>
          <div className="modal-body action-form">
            <div style={{ padding: '1rem', background: '#eff6ff', color: '#1e40af', borderRadius: '8px', marginBottom: '1rem' }}>
              <strong>Info:</strong> This will calculate incentives for all officers for the selected month and year based on active slabs and achieved targets.
            </div>
            <div className="form-group" style={{ flexDirection: 'row', gap: '1rem' }}>
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                <label>Month (1-12)</label>
                <input type="number" required min="1" max="12" value={calcData.month} onChange={e => setCalcData({...calcData, month: e.target.value})} />
              </div>
              <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                <label>Year</label>
                <input type="number" required min="2020" value={calcData.year} onChange={e => setCalcData({...calcData, year: e.target.value})} />
              </div>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={() => setCalcModalOpen(false)}>Cancel</button>
            <button type="submit" className="btn-primary" style={{ background: '#10b981' }} disabled={actionLoading}>{actionLoading ? 'Calculating...' : 'Run Calculations'}</button>
          </div>
        </form>
      </Modal>

    </div>
  );
};

export default OfficerPerformance;
