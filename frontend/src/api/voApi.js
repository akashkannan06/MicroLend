import api from './axios';

export const createVo = async (data) => {
    const response = await api.post('/vo', data);
    return response.data;
};

export const linkShgToVo = async (voId, shgId) => {
    const response = await api.post(`/vo/${voId}/shgs/${shgId}`);
    return response.data;
};

export const getAllVos = async () => {
    const response = await api.get('/vo');
    return response.data;
};
