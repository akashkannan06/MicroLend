import api from './axios';

export const getGroups = async (page = 0, size = 10) => {
  const response = await api.get('/jlg', {
    params: { page, size }
  });
  return response.data;
};

export const getGroupById = async (id) => {
  const response = await api.get(`/jlg/${id}`);
  return response.data;
};

export const createGroup = async (data) => {
  const response = await api.post('/jlg', data);
  return response.data;
};

export const addMemberToGroup = async (id, data) => {
  const response = await api.post(`/jlg/${id}/members`, data);
  return response.data;
};

export const removeMemberFromGroup = async (id, borrowerId) => {
  const response = await api.delete(`/jlg/${id}/members/${borrowerId}`);
  return response.data;
};

export const assignGroupLeader = async (id, data) => {
  const response = await api.put(`/jlg/${id}/leader`, data);
  return response.data;
};

export const recordGrt = async (id, data) => {
  const response = await api.put(`/jlg/${id}/grt`, data);
  return response.data;
};

export const recordCohesion = async (id, data) => {
  const response = await api.put(`/jlg/${id}/cohesion`, data);
  return response.data;
};

export const createMeeting = async (id, data) => {
  const response = await api.post(`/jlg/${id}/meetings`, data);
  return response.data;
};

export const recordAttendance = async (id, meetingId, data) => {
  const response = await api.post(`/jlg/${id}/meetings/${meetingId}/attendance`, data);
  return response.data;
};

export const graduateGroup = async (id) => {
  const response = await api.put(`/jlg/${id}/graduate`);
  return response.data;
};
