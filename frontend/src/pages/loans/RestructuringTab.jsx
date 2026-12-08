import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { 
    getLoanRestructuringRequests, 
    submitRestructuringRequest, 
    approveRestructuring, 
    rejectRestructuring 
} from '../../api/restructuringApi';
import { MdAdd, MdWarning, MdCheck, MdClose } from 'react-icons/md';

const Modal = ({ isOpen, onClose, title, children }) => {
    if (!isOpen) return null;
    return (
        <div className="modal-overlay">
            <div className="modal-content" style={{ maxWidth: '500px' }}>
                <div className="modal-header">
                    <h3>{title}</h3>
                    <button className="close-btn" onClick={onClose}><MdClose size={20} /></button>
                </div>
                {children}
            </div>
        </div>
    );
};

const RestructuringTab = ({ loanId, onScheduleUpdated }) => {
    const { user } = useAuth();
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    
    // Form state
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [formData, setFormData] = useState({ hardshipReason: '', revisedTenureMonths: '' });
    const [submitting, setSubmitting] = useState(false);
    
    // Action state
    const [processingId, setProcessingId] = useState(null);

    const isManagerOrAdmin = ['BRANCH_MANAGER', 'ADMIN'].includes(user?.role);

    const fetchRequests = async () => {
        try {
            setLoading(true);
            const data = await getLoanRestructuringRequests(loanId);
            setRequests(data);
        } catch (err) {
            console.error("Error fetching restructuring requests", err);
            setError("Failed to load restructuring requests.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (loanId) {
            fetchRequests();
        }
    }, [loanId]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            setSubmitting(true);
            await submitRestructuringRequest({
                loanId,
                hardshipReason: formData.hardshipReason,
                revisedTenureMonths: parseInt(formData.revisedTenureMonths)
            });
            setIsModalOpen(false);
            setFormData({ hardshipReason: '', revisedTenureMonths: '' });
            fetchRequests();
        } catch (err) {
            console.error("Error submitting request", err);
            alert(err.response?.data?.message || "Failed to submit request.");
        } finally {
            setSubmitting(false);
        }
    };

    const handleAction = async (requestId, action) => {
        if (!window.confirm(`Are you sure you want to ${action} this request?`)) return;
        
        try {
            setProcessingId(requestId);
            if (action === 'approve') {
                await approveRestructuring(requestId);
                if (onScheduleUpdated) onScheduleUpdated(); // Trigger LoanDetails to refresh schedule
            } else {
                await rejectRestructuring(requestId);
            }
            fetchRequests();
        } catch (err) {
            console.error(`Error ${action} request`, err);
            alert(err.response?.data?.message || `Failed to ${action} request.`);
        } finally {
            setProcessingId(null);
        }
    };

    if (loading) return <div style={{ padding: '24px', textAlign: 'center' }}>Loading restructuring requests...</div>;

    return (
        <div className="restructuring-tab" style={{ padding: '24px', animation: 'fadeIn 0.3s ease' }}>
            {error && <div className="error-banner" style={{ marginBottom: '16px' }}><MdWarning size={20} /><span>{error}</span></div>}

            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
                <h3 style={{ margin: 0, color: '#1e293b' }}>Restructuring Requests</h3>
                
                <button 
                    className="btn-primary" 
                    onClick={() => setIsModalOpen(true)}
                    style={{ display: 'flex', alignItems: 'center', gap: '8px' }}
                >
                    <MdAdd size={20} /> Request Restructuring
                </button>
            </div>

            {requests.length === 0 ? (
                <div className="empty-state" style={{ textAlign: 'center', padding: '40px', background: '#f8fafc', borderRadius: '8px', border: '1px dashed #cbd5e1' }}>
                    <p style={{ color: '#64748b' }}>No restructuring requests found for this loan.</p>
                </div>
            ) : (
                <div className="requests-list" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
                    {requests.map(request => (
                        <div key={request.requestId} className="request-card" style={{ background: 'white', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0', boxShadow: '0 1px 3px rgba(0,0,0,0.05)' }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                                <div>
                                    <h4 style={{ margin: '0 0 8px 0', color: '#0f172a' }}>Requested Tenure: {request.revisedTenureMonths} Months</h4>
                                    <span style={{ fontSize: '0.85rem', color: '#64748b' }}>
                                        Submitted on {new Date(request.createdAt).toLocaleDateString()}
                                    </span>
                                </div>
                                <span style={{ 
                                    padding: '6px 12px', 
                                    borderRadius: '16px', 
                                    fontSize: '0.8rem', 
                                    fontWeight: 'bold',
                                    background: request.status === 'APPROVED' ? '#dcfce7' : request.status === 'REJECTED' ? '#fee2e2' : '#fef3c7',
                                    color: request.status === 'APPROVED' ? '#166534' : request.status === 'REJECTED' ? '#991b1b' : '#92400e'
                                }}>
                                    {request.status}
                                </span>
                            </div>

                            <div style={{ background: '#f8fafc', padding: '12px', borderRadius: '6px', border: '1px solid #e2e8f0', marginBottom: '16px' }}>
                                <p style={{ margin: 0, fontSize: '0.9rem', color: '#334155', lineHeight: '1.5' }}>
                                    <strong>Hardship Reason:</strong><br/>
                                    {request.hardshipReason}
                                </p>
                            </div>

                            {request.status === 'PENDING' && isManagerOrAdmin && (
                                <div style={{ display: 'flex', gap: '12px', marginTop: '16px', borderTop: '1px solid #e2e8f0', paddingTop: '16px' }}>
                                    <button 
                                        onClick={() => handleAction(request.requestId, 'approve')}
                                        disabled={processingId === request.requestId}
                                        style={{ display: 'flex', alignItems: 'center', gap: '6px', padding: '8px 16px', background: '#10b981', color: 'white', border: 'none', borderRadius: '6px', cursor: 'pointer', fontWeight: 600 }}
                                    >
                                        <MdCheck /> {processingId === request.requestId ? 'Processing...' : 'Approve'}
                                    </button>
                                    <button 
                                        onClick={() => handleAction(request.requestId, 'reject')}
                                        disabled={processingId === request.requestId}
                                        style={{ display: 'flex', alignItems: 'center', gap: '6px', padding: '8px 16px', background: 'transparent', color: '#ef4444', border: '1px solid #ef4444', borderRadius: '6px', cursor: 'pointer', fontWeight: 600 }}
                                    >
                                        <MdClose /> Reject
                                    </button>
                                </div>
                            )}
                            
                            {request.status !== 'PENDING' && request.approvedAt && (
                                <div style={{ fontSize: '0.85rem', color: '#64748b', marginTop: '12px' }}>
                                    Action taken on: {new Date(request.approvedAt).toLocaleString()}
                                </div>
                            )}
                        </div>
                    ))}
                </div>
            )}

            <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title="Submit Restructuring Request">
                <form onSubmit={handleSubmit}>
                    <div className="modal-body action-form">
                        <div className="alert-info" style={{ marginBottom: '16px', padding: '12px', background: '#eff6ff', borderLeft: '4px solid #3b82f6', color: '#1e40af', borderRadius: '4px' }}>
                            <p style={{ margin: 0, fontSize: '0.9rem' }}>
                                Submitting a restructuring request will flag this loan for management review. If approved, the remaining outstanding principal will be spread across the new requested tenure.
                            </p>
                        </div>
                        
                        <div className="form-group">
                            <label className="info-label">Revised Tenure (Remaining Months) *</label>
                            <input 
                                type="number" 
                                min="1"
                                required 
                                value={formData.revisedTenureMonths} 
                                onChange={e => setFormData({...formData, revisedTenureMonths: e.target.value})} 
                                placeholder="e.g. 24"
                            />
                        </div>

                        <div className="form-group">
                            <label className="info-label">Hardship Reason *</label>
                            <textarea 
                                required 
                                value={formData.hardshipReason} 
                                onChange={e => setFormData({...formData, hardshipReason: e.target.value})} 
                                rows="4"
                                placeholder="Explain why the borrower needs restructuring..."
                                style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px', resize: 'vertical' }}
                            />
                        </div>
                    </div>
                    <div className="modal-footer" style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', padding: '16px 24px', borderTop: '1px solid #e2e8f0' }}>
                        <button type="button" className="btn-secondary" onClick={() => setIsModalOpen(false)}>Cancel</button>
                        <button type="submit" className="btn-primary" disabled={submitting}>{submitting ? 'Submitting...' : 'Submit Request'}</button>
                    </div>
                </form>
            </Modal>
        </div>
    );
};

export default RestructuringTab;
