import React, { useState } from 'react';
import { addBankAccount } from '../../../api/bankAccountApi';

const AddBankAccountModal = ({ borrowerId, onClose, onSuccess }) => {
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [formData, setFormData] = useState({
        accountNumber: '',
        ifscCode: '',
        bankName: '',
        accountHolderName: ''
    });

    const handleChange = (e) => {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        if (!formData.accountNumber || !formData.ifscCode || !formData.bankName || !formData.accountHolderName) {
            setError('All fields are required');
            return;
        }

        try {
            setLoading(true);
            setError('');
            await addBankAccount({
                borrowerId,
                ...formData
            });
            onSuccess();
        } catch (err) {
            console.error("Add Bank Account Error", err);
            setError(err.response?.data?.message || 'Failed to add bank account.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content bank-modal" style={{ maxWidth: '500px' }}>
                <div className="modal-header">
                    <h2>Add Bank Account</h2>
                    <button className="close-btn" onClick={onClose}>&times;</button>
                </div>
                
                <form onSubmit={handleSubmit} className="modal-form">
                    <div className="modal-body">
                        {error && <div className="error-message" style={{ color: '#ef4444', marginBottom: '12px', fontSize: '0.85rem' }}>{error}</div>}

                        <div className="form-group">
                            <label>Bank Name *</label>
                            <input 
                                type="text" 
                                name="bankName"
                                value={formData.bankName} 
                                onChange={handleChange}
                                placeholder="e.g. State Bank of India"
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>Account Number *</label>
                            <input 
                                type="text" 
                                name="accountNumber"
                                value={formData.accountNumber} 
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>IFSC Code *</label>
                            <input 
                                type="text" 
                                name="ifscCode"
                                value={formData.ifscCode} 
                                onChange={handleChange}
                                placeholder="e.g. SBIN0001234"
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label>Account Holder Name *</label>
                            <input 
                                type="text" 
                                name="accountHolderName"
                                value={formData.accountHolderName} 
                                onChange={handleChange}
                                required
                            />
                        </div>
                    </div>
                    
                    <div className="modal-footer" style={{ display: 'flex', justifyContent: 'flex-end', gap: '12px', marginTop: '24px' }}>
                        <button type="button" className="btn-cancel" onClick={onClose} style={{ padding: '8px 16px', border: '1px solid #cbd5e1', borderRadius: '6px', cursor: 'pointer', background: 'transparent' }}>
                            Cancel
                        </button>
                        <button type="submit" className="btn-primary" disabled={loading} style={{ padding: '8px 16px', border: 'none', borderRadius: '6px', cursor: 'pointer', background: '#3b82f6', color: 'white' }}>
                            {loading ? 'Adding...' : 'Add Account'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default AddBankAccountModal;
