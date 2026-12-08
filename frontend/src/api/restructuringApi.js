import api from './axios';

export const submitRestructuringRequest = async (data) => {
    // data: { loanId: UUID, hardshipReason: String, revisedTenureMonths: Integer }
    const response = await api.post('/restructuring', data);
    return response.data;
};

export const approveRestructuring = async (requestId) => {
    const response = await api.put(`/restructuring/${requestId}/approve`);
    return response.data;
};

export const rejectRestructuring = async (requestId) => {
    const response = await api.put(`/restructuring/${requestId}/reject`);
    return response.data;
};

export const getLoanRestructuringRequests = async (loanId) => {
    const response = await api.get(`/restructuring/loan/${loanId}`);
    return response.data;
};
