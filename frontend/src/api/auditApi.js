import api from './axios';

export const createBranchAudit = async (branchId, auditorId, data) => {
    // data: { remarks: String, checklistItems: [{ checkName, isPassed, remarks }] }
    const response = await api.post(`/audits/${branchId}?auditorId=${auditorId}`, data);
    return response.data;
};

export const getBranchAudits = async (branchId) => {
    const response = await api.get(`/audits/${branchId}`);
    return response.data;
};
