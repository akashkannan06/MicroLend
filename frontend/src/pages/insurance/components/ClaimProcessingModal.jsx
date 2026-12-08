import React, { useState } from 'react';
import insuranceApi from '../../../api/insuranceApi';

const ClaimProcessingModal = ({ claim, onClose, onRefresh }) => {
    const [loading, setLoading] = useState(false);
    const [status, setStatus] = useState(claim.status);
    const [insurerReference, setInsurerReference] = useState(claim.insurerReference || '');
    
    // Settlement specific
    const [settlementAmount, setSettlementAmount] = useState(claim.claimAmount);
    const [settlementDate, setSettlementDate] = useState(new Date().toISOString().split('T')[0]);

    const handleUpdateStatus = async (e) => {
        e.preventDefault();
        try {
            setLoading(true);
            await insuranceApi.updateClaimStatus(claim.claimId, { status, insurerReference });
            onRefresh();
            onClose();
        } catch (error) {
            console.error('Failed to update status', error);
            alert('Failed to update status');
        } finally {
            setLoading(false);
        }
    };

    const handleSettle = async (e) => {
        e.preventDefault();
        try {
            setLoading(true);
            await insuranceApi.settleClaim(claim.claimId, { settlementAmount, settlementDate });
            onRefresh();
            onClose();
        } catch (error) {
            console.error('Failed to settle claim', error);
            alert('Failed to settle claim');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content claim-modal">
                <div className="modal-header">
                    <h2>Process Claim: {claim.claimId.substring(0,8)}...</h2>
                    <button className="close-btn" onClick={onClose}>&times;</button>
                </div>
                <div className="modal-body">
                    <div className="claim-info-grid">
                        <div className="info-item">
                            <label>Loan ID</label>
                            <span>{claim.loanId}</span>
                        </div>
                        <div className="info-item">
                            <label>Borrower ID</label>
                            <span>{claim.borrowerId}</span>
                        </div>
                        <div className="info-item">
                            <label>Date of Death</label>
                            <span>{claim.deathDate}</span>
                        </div>
                        <div className="info-item">
                            <label>Claim Amount</label>
                            <span className="highlight-amount">₹{claim.claimAmount.toLocaleString()}</span>
                        </div>
                    </div>

                    <div className="modal-section-divider"></div>

                    {claim.status !== 'APPROVED' && claim.status !== 'SETTLED' && claim.status !== 'REJECTED' && (
                        <form onSubmit={handleUpdateStatus} className="modal-form">
                            <h3>Update Status</h3>
                            <div className="form-group">
                                <label>New Status</label>
                                <select value={status} onChange={(e) => setStatus(e.target.value)} required>
                                    <option value="SUBMITTED">Submitted</option>
                                    <option value="UNDER_REVIEW">Under Review</option>
                                    <option value="APPROVED">Approved</option>
                                    <option value="REJECTED">Rejected</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Insurer Reference (Optional)</label>
                                <input 
                                    type="text" 
                                    value={insurerReference} 
                                    onChange={(e) => setInsurerReference(e.target.value)} 
                                />
                            </div>
                            <div className="form-actions">
                                <button type="submit" className="primary-btn" disabled={loading}>
                                    {loading ? 'Updating...' : 'Update Status'}
                                </button>
                            </div>
                        </form>
                    )}

                    {claim.status === 'APPROVED' && (
                        <form onSubmit={handleSettle} className="modal-form settlement-form">
                            <h3>Settle Claim</h3>
                            <div className="form-group">
                                <label>Settlement Amount (₹)</label>
                                <input 
                                    type="number" 
                                    step="0.01"
                                    value={settlementAmount} 
                                    onChange={(e) => setSettlementAmount(e.target.value)} 
                                    required 
                                />
                            </div>
                            <div className="form-group">
                                <label>Settlement Date</label>
                                <input 
                                    type="date" 
                                    value={settlementDate} 
                                    onChange={(e) => setSettlementDate(e.target.value)} 
                                    required 
                                />
                            </div>
                            <div className="form-actions">
                                <button type="submit" className="success-btn" disabled={loading}>
                                    {loading ? 'Settling...' : 'Complete Settlement'}
                                </button>
                            </div>
                        </form>
                    )}

                    {(claim.status === 'SETTLED' || claim.status === 'REJECTED') && (
                        <div className="alert-box info-alert">
                            <p>This claim has been {claim.status.toLowerCase()}. No further actions can be taken.</p>
                            {claim.status === 'SETTLED' && (
                                <p><strong>Settlement Amount: </strong> ₹{claim.settlementAmount?.toLocaleString()}</p>
                            )}
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default ClaimProcessingModal;
