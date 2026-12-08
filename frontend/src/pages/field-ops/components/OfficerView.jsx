import React from 'react';
import VisitKanbanBoard from './VisitKanbanBoard';

const OfficerView = ({ visitPlans, onRefresh }) => {
    return (
        <div className="officer-view">
            <div className="view-header">
                <h2>My Visit Plans</h2>
            </div>
            <p className="subtitle">Manage your scheduled field visits and update statuses here.</p>
            
            <VisitKanbanBoard 
                visitPlans={visitPlans} 
                onRefresh={onRefresh} 
                isManager={false} 
            />
        </div>
    );
};

export default OfficerView;
