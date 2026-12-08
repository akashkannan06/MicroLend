import React, { useState, useEffect } from 'react';
import { useAuth } from '../../hooks/useAuth';
import { getAllVisitPlans, getOfficerVisitPlans } from '../../api/visitPlanApi';
import ManagerView from './components/ManagerView';
import OfficerView from './components/OfficerView';
import CreateVisitModal from './components/CreateVisitModal';
import { MdOutlineMap } from 'react-icons/md';
import './FieldOps.css';

const FieldOpsDashboard = () => {
    const { user } = useAuth();
    const [visitPlans, setVisitPlans] = useState([]);
    const [loading, setLoading] = useState(true);
    const [isCreateModalOpen, setIsCreateModalOpen] = useState(false);

    const isManager = user.role === 'ADMIN' || user.role === 'BRANCH_MANAGER';

    const fetchPlans = async () => {
        try {
            setLoading(true);
            let data;
            if (isManager) {
                data = await getAllVisitPlans();
            } else {
                data = await getOfficerVisitPlans(user.id);
            }
            setVisitPlans(data);
        } catch (error) {
            console.error("Failed to fetch visit plans", error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchPlans();
    }, []);

    if (loading && visitPlans.length === 0) {
        return <div className="loading-spinner">Loading Field Operations...</div>;
    }

    return (
        <div className="field-ops-dashboard">
            <div className="dashboard-header-premium">
                <div className="header-title">
                    <MdOutlineMap className="header-icon" />
                    <div>
                        <h1>Field Operations & Visit Planning</h1>
                        <p>Schedule, track, and manage field visits effectively.</p>
                    </div>
                </div>
            </div>

            {isManager ? (
                <ManagerView 
                    visitPlans={visitPlans} 
                    onRefresh={fetchPlans} 
                    onAssignNew={() => setIsCreateModalOpen(true)}
                />
            ) : (
                <OfficerView 
                    visitPlans={visitPlans} 
                    onRefresh={fetchPlans} 
                />
            )}

            {isCreateModalOpen && (
                <CreateVisitModal 
                    onClose={() => setIsCreateModalOpen(false)} 
                    onRefresh={fetchPlans} 
                />
            )}
        </div>
    );
};

export default FieldOpsDashboard;
