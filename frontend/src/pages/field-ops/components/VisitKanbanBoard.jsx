import React from 'react';
import { updateVisitPlanStatus } from '../../../api/visitPlanApi';

const VisitKanbanBoard = ({ visitPlans, onRefresh, isManager }) => {
    const statuses = ['SCHEDULED', 'COMPLETED', 'CANCELLED', 'MISSED'];

    const handleStatusUpdate = async (plan, newStatus) => {
        if (!window.confirm(`Mark this visit as ${newStatus}?`)) return;
        
        try {
            await updateVisitPlanStatus(plan.planId, newStatus);
            onRefresh();
        } catch (error) {
            console.error("Failed to update status", error);
            alert("Failed to update status");
        }
    };

    const getPlansByStatus = (status) => {
        return visitPlans.filter(p => p.status === status);
    };

    return (
        <div className="kanban-board-container">
            <div className="kanban-board">
                {statuses.map(status => (
                    <div key={status} className="kanban-column">
                        <div className={`kanban-column-header header-${status.toLowerCase()}`}>
                            <h4>{status}</h4>
                            <span className="count-badge">{getPlansByStatus(status).length}</span>
                        </div>
                        
                        <div className="kanban-column-body">
                            {getPlansByStatus(status).map(plan => (
                                <div key={plan.planId} className="kanban-card visit-card">
                                    <div className="card-header">
                                        <span className="visit-date">{plan.plannedDate}</span>
                                        <span className={`purpose-badge purpose-${plan.purpose.toLowerCase()}`}>
                                            {plan.purpose.replace('_', ' ')}
                                        </span>
                                    </div>
                                    
                                    <div className="card-body">
                                        {isManager && (
                                            <p className="detail-line"><strong>Officer ID:</strong> {plan.officerId.substring(0, 8)}</p>
                                        )}
                                        {plan.borrowerId && (
                                            <p className="detail-line"><strong>Borrower ID:</strong> {plan.borrowerId.substring(0, 8)}</p>
                                        )}
                                        {plan.groupId && (
                                            <p className="detail-line"><strong>Group ID:</strong> {plan.groupId.substring(0, 8)}</p>
                                        )}
                                        {plan.notes && (
                                            <p className="visit-notes">"{plan.notes}"</p>
                                        )}
                                    </div>
                                    
                                    <div className="card-actions">
                                        {status === 'SCHEDULED' && !isManager && (
                                            <>
                                                <button 
                                                    className="btn-sm btn-success"
                                                    onClick={() => handleStatusUpdate(plan, 'COMPLETED')}
                                                >
                                                    Complete
                                                </button>
                                                <button 
                                                    className="btn-sm btn-danger"
                                                    onClick={() => handleStatusUpdate(plan, 'MISSED')}
                                                >
                                                    Missed
                                                </button>
                                            </>
                                        )}
                                        {status === 'SCHEDULED' && isManager && (
                                             <button 
                                                className="btn-sm btn-danger"
                                                onClick={() => handleStatusUpdate(plan, 'CANCELLED')}
                                            >
                                                Cancel
                                            </button>
                                        )}
                                    </div>
                                </div>
                            ))}
                            
                            {getPlansByStatus(status).length === 0 && (
                                <div className="empty-column">No visits</div>
                            )}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default VisitKanbanBoard;
