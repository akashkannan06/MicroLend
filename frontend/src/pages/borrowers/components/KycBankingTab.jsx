import React, { useState, useEffect } from 'react';
import { useAuth } from '../../../hooks/useAuth';
import { getKycStatus } from '../../../api/kycApi';
import { getBorrowerBankAccounts, verifyBankAccount } from '../../../api/bankAccountApi';
import KycVerificationModal from './KycVerificationModal';
import AddBankAccountModal from './AddBankAccountModal';
import { MdVerifiedUser, MdAccountBalance, MdAdd, MdErrorOutline } from 'react-icons/md';

const KycBankingTab = ({ borrower }) => {
    const { user } = useAuth();
    const [kycStatus, setKycStatus] = useState(borrower.kycStatus);
    const [bankAccounts, setBankAccounts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showKycModal, setShowKycModal] = useState(false);
    const [showBankModal, setShowBankModal] = useState(false);
    const [verifyingBankId, setVerifyingBankId] = useState(null);

    const isStaff = ['LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN'].includes(user?.role);
    const canVerifyBank = ['LOAN_OFFICER', 'BRANCH_MANAGER'].includes(user?.role);

    const fetchData = async () => {
        setLoading(true);
        try {
            const kycData = await getKycStatus(borrower.id || borrower.borrowerId);
            setKycStatus(kycData.kycStatus);

            const accountsData = await getBorrowerBankAccounts(borrower.id || borrower.borrowerId);
            setBankAccounts(accountsData);
        } catch (error) {
            console.error("Error fetching KYC/Banking data", error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (borrower) {
            fetchData();
        }
    }, [borrower]);

    const handleVerifyBank = async (bankAccountId) => {
        if (!window.confirm("Initiate Penny Drop Verification? This will deposit ₹1 to verify the account holder name.")) return;
        
        try {
            setVerifyingBankId(bankAccountId);
            await verifyBankAccount(bankAccountId);
            await fetchData(); // Refresh data
        } catch (error) {
            console.error("Bank Verification Error", error);
            alert("Bank Verification Failed");
        } finally {
            setVerifyingBankId(null);
        }
    };

    if (loading) {
        return <div style={{ padding: '24px' }}>Loading KYC & Banking Data...</div>;
    }

    return (
        <div className="kyc-banking-tab" style={{ padding: '24px', animation: 'fadeIn 0.3s ease' }}>
            
            {/* KYC Section */}
            <section className="kyc-section" style={{ marginBottom: '32px' }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px' }}>
                    <h3 style={{ display: 'flex', alignItems: 'center', gap: '8px', margin: 0, color: '#1e293b' }}>
                        <MdVerifiedUser size={24} color="#3b82f6" /> 
                        KYC Status
                    </h3>
                    
                    {isStaff && kycStatus !== 'VERIFIED' && (
                        <button 
                            className="primary-btn" 
                            onClick={() => setShowKycModal(true)}
                            style={{ padding: '8px 16px', background: '#3b82f6', color: 'white', border: 'none', borderRadius: '6px', cursor: 'pointer', fontWeight: 600 }}
                        >
                            Initiate Verification
                        </button>
                    )}
                </div>

                <div className="status-card" style={{ background: '#f8fafc', padding: '20px', borderRadius: '8px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '16px' }}>
                    <div style={{ flex: 1 }}>
                        <span style={{ fontSize: '0.9rem', color: '#64748b', display: 'block', marginBottom: '4px' }}>Current Status</span>
                        <span style={{ 
                            fontWeight: 'bold', 
                            fontSize: '1.2rem',
                            color: kycStatus === 'VERIFIED' ? '#10b981' : kycStatus === 'REJECTED' ? '#ef4444' : '#f59e0b'
                        }}>
                            {kycStatus}
                        </span>
                        {kycStatus === 'REJECTED' && borrower.kycRejectionReason && (
                            <p style={{ marginTop: '8px', color: '#ef4444', fontSize: '0.85rem' }}>
                                <MdErrorOutline style={{ verticalAlign: 'middle', marginRight: '4px' }} />
                                {borrower.kycRejectionReason}
                            </p>
                        )}
                    </div>
                </div>
            </section>

            <hr style={{ border: 'none', borderTop: '1px solid #e2e8f0', margin: '32px 0' }} />

            {/* Bank Accounts Section */}
            <section className="banking-section">
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px' }}>
                    <h3 style={{ display: 'flex', alignItems: 'center', gap: '8px', margin: 0, color: '#1e293b' }}>
                        <MdAccountBalance size={24} color="#3b82f6" /> 
                        Bank Accounts
                    </h3>
                    
                    <button 
                        className="secondary-btn" 
                        onClick={() => setShowBankModal(true)}
                        style={{ display: 'flex', alignItems: 'center', gap: '4px', padding: '8px 16px', background: 'transparent', color: '#3b82f6', border: '1px solid #3b82f6', borderRadius: '6px', cursor: 'pointer', fontWeight: 600 }}
                    >
                        <MdAdd /> Add Account
                    </button>
                </div>

                {bankAccounts.length === 0 ? (
                    <div className="empty-state" style={{ textAlign: 'center', padding: '40px', background: '#f8fafc', borderRadius: '8px', border: '1px dashed #cbd5e1' }}>
                        <p style={{ color: '#64748b' }}>No bank accounts found for this borrower.</p>
                    </div>
                ) : (
                    <div className="bank-accounts-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
                        {bankAccounts.map(account => (
                            <div key={account.bankAccountId} className="bank-card" style={{ background: 'white', padding: '16px', borderRadius: '8px', border: '1px solid #e2e8f0', boxShadow: '0 1px 3px rgba(0,0,0,0.05)' }}>
                                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                                    <div>
                                        <h4 style={{ margin: '0 0 4px 0', color: '#0f172a' }}>{account.bankName}</h4>
                                        <p style={{ margin: 0, fontSize: '0.85rem', color: '#64748b', fontFamily: 'monospace' }}>{account.accountNumber}</p>
                                    </div>
                                    <span style={{ 
                                        padding: '4px 8px', 
                                        borderRadius: '12px', 
                                        fontSize: '0.7rem', 
                                        fontWeight: 'bold',
                                        background: account.verificationStatus === 'VERIFIED' ? '#dcfce7' : account.verificationStatus === 'FAILED' ? '#fee2e2' : '#fef3c7',
                                        color: account.verificationStatus === 'VERIFIED' ? '#166534' : account.verificationStatus === 'FAILED' ? '#991b1b' : '#92400e'
                                    }}>
                                        {account.verificationStatus}
                                    </span>
                                </div>
                                
                                <div style={{ fontSize: '0.85rem', color: '#475569', marginBottom: '16px' }}>
                                    <p style={{ margin: '0 0 4px 0' }}><strong>IFSC:</strong> {account.ifscCode}</p>
                                    <p style={{ margin: '0 0 4px 0' }}><strong>Holder:</strong> {account.accountHolderName}</p>
                                    {account.pennyDropRef && (
                                        <p style={{ margin: '0 0 4px 0' }}><strong>Ref:</strong> {account.pennyDropRef}</p>
                                    )}
                                </div>

                                {account.verificationStatus === 'PENDING' && canVerifyBank && (
                                    <button 
                                        onClick={() => handleVerifyBank(account.bankAccountId)}
                                        disabled={verifyingBankId === account.bankAccountId}
                                        style={{ width: '100%', padding: '8px', background: '#f1f5f9', border: '1px solid #cbd5e1', borderRadius: '4px', cursor: 'pointer', fontWeight: 500, color: '#334155' }}
                                    >
                                        {verifyingBankId === account.bankAccountId ? 'Verifying...' : 'Verify via Penny Drop'}
                                    </button>
                                )}
                            </div>
                        ))}
                    </div>
                )}
            </section>

            {/* Modals */}
            {showKycModal && (
                <KycVerificationModal 
                    borrowerId={borrower.id || borrower.borrowerId}
                    onClose={() => setShowKycModal(false)}
                    onSuccess={() => {
                        setShowKycModal(false);
                        fetchData();
                    }}
                />
            )}

            {showBankModal && (
                <AddBankAccountModal 
                    borrowerId={borrower.id || borrower.borrowerId}
                    onClose={() => setShowBankModal(false)}
                    onSuccess={() => {
                        setShowBankModal(false);
                        fetchData();
                    }}
                />
            )}
        </div>
    );
};

export default KycBankingTab;
