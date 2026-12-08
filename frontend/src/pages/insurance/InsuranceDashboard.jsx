import React, { useState, useEffect } from 'react';
import insuranceApi from '../../api/insuranceApi';
import PoliciesList from './components/PoliciesList';
import ShgPoliciesList from './components/ShgPoliciesList';
import ClaimsBoard from './components/ClaimsBoard';
import ClaimProcessingModal from './components/ClaimProcessingModal';
import './Insurance.css';
import { MdSecurity, MdGroups, MdOutlineHealthAndSafety } from 'react-icons/md';

const InsuranceDashboard = () => {
    const [activeTab, setActiveTab] = useState('policies');
    const [summary, setSummary] = useState(null);
    const [policies, setPolicies] = useState([]);
    const [shgPolicies, setShgPolicies] = useState([]);
    const [claims, setClaims] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedClaim, setSelectedClaim] = useState(null);

    const fetchData = async () => {
        try {
            setLoading(true);
            const [sumData, polData, shgData, claimsData] = await Promise.all([
                insuranceApi.getSummaryReport(),
                insuranceApi.getAllPolicies(),
                insuranceApi.getAllShgPolicies(),
                insuranceApi.getAllClaims()
            ]);
            setSummary(sumData);
            setPolicies(polData);
            setShgPolicies(shgData);
            setClaims(claimsData);
        } catch (error) {
            console.error('Failed to fetch insurance data', error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchData();
    }, []);

    const handleRenewPolicy = async (policy) => {
        // Implement renewal logic/modal here
        alert(`Renewing policy: ${policy.certificateNumber}`);
    };

    const handleCreateShgPolicy = () => {
        // Implement SHG Policy creation modal here
        alert('Open Create SHG Policy Modal');
    };

    if (loading && !summary) {
        return <div className="loading-spinner">Loading Insurance Dashboard...</div>;
    }

    return (
        <div className="insurance-dashboard">
            <div className="dashboard-header-premium">
                <div className="header-title">
                    <MdSecurity className="header-icon" />
                    <div>
                        <h1>Insurance Management</h1>
                        <p>Manage individual policies, SHG master policies, and process claims.</p>
                    </div>
                </div>
            </div>

            {summary && (
                <div className="stats-grid">
                    <div className="stat-card">
                        <h3>Total Coverage</h3>
                        <p className="stat-value highlight">₹{summary.totalCoverage?.toLocaleString() || 0}</p>
                    </div>
                    <div className="stat-card">
                        <h3>Premium Collected</h3>
                        <p className="stat-value success">₹{summary.totalPremiumCollected?.toLocaleString() || 0}</p>
                    </div>
                    <div className="stat-card">
                        <h3>Pending Claims</h3>
                        <p className="stat-value warning">{summary.pendingClaimsCount || 0}</p>
                    </div>
                    <div className="stat-card">
                        <h3>Settled Claims</h3>
                        <p className="stat-value">{summary.settledClaimsCount || 0}</p>
                    </div>
                </div>
            )}

            <div className="dashboard-tabs">
                <button 
                    className={`tab-btn ${activeTab === 'policies' ? 'active' : ''}`}
                    onClick={() => setActiveTab('policies')}
                >
                    <MdOutlineHealthAndSafety /> Individual Policies
                </button>
                <button 
                    className={`tab-btn ${activeTab === 'shg' ? 'active' : ''}`}
                    onClick={() => setActiveTab('shg')}
                >
                    <MdGroups /> SHG Policies
                </button>
                <button 
                    className={`tab-btn ${activeTab === 'claims' ? 'active' : ''}`}
                    onClick={() => setActiveTab('claims')}
                >
                    <MdSecurity /> Claims Board
                </button>
            </div>

            <div className="tab-content">
                {activeTab === 'policies' && (
                    <PoliciesList policies={policies} onRenew={handleRenewPolicy} />
                )}
                {activeTab === 'shg' && (
                    <ShgPoliciesList policies={shgPolicies} onCreateNew={handleCreateShgPolicy} />
                )}
                {activeTab === 'claims' && (
                    <ClaimsBoard claims={claims} onProcessClaim={setSelectedClaim} />
                )}
            </div>

            {selectedClaim && (
                <ClaimProcessingModal 
                    claim={selectedClaim} 
                    onClose={() => setSelectedClaim(null)} 
                    onRefresh={fetchData} 
                />
            )}
        </div>
    );
};

export default InsuranceDashboard;
