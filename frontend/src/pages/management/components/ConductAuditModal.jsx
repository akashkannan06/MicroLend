import React, { useState } from 'react';
import { createBranchAudit } from '../../../api/auditApi';
import { MdAdd, MdDelete, MdClose } from 'react-icons/md';

const ConductAuditModal = ({ isOpen, onClose, branchId, auditorId, onSuccess }) => {
    const [remarks, setRemarks] = useState('');
    const [checklistItems, setChecklistItems] = useState([
        { checkName: 'Cash Register Verified', isPassed: true, remarks: '' },
        { checkName: 'Security Protocols Followed', isPassed: true, remarks: '' },
        { checkName: 'Loan Documentation Complete', isPassed: true, remarks: '' }
    ]);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState('');

    if (!isOpen) return null;

    const handleAddItem = () => {
        setChecklistItems([...checklistItems, { checkName: '', isPassed: true, remarks: '' }]);
    };

    const handleRemoveItem = (index) => {
        const newItems = [...checklistItems];
        newItems.splice(index, 1);
        setChecklistItems(newItems);
    };

    const handleItemChange = (index, field, value) => {
        const newItems = [...checklistItems];
        newItems[index][field] = value;
        setChecklistItems(newItems);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        // Validation
        if (checklistItems.length === 0) {
            setError("At least one checklist item is required.");
            return;
        }
        for (let item of checklistItems) {
            if (!item.checkName.trim()) {
                setError("All checklist items must have a name.");
                return;
            }
        }

        try {
            setSubmitting(true);
            setError('');
            await createBranchAudit(branchId, auditorId, {
                remarks,
                checklistItems
            });
            onSuccess();
        } catch (err) {
            console.error("Error creating audit", err);
            setError(err.response?.data?.message || "Failed to create branch audit.");
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content" style={{ maxWidth: '700px', maxHeight: '90vh', overflowY: 'auto' }}>
                <div className="modal-header">
                    <h3>Conduct Branch Audit</h3>
                    <button className="close-btn" onClick={onClose}><MdClose size={20} /></button>
                </div>

                <form onSubmit={handleSubmit}>
                    <div className="modal-body action-form">
                        {error && <div className="error-message" style={{ color: '#ef4444', marginBottom: '16px' }}>{error}</div>}

                        <div className="form-group">
                            <label className="info-label">Overall Audit Remarks</label>
                            <textarea 
                                value={remarks}
                                onChange={e => setRemarks(e.target.value)}
                                rows="3"
                                placeholder="General observations about the branch..."
                                style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }}
                            />
                        </div>

                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '24px', marginBottom: '12px' }}>
                            <h4 style={{ margin: 0, color: '#1e293b' }}>Audit Checklist</h4>
                            <button type="button" onClick={handleAddItem} className="btn-secondary" style={{ padding: '4px 8px', fontSize: '0.85rem', display: 'flex', alignItems: 'center', gap: '4px' }}>
                                <MdAdd /> Add Item
                            </button>
                        </div>

                        <div className="checklist-container" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                            {checklistItems.map((item, index) => (
                                <div key={index} style={{ display: 'flex', gap: '12px', alignItems: 'flex-start', background: '#f8fafc', padding: '12px', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
                                    <div style={{ flex: 1 }}>
                                        <input 
                                            type="text" 
                                            value={item.checkName}
                                            onChange={e => handleItemChange(index, 'checkName', e.target.value)}
                                            placeholder="Check Name (e.g., Vault Secured)"
                                            required
                                            style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px', marginBottom: '8px' }}
                                        />
                                        <input 
                                            type="text" 
                                            value={item.remarks}
                                            onChange={e => handleItemChange(index, 'remarks', e.target.value)}
                                            placeholder="Item Remarks (Optional)"
                                            style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }}
                                        />
                                    </div>
                                    <div style={{ display: 'flex', flexDirection: 'column', gap: '8px', alignItems: 'center' }}>
                                        <select 
                                            value={item.isPassed ? "true" : "false"}
                                            onChange={e => handleItemChange(index, 'isPassed', e.target.value === 'true')}
                                            style={{ padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px', background: item.isPassed ? '#dcfce7' : '#fee2e2', color: item.isPassed ? '#166534' : '#991b1b', fontWeight: 'bold' }}
                                        >
                                            <option value="true">PASS</option>
                                            <option value="false">FAIL</option>
                                        </select>
                                        {checklistItems.length > 1 && (
                                            <button type="button" onClick={() => handleRemoveItem(index)} style={{ background: 'none', border: 'none', color: '#ef4444', cursor: 'pointer', display: 'flex', alignItems: 'center' }}>
                                                <MdDelete size={20} />
                                            </button>
                                        )}
                                    </div>
                                </div>
                            ))}
                        </div>
                    </div>
                    <div className="modal-footer" style={{ marginTop: '24px', borderTop: '1px solid #e2e8f0', paddingTop: '16px' }}>
                        <button type="button" className="btn-secondary" onClick={onClose}>Cancel</button>
                        <button type="submit" className="btn-primary" disabled={submitting}>{submitting ? 'Submitting...' : 'Complete Audit'}</button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default ConductAuditModal;
