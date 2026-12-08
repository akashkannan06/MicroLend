import React, { useState, useEffect } from 'react';
import { settingsApi } from '../../api/settingsApi';
import './Settings.css';

function LoanProducts() {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    
    // Form state
    const [formData, setFormData] = useState({
        productCode: '',
        productName: '',
        description: '',
        minAmount: '',
        maxAmount: '',
        interestRate: '',
        interestMethod: 'FLAT_RATE',
        tenureMonthsOptions: '',
        repaymentFrequency: 'MONTHLY',
        processingFeePct: '',
        insurancePremiumPct: '',
        cycleNumber: 1,
        minCibilScore: 600,
        minMembershipMonths: 0,
        maxDpd: 0
    });

    useEffect(() => {
        fetchProducts();
    }, []);

    const fetchProducts = async () => {
        try {
            setLoading(true);
            const response = await settingsApi.getLoanProducts({ size: 100 });
            setProducts(response.data.content || []);
            setError(null);
        } catch (err) {
            console.error('Error fetching loan products:', err);
            setError('Failed to load products. Please try again.');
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
            const payload = {
                ...formData,
                tenureMonthsOptions: formData.tenureMonthsOptions.split(',').map(s => parseInt(s.trim()))
            };
            
            await settingsApi.createLoanProduct(payload);
            setIsModalOpen(false);
            setFormData({
                productCode: '', productName: '', description: '', minAmount: '', maxAmount: '',
                interestRate: '', interestMethod: 'FLAT_RATE', tenureMonthsOptions: '',
                repaymentFrequency: 'MONTHLY', processingFeePct: '', insurancePremiumPct: '',
                cycleNumber: 1, minCibilScore: 600, minMembershipMonths: 0, maxDpd: 0
            });
            fetchProducts();
        } catch (err) {
            console.error('Error creating product:', err);
            alert('Failed to create product. Please check your inputs.');
        }
    };

    const handleToggleStatus = async (productId, currentStatus) => {
        try {
            if (currentStatus) {
                await settingsApi.deactivateLoanProduct(productId);
            } else {
                await settingsApi.activateLoanProduct(productId);
            }
            fetchProducts();
        } catch (err) {
            console.error('Error toggling product status:', err);
            alert('Failed to update product status.');
        }
    };

    if (loading) return <div className="settings-container">Loading products...</div>;

    return (
        <div className="settings-container">
            <div className="settings-header">
                <h1>Loan Products Configuration</h1>
                <button className="btn btn-primary" onClick={() => setIsModalOpen(true)}>+ New Product</button>
            </div>
            
            {error && <div className="alert alert-danger">{error}</div>}

            <div className="settings-card">
                <h2>Configured Products</h2>
                {products.length === 0 ? (
                    <p>No loan products found.</p>
                ) : (
                    <div style={{ overflowX: 'auto' }}>
                        <table className="settings-table">
                            <thead>
                                <tr>
                                    <th>Code</th>
                                    <th>Name</th>
                                    <th>Amount Bounds</th>
                                    <th>Interest</th>
                                    <th>Tenures</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {products.map(prod => (
                                    <tr key={prod.productId}>
                                        <td style={{ fontWeight: 600 }}>{prod.productCode}</td>
                                        <td>{prod.productName}</td>
                                        <td>₹{prod.minAmount} - ₹{prod.maxAmount}</td>
                                        <td>{prod.interestRate}% ({prod.interestMethod})</td>
                                        <td>{prod.tenureMonthsOptions?.join(', ')} mos</td>
                                        <td>
                                            <span className={`status-badge ${prod.active ? 'status-active' : 'status-inactive'}`}>
                                                {prod.active ? 'ACTIVE' : 'INACTIVE'}
                                            </span>
                                        </td>
                                        <td>
                                            <button 
                                                className={`action-btn ${prod.active ? 'danger' : ''}`}
                                                onClick={() => handleToggleStatus(prod.productId, prod.active)}
                                            >
                                                {prod.active ? 'Deactivate' : 'Activate'}
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>

            {isModalOpen && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <h2>Create Loan Product</h2>
                        <form className="settings-form" onSubmit={handleSubmit}>
                            <div className="form-group">
                                <label>Product Code *</label>
                                <input type="text" name="productCode" value={formData.productCode} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Product Name *</label>
                                <input type="text" name="productName" value={formData.productName} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Min Amount *</label>
                                <input type="number" name="minAmount" step="0.01" value={formData.minAmount} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Max Amount *</label>
                                <input type="number" name="maxAmount" step="0.01" value={formData.maxAmount} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Interest Rate (%) *</label>
                                <input type="number" name="interestRate" step="0.01" value={formData.interestRate} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Interest Method *</label>
                                <select name="interestMethod" value={formData.interestMethod} onChange={handleInputChange}>
                                    <option value="FLAT_RATE">Flat Rate</option>
                                    <option value="REDUCING_BALANCE">Reducing Balance</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Tenure Options (comma separated months) *</label>
                                <input type="text" name="tenureMonthsOptions" placeholder="e.g. 6, 12, 18, 24" value={formData.tenureMonthsOptions} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Repayment Frequency *</label>
                                <select name="repaymentFrequency" value={formData.repaymentFrequency} onChange={handleInputChange}>
                                    <option value="WEEKLY">Weekly</option>
                                    <option value="BIWEEKLY">Biweekly</option>
                                    <option value="MONTHLY">Monthly</option>
                                </select>
                            </div>
                            <div className="form-group">
                                <label>Processing Fee (%) *</label>
                                <input type="number" name="processingFeePct" step="0.01" value={formData.processingFeePct} onChange={handleInputChange} required />
                            </div>
                            <div className="form-group">
                                <label>Insurance Premium (%) *</label>
                                <input type="number" name="insurancePremiumPct" step="0.01" value={formData.insurancePremiumPct} onChange={handleInputChange} required />
                            </div>
                            
                            <div className="form-actions">
                                <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>Cancel</button>
                                <button type="submit" className="btn btn-primary">Create Product</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default LoanProducts;
