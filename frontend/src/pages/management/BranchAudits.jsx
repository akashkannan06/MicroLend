import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { getBranchAudits } from '../../api/auditApi';
import { useAuth } from '../../hooks/useAuth';
import { MdArrowBack, MdShield, MdCheckCircle, MdCancel, MdAdd, MdWarning } from 'react-icons/md';
import ConductAuditModal from './components/ConductAuditModal';

const BranchAudits = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const { user } = useAuth();
    
    const [audits, setAudits] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [isModalOpen, setIsModalOpen] = useState(false);

    const canConductAudit = ['ADMIN', 'COMPLIANCE'].includes(user?.role);

    const fetchAudits = async () => {
        try {
            setLoading(true);
            const data = await getBranchAudits(id);
            // Sort by auditDate descending
            data.sort((a, b) => new Date(b.auditDate) - new Date(a.auditDate));
            setAudits(data);
        } catch (err) {
            console.error("Error fetching branch audits", err);
            setError('Failed to fetch audit history.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchAudits();
    }, [id]);

    if (loading) return <div style={{ padding: '24px', textAlign: 'center' }}>Loading audit history...</div>;

    return (
        <div style={{ padding: '24px', maxWidth: '1200px', margin: '0 auto', animation: 'fadeIn 0.3s ease' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
                <div>
                    <button 
                        onClick={() => navigate('/management/branches')} 
                        style={{ display: 'flex', alignItems: 'center', gap: '8px', background: 'none', border: 'none', color: '#64748b', cursor: 'pointer', marginBottom: '12px' }}
                    >
                        <MdArrowBack size={20} /> Back to Branches
                    </button>
                    <h1 style={{ margin: 0, color: '#0f172a', display: 'flex', alignItems: 'center', gap: '12px' }}>
                        <MdShield color="#3b82f6" /> Branch Audit History
                    </h1>
                </div>

                {canConductAudit && (
                    <button 
                        className="btn-primary" 
                        onClick={() => setIsModalOpen(true)}
                        style={{ display: 'flex', alignItems: 'center', gap: '8px' }}
                    >
                        <MdAdd size={20} /> Conduct Audit
                    </button>
                )}
            </div>

            {error && <div className="error-banner" style={{ marginBottom: '24px' }}><MdWarning size={20} /><span>{error}</span></div>}

            {audits.length === 0 ? (
                <div style={{ textAlign: 'center', padding: '60px', background: 'white', borderRadius: '8px', border: '1px dashed #cbd5e1' }}>
                    <MdShield size={48} color="#cbd5e1" style={{ marginBottom: '16px' }} />
                    <h3 style={{ margin: '0 0 8px 0', color: '#475569' }}>No Audits Recorded</h3>
                    <p style={{ margin: 0, color: '#64748b' }}>This branch has not been audited yet.</p>
                </div>
            ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
                    {audits.map(audit => (
                        <div key={audit.auditId} style={{ background: 'white', borderRadius: '8px', border: '1px solid #e2e8f0', boxShadow: '0 2px 4px rgba(0,0,0,0.02)', overflow: 'hidden' }}>
                            <div style={{ padding: '20px', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', background: '#f8fafc' }}>
                                <div>
                                    <h3 style={{ margin: '0 0 4px 0', color: '#0f172a' }}>Audit Date: {new Date(audit.auditDate).toLocaleDateString()}</h3>
                                    <p style={{ margin: 0, fontSize: '0.9rem', color: '#64748b' }}>Audited by User ID: {audit.auditorId.split('-')[0]}...</p>
                                </div>
                                <div style={{ textAlign: 'right' }}>
                                    <span style={{ fontSize: '0.85rem', color: '#64748b', display: 'block', marginBottom: '4px' }}>Compliance Score</span>
                                    <span style={{ 
                                        fontSize: '1.5rem', 
                                        fontWeight: 'bold', 
                                        color: audit.complianceScore >= 80 ? '#10b981' : audit.complianceScore >= 50 ? '#f59e0b' : '#ef4444' 
                                    }}>
                                        {audit.complianceScore}%
                                    </span>
                                </div>
                            </div>
                            
                            <div style={{ padding: '20px' }}>
                                {audit.remarks && (
                                    <div style={{ marginBottom: '20px' }}>
                                        <h4 style={{ margin: '0 0 8px 0', color: '#334155' }}>Overall Remarks</h4>
                                        <p style={{ margin: 0, color: '#475569', fontSize: '0.95rem' }}>{audit.remarks}</p>
                                    </div>
                                )}

                                <h4 style={{ margin: '0 0 12px 0', color: '#334155' }}>Checklist Results</h4>
                                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '12px' }}>
                                    {audit.checklistItems.map(item => (
                                        <div key={item.itemId} style={{ display: 'flex', alignItems: 'flex-start', gap: '12px', padding: '12px', background: '#f1f5f9', borderRadius: '6px' }}>
                                            <div style={{ marginTop: '2px' }}>
                                                {item.isPassed ? <MdCheckCircle color="#10b981" size={20} /> : <MdCancel color="#ef4444" size={20} />}
                                            </div>
                                            <div>
                                                <div style={{ fontWeight: 600, color: '#0f172a', marginBottom: '2px' }}>{item.checkName}</div>
                                                {item.remarks && <div style={{ fontSize: '0.85rem', color: '#64748b' }}>{item.remarks}</div>}
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            <ConductAuditModal 
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                branchId={id}
                auditorId={user?.id}
                onSuccess={() => {
                    setIsModalOpen(false);
                    fetchAudits();
                }}
            />
        </div>
    );
};

export default BranchAudits;
