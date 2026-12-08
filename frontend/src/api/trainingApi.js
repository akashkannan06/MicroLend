import api from './axios';

export const createProgram = async (data) => {
    const response = await api.post('/training/programs', data);
    return response.data;
};

export const getAllPrograms = async () => {
    const response = await api.get('/training/programs');
    return response.data;
};

export const recordAttendance = async (data) => {
    const response = await api.post('/training/attendance', data);
    return response.data;
};

export const getOfficerAttendance = async (officerId) => {
    const response = await api.get(`/training/attendance/${officerId}`);
    return response.data;
};
