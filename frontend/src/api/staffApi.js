import api from './axios';

// Branches
export const getAllBranches = async () => {
  const response = await api.get('/staff/branches/all');
  return response.data;
};

export const createBranch = async (data) => {
  const response = await api.post('/staff/branches', data);
  return response.data;
};

export const updateBranch = async (branchId, data) => {
  const response = await api.put(`/staff/branches/${branchId}`, data);
  return response.data;
};

// Users & Roles
export const getAllUsers = async (role = '', branchId = '') => {
  const params = new URLSearchParams();
  if (role) params.append('role', role);
  if (branchId) params.append('branchId', branchId);
  const response = await api.get(`/staff/users?${params.toString()}`);
  return response.data;
};

export const registerUser = async (data) => {
  const response = await api.post('/auth/register', data);
  return response.data;
};

export const updateUser = async (userId, data) => {
  const response = await api.put(`/staff/users/${userId}`, data);
  return response.data;
};

// Officer Performance
export const getOfficerProfile = async (userId) => {
  const response = await api.get(`/staff/${userId}/profile`);
  return response.data;
};

export const updateOfficerProfile = async (userId, data) => {
  const response = await api.put(`/staff/${userId}/profile`, data);
  return response.data;
};

export const getOfficerDashboard = async (userId) => {
  const response = await api.get(`/staff/${userId}/dashboard`);
  return response.data;
};

export const getAttritionRisk = async (userId) => {
  const response = await api.get(`/staff/${userId}/attrition-risk`);
  return response.data;
};

export const createOfficerTarget = async (data) => {
  const response = await api.post('/staff/targets', data);
  return response.data;
};

export const transferPortfolio = async (data) => {
  const response = await api.post('/staff/transfer-portfolio', data);
  return response.data;
};
