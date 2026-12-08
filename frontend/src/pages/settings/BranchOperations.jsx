import React, { useState, useEffect } from 'react';
import { settingsApi } from '../../api/settingsApi';
import { getAllBranches } from '../../api/staffApi';
import './Settings.css';

function BranchOperations() {
    const [branches, setBranches] = useState([]);
    const [selectedBranchId, setSelectedBranchId] = useState('');
    const [activeTab, setActiveTab] = useState('audits'); // 'audits' or 'expenses'
    
    const [audits, setAudits] = useState([]);
    const [expenses, setExpenses] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    // Form Modals
    const [isAuditModalOpen, setIsAuditModalOpen] = useState(false);
    const [isExpenseModalOpen, setIsExpenseModalOpen] = useState(false);

    // Forms State
    const [auditForm, setAuditForm] = useState({ auditorId: '', remarks: '', items: [{ itemCategory: '', description: '', score: 5, remarks: '' }] });
    const [expenseForm, setExpenseForm] = useState({ expenseDate: new Date().toISOString().split('T')[0], category: 'RENT', amount: '', description: '' });

    useEffect(() => {
        fetchBranches();
    }, []);

    useEffect(() => {
        if (selectedBranchId) {
            if (activeTab === 'audits') fetchAudits();
            if (activeTab === 'expenses') fetchExpenses();
        }
    }, [selectedBranchId, activeTab]);

    const fetchBranches = async () => {
        try {
            const data = await getAllBranches();
            setBranches(data);
            if (data.length > 0) setSelectedBranchId(data[0].branchId);
        } catch (err) {
            console.error('Failed to load branches', err);
        }
    };

    const fetchAudits = async () => {
        setLoading(true);
        try {
            const res = await settingsApi.getBranchAudits(selectedBranchId);
            setAudits(res.data);
            setError(null);
        } catch (err) {
            setError('Failed to load audits.');
        } finally {
            setLoading(false);
        }
    };

    const fetchExpenses = async () => {
        setLoading(true);
        try {
            const res = await settingsApi.getBranchExpenses(selectedBranchId);
            setExpenses(res.data);
            setError(null);
        } catch (err) {
            setError('Failed to load expenses. Please ensure backend is updated.');
        } finally {
            setLoading(false);
        }
    };

    const handleAuditSubmit = async (e) => {
        e.preventDefault();
        try {
            const payload = {
                remarks: auditForm.remarks,
                checklistItems: auditForm.items
            };
            await settingsApi.createBranchAudit(selectedBranchId, auditForm.auditorId, payload);
            setIsAuditModalOpen(false);
            setAuditForm({ auditorId: '', remarks: '', items: [{ itemCategory: '', description: '', score: 5, remarks: '' }] });
            fetchAudits();
        } catch (err) {
            alert('Failed to submit audit');
        }
    };

    const handleExpenseSubmit = async (e) => {
        e.preventDefault();
        try {
            await settingsApi.recordBranchExpense(selectedBranchId, expenseForm);
            setIsExpenseModalOpen(false);
            setExpenseForm({ expenseDate: new Date().toISOString().split('T')[0], category: 'RENT', amount: '', description: '' });
            fetchExpenses();
        } catch (err) {
            alert('Failed to record expense');
        }
    };

    const addChecklistItem = () => {
        setAuditForm(prev => ({
            ...prev,
            items: [...prev.items, { itemCategory: '', description: '', score: 5, remarks: '' }]
        }));
    };

    return (
        <div className="settings-container">
            <div className="settings-header">
                <h1>Branch Operations Tracker</h1>
                
                <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
                    <label style={{ fontWeight: 500 }}>Select Branch:</label>
                    <select 
                        value={selectedBranchId} 
                        onChange={(e) => setSelectedBranchId(e.target.value)}
                        style={{ padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--border-color)' }}
                    >
                        <option value="">-- Select Branch --</option>
                        {branches.map(b => (
                            <option key={b.branchId} value={b.branchId}>{b.branchName} ({b.branchCode})</option>
                        ))}
                    </select>
                </div>
            </div>

            <div className="tabs-container">
                <button className={`tab-btn ${activeTab === 'audits' ? 'active' : ''}`} onClick={() => setActiveTab('audits')}>Branch Audits</button>
                <button className={`tab-btn ${activeTab === 'expenses' ? 'active' : ''}`} onClick={() => setActiveTab('expenses')}>Operating Expenses</button>
            </div>

            {selectedBranchId ? (
                <div className="settings-card">
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '20px' }}>
                        <h2>{activeTab === 'audits' ? 'Audit History' : 'Recorded Expenses'}</h2>
                        <button 
                            className="btn btn-primary"
                            onClick={() => activeTab === 'audits' ? setIsAuditModalOpen(true) : setIsExpenseModalOpen(true)}
                        >
                            + {activeTab === 'audits' ? 'New Audit' : 'Record Expense'}
                        </button>
                    </div>

                    {error && <div className="alert alert-danger">{error}</div>}
                    
                    {loading ? (
                        <p>Loading...</p>
                    ) : activeTab === 'audits' ? (
                        <div style={{ overflowX: 'auto' }}>
                            <table className="settings-table">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Auditor ID</th>
                                        <th>Score</th>
                                        <th>Remarks</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {audits.map(audit => (
                                        <tr key={audit.auditId}>
                                            <td>{audit.auditDate}</td>
                                            <td style={{ fontFamily: 'monospace' }}>{audit.auditorId.substring(0,8)}...</td>
                                            <td><span style={{ fontWeight: 600, color: audit.overallScore >= 80 ? '#059669' : '#dc2626' }}>{audit.overallScore}%</span></td>
                                            <td>{audit.remarks}</td>
                                        </tr>
                                    ))}
                                    {audits.length === 0 && <tr><td colSpan="4">No audits found for this branch.</td></tr>}
                                </tbody>
                            </table>
                        </div>
                    ) : (
                        <div style={{ overflowX: 'auto' }}>
                            <table className="settings-table">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Category</th>
                                        <th>Amount</th>
                                        <th>Description</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {expenses.map(exp => (
                                        <tr key={exp.expenseId}>
                                            <td>{exp.expenseDate}</td>
                                            <td><span className="status-badge" style={{ backgroundColor: '#f3f4f6', color: '#374151' }}>{exp.category}</span></td>
                                            <td style={{ fontWeight: 600 }}>₹{exp.amount}</td>
                                            <td>{exp.description}</td>
                                        </tr>
                                    ))}
                                    {expenses.length === 0 && <tr><td colSpan="4">No expenses found for this branch.</td></tr>}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            ) : (
                <div className="alert alert-warning">Please select a branch from the dropdown above to view its operations.</div>
            )}

            {/* Audit Modal */}
            {isAuditModalOpen && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <h2>Conduct Branch Audit</h2>
                        <form className="settings-form single-column" onSubmit={handleAuditSubmit}>
                            <div className="form-group">
                                <label>Auditor User ID *</label>
                                <input type="text" value={auditForm.auditorId} onChange={e => setAuditForm({...auditForm, auditorId: e.target.value})} required />
                            </div>
                            <div className="form-group">
                                <label>Overall Remarks *</label>
                                <textarea value={auditForm.remarks} onChange={e => setAuditForm({...auditForm, remarks: e.target.value})} required rows="2" />
                            </div>
                            
                            <h4>Checklist Items</h4>
                            {auditForm.items.map((item, index) => (
                                <div key={index} style={{ padding: '12px', border: '1px solid #e5e7eb', borderRadius: '6px', marginBottom: '8px', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px' }}>
                                    <input type="text" placeholder="Category (e.g. Security)" value={item.itemCategory} onChange={e => {
                                        const newItems = [...auditForm.items];
                                        newItems[index].itemCategory = e.target.value;
                                        setAuditForm({...auditForm, items: newItems});
                                    }} required />
                                    <input type="number" min="1" max="5" placeholder="Score (1-5)" value={item.score} onChange={e => {
                                        const newItems = [...auditForm.items];
                                        newItems[index].score = e.target.value;
                                        setAuditForm({...auditForm, items: newItems});
                                    }} required />
                                    <input type="text" placeholder="Description" style={{ gridColumn: '1 / -1' }} value={item.description} onChange={e => {
                                        const newItems = [...auditForm.items];
                                        newItems[index].description = e.target.value;
                                        setAuditForm({...auditForm, items: newItems});
                                    }} required />
                                </div>
                            ))}
                            <button type="button" onClick={addChecklistItem} style={{ background: 'none', border: 'none', color: 'var(--primary-color)', cursor: 'pointer', textAlign: 'left', fontWeight: 500 }}>+ Add Item</button>

                            <div className="form-actions">
                                <button type="button" className="btn btn-secondary" onClick={() => setIsAuditModalOpen(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary">Submit Audit</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* Expense Modal */}
            {isExpenseModalOpen && (
                <div className="modal-overlay">
                    <div className="modal-content" style={{ maxWidth: '500px' }}>
                        <h2>Record Operating Expense</h2>
                        <form className="settings-form single-column" onSubmit={handleExpenseSubmit}>
                            <div className="form-group">
                                <label>Expense Date *</label>
                                <input type="date" value={expenseForm.expenseDate} onChange={e => setExpenseForm({...expenseForm, expenseDate: e.target.value})} required />
                            </div>
                            <div className="form-group">
                                <label>Category *</label>
                                <select value={expenseForm.category} onChange={e => setExpenseForm({...expenseForm, category: e.target.value})}>
                                    <option value="RENT">Rent</option>
                                    <option value="SALARY">Salary</option>
                                    <option value="UTILITIES">Utilities</option>
                                    <option value="MAINTENANCE">Maintenance</option>
                                    <option value="TRAVEL">Travel</option>
                                    <option value="MARKETING">Marketing</option>
                                    <option value="OTHER">Other</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Amount (₹) *</label>
                                <input type="number" step="0.01" value={expenseForm.amount} onChange={e => setExpenseForm({...expenseForm, amount: e.target.value})} required />
                            </div>
                            <div className="form-group">
                                <label>Description</label>
                                <textarea value={expenseForm.description} onChange={e => setExpenseForm({...expenseForm, description: e.target.value})} rows="2" />
                            </div>
                            
                            <div className="form-actions">
                                <button type="button" className="btn btn-secondary" onClick={() => setIsExpenseModalOpen(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary">Save Expense</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default BranchOperations;
