import React, { useState, useEffect } from 'react';
import { getAllUsers } from '../../../api/staffApi';
import { getBorrowers } from '../../../api/borrowerApi';
import { getGroups } from '../../../api/groupApi';
import { createVisitPlan } from '../../../api/visitPlanApi';

const CreateVisitModal = ({ onClose, onRefresh }) => {
    const [loading, setLoading] = useState(false);
    const [fetchingData, setFetchingData] = useState(true);
    
    const [officers, setOfficers] = useState([]);
    const [borrowers, setBorrowers] = useState([]);
    const [groups, setGroups] = useState([]);

    const [formData, setFormData] = useState({
        officerId: '',
        borrowerId: '',
        groupId: '',
        plannedDate: '',
        purpose: '',
        notes: ''
    });

    useEffect(() => {
        const fetchInitialData = async () => {
            try {
                // Fetch users (assuming role LOAN_OFFICER for visits)
                const usersResponse = await getAllUsers('LOAN_OFFICER');
                // Fetch borrowers
                const borrowersResponse = await getBorrowers('', 0, 100);
                // Fetch groups
                const groupsResponse = await getGroups(0, 100);

                setOfficers(usersResponse.content || usersResponse || []);
                setBorrowers(borrowersResponse.content || borrowersResponse || []);
                setGroups(groupsResponse.content || groupsResponse || []);
            } catch (error) {
                console.error("Failed to fetch form data", error);
                alert("Failed to load officers, borrowers, or groups.");
            } finally {
                setFetchingData(false);
            }
        };
        fetchInitialData();
    }, []);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value === "" ? null : value
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        
        if (!formData.officerId || !formData.plannedDate || !formData.purpose) {
            alert("Officer, Date, and Purpose are required");
            return;
        }

        try {
            setLoading(true);
            await createVisitPlan({
                officerId: formData.officerId,
                borrowerId: formData.borrowerId || null,
                groupId: formData.groupId || null,
                plannedDate: formData.plannedDate,
                purpose: formData.purpose,
                notes: formData.notes
            });
            onRefresh();
            onClose();
        } catch (error) {
            console.error("Failed to create visit plan", error);
            alert("Failed to create visit plan");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="modal-overlay">
            <div className="modal-content create-visit-modal">
                <div className="modal-header">
                    <h2>Assign New Visit Plan</h2>
                    <button className="close-btn" onClick={onClose}>&times;</button>
                </div>
                
                {fetchingData ? (
                    <div className="modal-body loading-state">
                        <p>Loading available data...</p>
                    </div>
                ) : (
                    <form onSubmit={handleSubmit} className="modal-form">
                        <div className="modal-body">
                            <div className="form-group">
                                <label>Assign To Officer *</label>
                                <select 
                                    name="officerId" 
                                    value={formData.officerId} 
                                    onChange={handleChange}
                                    required
                                >
                                    <option value="">-- Select Officer --</option>
                                    {officers.map(officer => (
                                        <option key={officer.id} value={officer.id}>
                                            {officer.name} ({officer.username})
                                        </option>
                                    ))}
                                </select>
                            </div>
                            
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Target Borrower (Optional)</label>
                                    <select 
                                        name="borrowerId" 
                                        value={formData.borrowerId || ''} 
                                        onChange={handleChange}
                                        disabled={!!formData.groupId} // disable if group is selected
                                    >
                                        <option value="">-- None --</option>
                                        {borrowers.map(b => (
                                            <option key={b.borrowerId} value={b.borrowerId}>
                                                {b.firstName} {b.lastName} - {b.mobileNumber}
                                            </option>
                                        ))}
                                    </select>
                                </div>
                                
                                <div className="form-group">
                                    <label>Target Group/JLG (Optional)</label>
                                    <select 
                                        name="groupId" 
                                        value={formData.groupId || ''} 
                                        onChange={handleChange}
                                        disabled={!!formData.borrowerId} // disable if borrower is selected
                                    >
                                        <option value="">-- None --</option>
                                        {groups.map(g => (
                                            <option key={g.groupId} value={g.groupId}>
                                                {g.groupName}
                                            </option>
                                        ))}
                                    </select>
                                </div>
                            </div>
                            
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Planned Date *</label>
                                    <input 
                                        type="date" 
                                        name="plannedDate" 
                                        value={formData.plannedDate} 
                                        onChange={handleChange}
                                        required
                                        min={new Date().toISOString().split('T')[0]}
                                    />
                                </div>
                                
                                <div className="form-group">
                                    <label>Purpose *</label>
                                    <select 
                                        name="purpose" 
                                        value={formData.purpose} 
                                        onChange={handleChange}
                                        required
                                    >
                                        <option value="">-- Select Purpose --</option>
                                        <option value="COLLECTION">Collection</option>
                                        <option value="KYC_VERIFICATION">KYC Verification</option>
                                        <option value="GROUP_MEETING">Group Meeting</option>
                                        <option value="AUDIT">Audit/Inspection</option>
                                        <option value="DELINQUENCY_FOLLOWUP">Delinquency Follow-up</option>
                                    </select>
                                </div>
                            </div>
                            
                            <div className="form-group">
                                <label>Notes (Optional)</label>
                                <textarea 
                                    name="notes" 
                                    value={formData.notes} 
                                    onChange={handleChange}
                                    rows="3"
                                    placeholder="Add any specific instructions or context for the officer..."
                                ></textarea>
                            </div>
                        </div>
                        
                        <div className="modal-footer">
                            <button type="button" className="btn-cancel" onClick={onClose}>Cancel</button>
                            <button type="submit" className="btn-primary" disabled={loading}>
                                {loading ? 'Assigning...' : 'Create Visit Plan'}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
};

export default CreateVisitModal;
