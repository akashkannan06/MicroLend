import axios from 'axios';

const API_URL = 'http://localhost:8080/api/v1/insurance';
const LOAN_API_URL = 'http://localhost:8080/api/v1/loans';

const getAuthHeaders = () => {
    const token = localStorage.getItem('token');
    return {
        headers: {
            'Authorization': `Bearer ${token}`
        }
    };
};

const insuranceApi = {
    // Summary
    getSummaryReport: async () => {
        const response = await axios.get(`${API_URL}/reports/summary`, getAuthHeaders());
        return response.data;
    },

    // Global Lists
    getAllPolicies: async () => {
        const response = await axios.get(`${API_URL}/policies`, getAuthHeaders());
        return response.data;
    },
    
    getAllShgPolicies: async () => {
        const response = await axios.get(`${API_URL}/shg-policies`, getAuthHeaders());
        return response.data;
    },

    getAllClaims: async () => {
        const response = await axios.get(`${API_URL}/claims`, getAuthHeaders());
        return response.data;
    },

    // Specific Fetch
    getPolicyByLoanId: async (loanId) => {
        const response = await axios.get(`${LOAN_API_URL}/${loanId}/insurance`, getAuthHeaders());
        return response.data;
    },

    // Policy Actions
    renewPolicy: async (policyId, renewalRequest) => {
        const response = await axios.post(`${API_URL}/policies/${policyId}/renew`, renewalRequest, getAuthHeaders());
        return response.data;
    },

    createShgPolicy: async (policyRequest) => {
        const response = await axios.post(`${API_URL}/shg-policies`, policyRequest, getAuthHeaders());
        return response.data;
    },

    // Claim Actions
    initiateClaim: async (claimRequest) => {
        const response = await axios.post(`${API_URL}/claims`, claimRequest, getAuthHeaders());
        return response.data;
    },

    updateClaimStatus: async (claimId, statusRequest) => {
        const response = await axios.put(`${API_URL}/claims/${claimId}/status`, statusRequest, getAuthHeaders());
        return response.data;
    },

    settleClaim: async (claimId, settlementRequest) => {
        const response = await axios.post(`${API_URL}/claims/${claimId}/settle`, settlementRequest, getAuthHeaders());
        return response.data;
    }
};

export default insuranceApi;
