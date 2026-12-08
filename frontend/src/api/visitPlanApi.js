import api from './axios';

export const getAllVisitPlans = async () => {
    const response = await api.get('/visit-plans');
    return response.data;
};

export const getOfficerVisitPlans = async (officerId) => {
    const response = await api.get(`/visit-plans/${officerId}`);
    return response.data;
};

export const createVisitPlan = async (data) => {
    const response = await api.post('/visit-plans', data);
    return response.data;
};

export const updateVisitPlanStatus = async (planId, status) => {
    const response = await api.put(`/visit-plans/${planId}/status`, null, {
        params: { status }
    });
    return response.data;
};
