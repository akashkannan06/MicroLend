import api from './axios';

export const verifyKyc = async (data) => {
    // data: { borrowerId: UUID, otp: String }
    const response = await api.post('/kyc/verify', data);
    return response.data;
};

export const getKycStatus = async (borrowerId) => {
    const response = await api.get(`/kyc/${borrowerId}/status`);
    return response.data;
};
