import api from './axios';

// Delinquency & EWS
export const getLoanDelinquency = async (loanId) => {
  const response = await api.get(`/delinquency/loan/${loanId}`);
  return response.data;
};

export const getEwsScore = async (loanId) => {
  const response = await api.get(`/delinquency/ews/${loanId}`);
  return response.data;
};

export const manualNpaClassify = async (loanId, classification) => {
  const response = await api.put(`/npa/loans/${loanId}/npa-classify?classification=${classification}`);
  return response.data;
};

// Legal Notices
export const generateLegalNotice = async (loanId) => {
  const response = await api.post(`/npa/loan/${loanId}/legal-notice`);
  return response.data;
};

export const approveLegalNotice = async (noticeId) => {
  const response = await api.put(`/npa/legal-notice/${noticeId}/approve`);
  return response.data;
};

export const rejectLegalNotice = async (noticeId) => {
  const response = await api.put(`/npa/legal-notice/${noticeId}/reject`);
  return response.data;
};

// Write-Offs
export const submitWriteOffRequest = async (request) => {
  const response = await api.post('/npa/write-off', request);
  return response.data;
};

export const approveWriteOff = async (writeOffId) => {
  const response = await api.put(`/npa/write-off/${writeOffId}/approve`);
  return response.data;
};

export const rejectWriteOff = async (writeOffId) => {
  const response = await api.put(`/npa/write-off/${writeOffId}/reject`);
  return response.data;
};

export const recordWriteOffRecovery = async (loanId, request) => {
  const response = await api.post(`/npa/write-off/${loanId}/recover`, request);
  return response.data;
};

// Restructuring
export const submitRestructuringRequest = async (request) => {
  const response = await api.post('/restructuring', request);
  return response.data;
};

export const approveRestructuringRequest = async (requestId) => {
  const response = await api.put(`/restructuring/${requestId}/approve`);
  return response.data;
};

export const rejectRestructuringRequest = async (requestId) => {
  const response = await api.put(`/restructuring/${requestId}/reject`);
  return response.data;
};

export const getLoanRestructuringRequests = async (loanId) => {
  const response = await api.get(`/restructuring/loan/${loanId}`);
  return response.data;
};

// Recovery Action Plans
export const createRecoveryPlan = async (request) => {
  const response = await api.post('/recovery-plans', request);
  return response.data;
};

export const updateRecoveryPlanStatus = async (planId, status) => {
  const response = await api.put(`/recovery-plans/${planId}/status?status=${status}`);
  return response.data;
};

export const getLoanRecoveryPlans = async (loanId) => {
  const response = await api.get(`/recovery-plans/loan/${loanId}`);
  return response.data;
};

export const getOfficerRecoveryPlans = async (officerId) => {
  const response = await api.get(`/recovery-plans/officer/${officerId}`);
  return response.data;
};
