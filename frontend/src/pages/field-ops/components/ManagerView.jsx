import React from 'react';
import VisitKanbanBoard from './VisitKanbanBoard';

const ManagerView = ({ visitPlans, onRefresh, onAssignNew }) => {
    return (
        <div className="manager-view">
            <div className="view-header">
                <h2>Branch Operations Overview</h2>
                <button className="primary-btn" onClick={onAssignNew}>
                    + Assign New Visit
                </button>
            </div>
            <p className="subtitle">Overview of all scheduled visits for officers in your branch.</p>
            
            <VisitKanbanBoard 
                visitPlans={visitPlans} 
                onRefresh={onRefresh} 
                isManager={true} 
            />
        </div>
    );
};

export default ManagerView;
