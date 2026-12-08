import api from './axios';

export const calculateIncentives = async (month, year) => {
    const response = await api.post(`/incentives/calculate?month=${month}&year=${year}`);
    return response.data;
};

export const getOfficerIncentives = async (officerId) => {
    const response = await api.get(`/incentives/${officerId}`);
    return response.data;
};
