import React, { useState } from 'react';

const ShgPoliciesList = ({ policies, onCreateNew }) => {
    const [searchTerm, setSearchTerm] = useState('');

    const filteredPolicies = policies.filter(policy => 
        policy.masterPolicyNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        policy.providerName.toLowerCase().includes(searchTerm.toLowerCase())
    );

    const getStatusClass = (status) => {
        switch(status) {
            case 'ACTIVE': return 'status-active';
            case 'EXPIRED': return 'status-expired';
            default: return '';
        }
    };

    return (
        <div className="policies-list-container">
            <div className="list-header">
                <h3>SHG Master Policies</h3>
                <div className="header-actions">
                    <input 
                        type="text" 
                        placeholder="Search Provider or Master #" 
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                        className="search-input"
                    />
                    <button className="primary-btn" onClick={onCreateNew}>+ Create SHG Policy</button>
                </div>
            </div>
            
            <div className="table-responsive">
                <table className="data-table">
                    <thead>
                        <tr>
                            <th>Master Policy #</th>
                            <th>Group ID</th>
                            <th>Provider</th>
                            <th>Coverage/Member</th>
                            <th>Total Premium</th>
                            <th>Start Date</th>
                            <th>End Date</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        {filteredPolicies.map(policy => (
                            <tr key={policy.policyId}>
                                <td>{policy.masterPolicyNumber}</td>
                                <td>{policy.groupId.substring(0, 8)}...</td>
                                <td>{policy.providerName}</td>
                                <td>₹{policy.coveragePerMember.toLocaleString()}</td>
                                <td>₹{policy.totalPremium.toLocaleString()}</td>
                                <td>{policy.startDate}</td>
                                <td>{policy.endDate}</td>
                                <td>
                                    <span className={`status-badge ${getStatusClass(policy.status)}`}>
                                        {policy.status}
                                    </span>
                                </td>
                            </tr>
                        ))}
                        {filteredPolicies.length === 0 && (
                            <tr>
                                <td colSpan="8" className="empty-state">No SHG policies found</td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default ShgPoliciesList;
