import React, { useState, useEffect } from 'react';
import { communicationApi } from '../../api/communicationApi';
import './Communication.css';

function ActivityFeed() {
    const [logs, setLogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        fetchLogs();
    }, []);

    const fetchLogs = async () => {
        try {
            setLoading(true);
            const response = await communicationApi.getAuditLogs(100);
            setLogs(response.data);
            setError(null);
        } catch (err) {
            console.error('Error fetching activity feed:', err);
            setError('Failed to load activity feed. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    const formatDate = (dateString) => {
        const date = new Date(dateString);
        return date.toLocaleString();
    };

    const parseDetails = (jsonString) => {
        if (!jsonString) return null;
        try {
            // Check if it's actual JSON
            if (jsonString.startsWith('{') || jsonString.startsWith('[')) {
                const parsed = JSON.parse(jsonString);
                return (
                    <pre style={{ margin: 0, whiteSpace: 'pre-wrap', wordBreak: 'break-word', fontSize: '12px' }}>
                        {JSON.stringify(parsed, null, 2)}
                    </pre>
                );
            }
            // Otherwise just return the string
            return <div style={{ fontSize: '13px' }}>{jsonString}</div>;
        } catch (e) {
            return <div style={{ fontSize: '13px' }}>{jsonString}</div>;
        }
    };

    if (loading) return <div className="communication-container">Loading activity feed...</div>;
    if (error) return <div className="communication-container"><div className="error-message">{error}</div></div>;

    return (
        <div className="communication-container">
            <div className="communication-header">
                <h1>System Activity Feed</h1>
                <button className="btn btn-secondary" onClick={fetchLogs}>Refresh</button>
            </div>
            
            <div className="communication-card">
                <h2>Recent Events</h2>
                
                {logs.length === 0 ? (
                    <p>No recent activity found.</p>
                ) : (
                    <div className="timeline">
                        {logs.map((log) => (
                            <div key={log.logId} className="timeline-item">
                                <div className="timeline-icon"></div>
                                <div className="timeline-header">
                                    <div>
                                        <span className="timeline-action">{log.action.replace(/_/g, ' ')}</span>
                                        <span className="timeline-entity"> • {log.entityName} ({log.entityId})</span>
                                    </div>
                                    <div className="timeline-time">{formatDate(log.timestamp)}</div>
                                </div>
                                
                                {(log.oldValue || log.newValue) && (
                                    <div className="timeline-details">
                                        {log.oldValue && (
                                            <div style={{ marginBottom: log.newValue ? '8px' : '0' }}>
                                                <strong>From:</strong> {parseDetails(log.oldValue)}
                                            </div>
                                        )}
                                        {log.newValue && (
                                            <div>
                                                <strong>To:</strong> {parseDetails(log.newValue)}
                                            </div>
                                        )}
                                    </div>
                                )}
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}

export default ActivityFeed;
