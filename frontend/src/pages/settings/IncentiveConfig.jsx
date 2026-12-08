import React, { useState, useEffect } from 'react';
import { settingsApi } from '../../api/settingsApi';
import './Settings.css';

function IncentiveConfig() {
    const [slabs, setSlabs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    
    // Form state
    const [formData, setFormData] = useState({
        minTargetPercentage: '',
        maxTargetPercentage: '',
        incentiveAmount: ''
    });

    useEffect(() => {
        fetchSlabs();
    }, []);

    const fetchSlabs = async () => {
        try {
            setLoading(true);
            const response = await settingsApi.getIncentiveSlabs();
            setSlabs(response.data);
            setError(null);
        } catch (err) {
            console.error('Error fetching incentive slabs:', err);
            setError('Failed to load incentive slabs. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    const handleInputChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await settingsApi.createIncentiveSlab(formData);
            setIsModalOpen(false);
            setFormData({ minTargetPercentage: '', maxTargetPercentage: '', incentiveAmount: '' });
            fetchSlabs();
        } catch (err) {
            console.error('Error creating slab:', err);
            alert('Failed to create incentive slab. Check if ranges overlap.');
        }
    };

    if (loading) return <div className="settings-container">Loading incentive slabs...</div>;

    return (
        <div className="settings-container">
            <div className="settings-header">
                <h1>Officer Incentive Configuration</h1>
                <button className="btn btn-primary" onClick={() => setIsModalOpen(true)}>+ New Slab</button>
            </div>
            
            {error && <div className="alert alert-danger">{error}</div>}

            <div className="settings-card">
                <h2>Active Incentive Slabs</h2>
                <p style={{ color: 'var(--text-muted)', marginBottom: '16px', fontSize: '14px' }}>
                    Slabs define the bonus payout structure for loan officers based on their target achievement percentage.
                </p>
                
                {slabs.length === 0 ? (
                    <p>No incentive slabs configured.</p>
                ) : (
                    <div style={{ overflowX: 'auto' }}>
                        <table className="settings-table">
                            <thead>
                                <tr>
                                    <th>Min Target Achievement (%)</th>
                                    <th>Max Target Achievement (%)</th>
                                    <th>Incentive Payout (₹)</th>
                                </tr>
                            </thead>
                            <tbody>
                                {slabs.map(slab => (
                                    <tr key={slab.slabId}>
                                        <td>{slab.minTargetPercentage}%</td>
                                        <td>{slab.maxTargetPercentage ? `${slab.maxTargetPercentage}%` : 'No Upper Limit'}</td>
                                        <td style={{ fontWeight: 600, color: 'var(--primary-color)' }}>₹{slab.incentiveAmount}</td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {isModalOpen && (
                <div className="modal-overlay">
                    <div className="modal-content" style={{ maxWidth: '500px' }}>
                        <h2>Create Incentive Slab</h2>
                        <form className="settings-form single-column" onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label>Min Target Percentage *</label>
                                <input type="number" name="minTargetPercentage" step="0.01" value={formData.minTargetPercentage} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Max Target Percentage (Leave empty for no limit)</label>
                                <input type="number" name="maxTargetPercentage" step="0.01" value={formData.maxTargetPercentage} onChange={handleInputChange} />
                            </div>
                            <div className="form-group">
                                <label>Incentive Amount (₹) *</label>
                                <input type="number" name="incentiveAmount" step="0.01" value={formData.incentiveAmount} onChange={handleInputChange} required />
                            </div>
                            
                            <div className="form-actions">
                                <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary">Save Slab</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default IncentiveConfig;
