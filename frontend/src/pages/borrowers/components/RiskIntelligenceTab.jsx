import React, { useState } from 'react';
import { useAuth } from '../../../hooks/useAuth';
import { runCreditAssessment, checkEligibility, checkDuplicate, registerNominee } from '../../../api/borrowerApi';
import { MdSecurity, MdAssessment, MdOutlineFactCheck, MdFamilyRestroom, MdCheckCircle, MdError, MdWarning } from 'react-icons/md';

const RiskIntelligenceTab = ({ borrower }) => {
    const { user } = useAuth();
    const [assessment, setAssessment] = useState(null);
    const [eligibility, setEligibility] = useState(null);
    const [duplicateResult, setDuplicateResult] = useState(null);
    
    // Nominee state
    const [showNomineeForm, setShowNomineeForm] = useState(false);
    const [nomineeData, setNomineeData] = useState({ name: '', relationship: '', dateOfBirth: '', contactNumber: '' });
    const [registeredNominee, setRegisteredNominee] = useState(null);

    const [loading, setLoading] = useState({
        assessment: false,
        eligibility: false,
        duplicate: false,
        nominee: false
    });

    const isAuthorized = ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role);

    const handleRunAssessment = async () => {
        setLoading(prev => ({ ...prev, assessment: true }));
        try {
            const data = await runCreditAssessment(borrower.id || borrower.borrowerId);
            setAssessment(data);
        } catch (error) {
            console.error(error);
            alert('Failed to run credit assessment');
        } finally {
            setLoading(prev => ({ ...prev, assessment: false }));
        }
    };

    const handleCheckEligibility = async () => {
        setLoading(prev => ({ ...prev, eligibility: true }));
        try {
            // Asking for 50000 as a default requested amount for check, could be dynamic
            const data = await checkEligibility(borrower.id || borrower.borrowerId, 50000);
            setEligibility(data);
        } catch (error) {
            console.error(error);
            alert('Failed to check eligibility');
        } finally {
            setLoading(prev => ({ ...prev, eligibility: false }));
        }
    };

    const handleCheckDuplicate = async () => {
        setLoading(prev => ({ ...prev, duplicate: true }));
        try {
            const data = await checkDuplicate({
                aadhaar: borrower.brn, // Assuming BRN maps to Aadhaar or we can pass mobile
                mobile: borrower.mobile
            });
            setDuplicateResult(data);
        } catch (error) {
            console.error(error);
            // If duplicate check throws 409 Conflict, we could catch it and display
            if (error.response && error.response.status === 409) {
                setDuplicateResult({ status: 'Duplicate Detected', details: error.response.data.message });
            } else {
                alert('Failed to check duplicates');
            }
        } finally {
            setLoading(prev => ({ ...prev, duplicate: false }));
        }
    };

    const handleRegisterNominee = async (e) => {
        e.preventDefault();
        setLoading(prev => ({ ...prev, nominee: true }));
        try {
            const data = await registerNominee(borrower.id || borrower.borrowerId, nomineeData);
            setRegisteredNominee(data);
            setShowNomineeForm(false);
            alert('Nominee registered successfully!');
        } catch (error) {
            console.error(error);
            alert('Failed to register nominee');
        } finally {
            setLoading(prev => ({ ...prev, nominee: false }));
        }
    };

    const formatCurrency = (val) => {
        return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(val || 0);
    };

    return (
        <div style={{ padding: '24px', animation: 'fadeIn 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
            
            {/* Duplicate Identity Check */}
            <section style={{ background: '#f8fafc', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <h3 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px', color: '#1e293b' }}>
                        <MdOutlineFactCheck color="#6366f1" size={24} /> Duplicate Identity Verification
                    </h3>
                    {isAuthorized && (
                        <button 
                            className="primary-btn" 
                            onClick={handleCheckDuplicate} 
                            disabled={loading.duplicate}
                            style={{ background: '#6366f1', color: 'white', padding: '8px 16px', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                        >
                            {loading.duplicate ? 'Verifying...' : 'Run Check'}
                        </button>
                    )}
                </div>
                {duplicateResult && (
                    <div style={{ marginTop: '16px', padding: '12px', background: duplicateResult.status && duplicateResult.status.includes('No duplicate') ? '#dcfce7' : '#fee2e2', borderRadius: '4px', color: duplicateResult.status && duplicateResult.status.includes('No duplicate') ? '#166534' : '#991b1b', display: 'flex', alignItems: 'center', gap: '8px' }}>
                        {duplicateResult.status && duplicateResult.status.includes('No duplicate') ? <MdCheckCircle /> : <MdError />}
                        <strong>{duplicateResult.status}</strong>
                        {duplicateResult.details && <span> - {duplicateResult.details}</span>}
                    </div>
                )}
            </section>

            {/* Credit Bureau Assessment */}
            <section style={{ background: '#f8fafc', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <h3 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px', color: '#1e293b' }}>
                        <MdAssessment color="#3b82f6" size={24} /> Credit Bureau Assessment
                    </h3>
                    {isAuthorized && (
                        <button 
                            className="primary-btn" 
                            onClick={handleRunAssessment} 
                            disabled={loading.assessment}
                            style={{ background: '#3b82f6', color: 'white', padding: '8px 16px', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                        >
                            {loading.assessment ? 'Assessing...' : 'Run Assessment'}
                        </button>
                    )}
                </div>
                {assessment && (
                    <div style={{ marginTop: '16px', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                        <div style={{ background: 'white', padding: '12px', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                            <p style={{ margin: 0, color: '#64748b', fontSize: '0.85rem' }}>Credit Score</p>
                            <p style={{ margin: '4px 0 0 0', fontSize: '1.25rem', fontWeight: 'bold' }}>{assessment.creditScore || 'N/A'}</p>
                        </div>
                        <div style={{ background: 'white', padding: '12px', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                            <p style={{ margin: 0, color: '#64748b', fontSize: '0.85rem' }}>Existing Indebtedness</p>
                            <p style={{ margin: '4px 0 0 0', fontSize: '1.25rem', fontWeight: 'bold' }}>{formatCurrency(assessment.existingIndebtedness)}</p>
                        </div>
                        <div style={{ background: 'white', padding: '12px', borderRadius: '4px', border: '1px solid #e2e8f0', gridColumn: 'span 2', display: 'flex', alignItems: 'center', gap: '8px', color: assessment.eligible ? '#166534' : '#991b1b' }}>
                            {assessment.eligible ? <MdCheckCircle /> : <MdError />}
                            <span>{assessment.remarks || (assessment.eligible ? 'Eligible for lending' : 'Not eligible based on credit criteria')}</span>
                        </div>
                    </div>
                )}
            </section>

            {/* Eligibility Check */}
            <section style={{ background: '#f8fafc', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <h3 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px', color: '#1e293b' }}>
                        <MdSecurity color="#10b981" size={24} /> Eligibility & Indebtedness
                    </h3>
                    {isAuthorized && (
                        <button 
                            className="primary-btn" 
                            onClick={handleCheckEligibility} 
                            disabled={loading.eligibility}
                            style={{ background: '#10b981', color: 'white', padding: '8px 16px', border: 'none', borderRadius: '4px', cursor: 'pointer' }}
                        >
                            {loading.eligibility ? 'Checking...' : 'Check Eligibility'}
                        </button>
                    )}
                </div>
                {eligibility && (
                    <div style={{ marginTop: '16px', padding: '16px', background: 'white', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '12px', color: eligibility.isEligible ? '#10b981' : '#ef4444', fontWeight: 'bold' }}>
                            {eligibility.isEligible ? <MdCheckCircle /> : <MdError />}
                            {eligibility.isEligible ? 'Borrower is eligible for requested amount' : 'Borrower exceeds indebtedness limits'}
                        </div>
                        <p style={{ margin: '0 0 8px 0', fontSize: '0.9rem' }}><strong>Requested Amount:</strong> {formatCurrency(eligibility.requestedAmount)}</p>
                        <p style={{ margin: 0, fontSize: '0.9rem' }}><strong>Current Indebtedness:</strong> {formatCurrency(eligibility.currentIndebtedness)}</p>
                    </div>
                )}
            </section>

            {/* Nominee Management */}
            <section style={{ background: '#f8fafc', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <h3 style={{ margin: 0, display: 'flex', alignItems: 'center', gap: '8px', color: '#1e293b' }}>
                        <MdFamilyRestroom color="#f59e0b" size={24} /> Nominee Management
                    </h3>
                    {isAuthorized && !registeredNominee && !showNomineeForm && (
                        <button 
                            className="primary-btn" 
                            onClick={() => setShowNomineeForm(true)} 
                            style={{ background: 'transparent', color: '#f59e0b', border: '1px solid #f59e0b', padding: '8px 16px', borderRadius: '4px', cursor: 'pointer' }}
                        >
                            + Register Nominee
                        </button>
                    )}
                </div>

                {registeredNominee && (
                    <div style={{ marginTop: '16px', background: 'white', padding: '16px', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                        <p style={{ margin: '0 0 8px 0' }}><strong>Name:</strong> {registeredNominee.name}</p>
                        <p style={{ margin: '0 0 8px 0' }}><strong>Relationship:</strong> {registeredNominee.relationship}</p>
                        <p style={{ margin: '0 0 8px 0' }}><strong>Contact:</strong> {registeredNominee.contactNumber}</p>
                        <p style={{ margin: 0 }}><strong>Date of Birth:</strong> {new Date(registeredNominee.dateOfBirth).toLocaleDateString('en-IN')}</p>
                    </div>
                )}

                {showNomineeForm && (
                    <form onSubmit={handleRegisterNominee} style={{ marginTop: '16px', display: 'flex', flexDirection: 'column', gap: '12px', background: 'white', padding: '16px', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                            <div className="form-group">
                                <label style={{ display: 'block', marginBottom: '4px', fontSize: '0.85rem' }}>Name</label>
                                <input type="text" required value={nomineeData.name} onChange={e => setNomineeData({...nomineeData, name: e.target.value})} style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }} />
                            </div>
                            <div className="form-group">
                                <label style={{ display: 'block', marginBottom: '4px', fontSize: '0.85rem' }}>Relationship</label>
                                <input type="text" required value={nomineeData.relationship} onChange={e => setNomineeData({...nomineeData, relationship: e.target.value})} style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }} />
                            </div>
                            <div className="form-group">
                                <label style={{ display: 'block', marginBottom: '4px', fontSize: '0.85rem' }}>Date of Birth</label>
                                <input type="date" required value={nomineeData.dateOfBirth} onChange={e => setNomineeData({...nomineeData, dateOfBirth: e.target.value})} style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }} />
                            </div>
                            <div className="form-group">
                                <label style={{ display: 'block', marginBottom: '4px', fontSize: '0.85rem' }}>Contact Number</label>
                                <input type="text" required value={nomineeData.contactNumber} onChange={e => setNomineeData({...nomineeData, contactNumber: e.target.value})} style={{ width: '100%', padding: '8px', border: '1px solid #cbd5e1', borderRadius: '4px' }} />
                            </div>
                        </div>
                        <div style={{ display: 'flex', gap: '8px', marginTop: '8px' }}>
                            <button type="submit" disabled={loading.nominee} style={{ background: '#10b981', color: 'white', padding: '8px 16px', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
                                {loading.nominee ? 'Saving...' : 'Save Nominee'}
                            </button>
                            <button type="button" onClick={() => setShowNomineeForm(false)} style={{ background: '#e2e8f0', color: '#475569', padding: '8px 16px', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>
                                Cancel
                            </button>
                        </div>
                    </form>
                )}
            </section>
            
        </div>
    );
};

export default RiskIntelligenceTab;
