import React, { useState, useEffect } from 'react';
import { communicationApi } from '../../api/communicationApi';
import './Communication.css';

function LegalNotices() {
    const [notices, setNotices] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchNotices();
    }, []);

    const fetchNotices = async () => {
        try {
            setLoading(true);
            const response = await communicationApi.getLegalNotices();
            setNotices(response.data);
            setError(null);
        } catch (err) {
            console.error('Error fetching legal notices:', err);
            setError('Failed to load legal notices. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    const getStatusClass = (status) => {
        if (status === 'APPROVED') return 'status-approved';
        if (status === 'REJECTED') return 'status-rejected';
        return 'status-generated';
    };

    if (loading) return <div className="communication-container">Loading legal notices...</div>;
    if (error) return <div className="communication-container"><div className="error-message">{error}</div></div>;

    return (
        <div className="communication-container">
            <div className="communication-header">
                <h1>Legal Notices Dashboard</h1>
                <button className="btn btn-secondary" onClick={fetchNotices}>Refresh</button>
            </div>
            
            <div className="communication-card" style={{ overflowX: 'auto' }}>
                <h2>Generated Notices</h2>
                
                {notices.length === 0 ? (
                    <p>No legal notices found.</p>
                ) : (
                    <table className="legal-table">
                        <thead>
                            <tr>
                                <th>Notice ID</th>
                                <th>Loan Number</th>
                                <th>Generated Date</th>
                                <th>Status</th>
                                <th>Approval Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            {notices.map((notice) => (
                                <tr key={notice.noticeId}>
                                    <td>
                                        <span style={{ fontFamily: 'monospace', fontSize: '12px', color: 'var(--text-muted)' }}>
                                            {notice.noticeId}
                                        </span>
                                    </td>
                                    <td style={{ fontWeight: 500 }}>
                                        {notice.loan ? notice.loan.loanNumber : 'N/A'}
                                    </td>
                                    <td>{notice.generatedDate}</td>
                                    <td>
                                        <span className="status-badge status-generated">
                                            {notice.status}
                                        </span>
                                    </td>
                                    <td>
                                        <span className={`status-badge ${getStatusClass(notice.approvalStatus)}`}>
                                            {notice.approvalStatus}
                                        </span>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
}

export default LegalNotices;
