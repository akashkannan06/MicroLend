import React, { useState } from 'react';

const PoliciesList = ({ policies, onRenew }) => {
    const [searchTerm, setSearchTerm] = useState('');

    const filteredPolicies = policies.filter(policy => 
        policy.certificateNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
        policy.loanId.toLowerCase().includes(searchTerm.toLowerCase())
    );

    const getStatusClass = (status) => {
        switch(status) {
            case 'ACTIVE': return 'status-active';
            case 'EXPIRED': return 'status-expired';
            case 'CLAIMED': return 'status-claimed';
            case 'RENEWED': return 'status-renewed';
            default: return '';
        }
    };

    return (
        <div className="policies-list-container">
            <div className="list-header">
                <h3>Individual Loan Policies</h3>
                <input 
                    type="text" 
                    placeholder="Search by Certificate # or Loan ID" 
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="search-input"
                />
            </div>
            
            <div className="table-responsive">
                <table className="data-table">
                    <thead>
                        <tr>
                            <th>Certificate #</th>
                            <th>Loan ID</th>
                            <th>Coverage Amount</th>
                            <th>Premium (inc. GST)</th>
                            <th>Start Date</th>
                            <th>End Date</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        {filteredPolicies.map(policy => (
                            <tr key={policy.policyId}>
                                <td>{policy.certificateNumber}</td>
                                <td>{policy.loanId.substring(0, 8)}...</td>
                                <td>₹{policy.coverageAmount.toLocaleString()}</td>
                                <td>₹{(policy.premiumAmount + policy.gstAmount).toLocaleString()}</td>
                                <td>{policy.startDate}</td>
                                <td>{policy.endDate}</td>
                                <td>
                                    <span className={`status-badge ${getStatusClass(policy.status)}`}>
                                        {policy.status}
                                    </span>
                                </td>
                                <td>
                                    {(policy.status === 'ACTIVE' || policy.status === 'EXPIRED') && (
                                        <button className="action-btn" onClick={() => onRenew(policy)}>
                                            Renew
                                        </button>
                                    )}
                                </td>
                            </tr>
                        ))}
                        {filteredPolicies.length === 0 && (
                            <tr>
                                <td colSpan="8" className="empty-state">No policies found</td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default PoliciesList;
