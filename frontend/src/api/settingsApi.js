import api from './axios';

export const settingsApi = {
    // Loan Products
    getLoanProducts: (params) => api.get('/loan-products', { params }),
    createLoanProduct: (data) => api.post('/loan-products', data),
    updateLoanProduct: (id, data) => api.put(`/loan-products/${id}`, data),
    activateLoanProduct: (id) => api.put(`/loan-products/${id}/activate`),
    deactivateLoanProduct: (id) => api.put(`/loan-products/${id}/deactivate`),

    // Incentives
    getIncentiveSlabs: () => api.get('/incentives/slabs'),
    createIncentiveSlab: (slabData) => {
        const payload = {
            minAchievementPercent: slabData.minTargetPercentage,
            maxAchievementPercent: slabData.maxTargetPercentage,
            incentiveAmount: slabData.incentiveAmount
        };
        return api.post('/incentives/slabs', payload);
    },

    // Branch Operations
    getBranchAudits: (branchId) => api.get(`/audits/${branchId}`),
    createBranchAudit: (branchId, auditorId, data) => api.post(`/audits/${branchId}?auditorId=${auditorId}`, data),
    getBranchExpenses: (branchId) => api.get(`/reports/operating-expenses/${branchId}`),
    recordBranchExpense: (branchId, data) => api.post(`/reports/operating-expenses/${branchId}`, data)
};
