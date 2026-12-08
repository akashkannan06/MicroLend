import React from 'react';

const ClaimsBoard = ({ claims, onProcessClaim }) => {
    const statuses = ['SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'SETTLED', 'REJECTED'];

    const getClaimsByStatus = (status) => {
        return claims.filter(c => c.status === status);
    };

    return (
        <div className="claims-board-container">
            <h3>Claims Processing Board</h3>
            <div className="kanban-board">
                {statuses.map(status => (
                    <div key={status} className="kanban-column">
                        <div className={`kanban-column-header header-${status.toLowerCase()}`}>
                            <h4>{status.replace('_', ' ')}</h4>
                            <span className="count-badge">{getClaimsByStatus(status).length}</span>
                        </div>
                        <div className="kanban-column-body">
                            {getClaimsByStatus(status).map(claim => (
                                <div key={claim.claimId} className="kanban-card" onClick={() => onProcessClaim(claim)}>
                                    <div className="card-header">
                                        <span className="claim-id">ID: {claim.claimId.substring(0, 6)}</span>
                                        <span className="claim-amount">₹{claim.claimAmount.toLocaleString()}</span>
                                    </div>
                                    <div className="card-body">
                                        <p><strong>Loan:</strong> {claim.loanId.substring(0, 8)}...</p>
                                        <p><strong>Borrower:</strong> {claim.borrowerId.substring(0, 8)}...</p>
                                    </div>
                                    <div className="card-footer">
                                        <span className="date-label">DOD: {claim.deathDate}</span>
                                    </div>
                                </div>
                            ))}
                            {getClaimsByStatus(status).length === 0 && (
                                <div className="empty-column">No claims</div>
                            )}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default ClaimsBoard;
