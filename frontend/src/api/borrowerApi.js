import api from './axios';

export const getBorrowers = async (searchTerm = '', page = 0, size = 10) => {
  const response = await api.get('/borrowers', {
    params: { searchTerm, page, size }
  });
  return response.data;
};

export const getBorrowerById = async (id) => {
  const response = await api.get(`/borrowers/${id}`);
  return response.data;
};

export const createBorrower = async (data) => {
  const response = await api.post('/borrowers', data);
  return response.data;
};

export const updateBorrower = async (id, data) => {
  const response = await api.put(`/borrowers/${id}`, data);
  return response.data;
};

export const checkEligibility = async (id, requestedAmount = 0) => {
  const response = await api.get(`/borrowers/${id}/eligibility`, {
    params: { requestedAmount }
  });
  return response.data;
};

export const checkDuplicate = async (params) => {
  // params: { aadhaar, mobile, pan }
  const response = await api.get('/borrowers/duplicate-check', { params });
  return response.data;
};

export const runCreditAssessment = async (id) => {
  const response = await api.post(`/borrowers/${id}/credit-assessment`);
  return response.data;
};

export const registerNominee = async (id, data) => {
  const response = await api.post(`/borrowers/${id}/nominee`, data);
  return response.data;
};

export const deleteBorrower = async (id) => {
  const response = await api.delete(`/borrowers/${id}`);
  return response.data;
};
