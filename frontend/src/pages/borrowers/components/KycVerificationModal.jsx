import React, { useState } from 'react';
import { verifyKyc } from '../../../api/kycApi';

const KycVerificationModal = ({ borrowerId, onClose, onSuccess }) => {
    const [otp, setOtp] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!otp.trim()) {
            setError('OTP is required');
            return;
        }

        try {
            setLoading(true);
            setError('');
            await verifyKyc({ borrowerId, otp });
            onSuccess();
        } catch (err) {
            console.error("KYC Verification Error", err);
            setError(err.response?.data?.message || 'Verification failed. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content kyc-modal" style={{ maxWidth: '400px' }}>
                <div className="modal-header">
                    <h2>KYC Verification</h2>
                    <button className="close-btn" onClick={onClose}>&times;</button>
                </div>
                
                <form onSubmit={handleSubmit} className="modal-form">
                    <div className="modal-body">
                        <p className="subtitle" style={{ marginBottom: '16px', color: '#64748b' }}>
                            Please enter the 6-digit OTP sent to the borrower's registered mobile number.
                        </p>

                        {error && <div className="error-message" style={{ color: '#ef4444', marginBottom: '12px', fontSize: '0.85rem' }}>{error}</div>}

                        <div className="form-group">
                            <label>OTP *</label>
                            <input 
                                type="text" 
                                value={otp} 
                                onChange={(e) => setOtp(e.target.value)}
                                placeholder="e.g. 123456"
                                maxLength="6"
                                required
                            />
                        </div>
                    </div>
                    
                    <div className="modal-footer" style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '24px' }}>
                        <button type="button" className="btn-cancel" onClick={onClose} style={{ padding: '8px 16px', border: '1px solid #cbd5e1', borderRadius: '6px', cursor: 'pointer', background: 'transparent' }}>
                            Cancel
                        </button>
                        <button type="submit" className="btn-primary" disabled={loading} style={{ padding: '8px 16px', border: 'none', borderRadius: '6px', cursor: 'pointer', background: '#3b82f6', color: 'white' }}>
                            {loading ? 'Verifying...' : 'Verify OTP'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default KycVerificationModal;
