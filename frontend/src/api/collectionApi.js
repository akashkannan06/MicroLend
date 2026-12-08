import api from './axios';

// Field Collection
export const getDailySheet = async (officerId, date) => {
  const response = await api.get('/collection/daily-sheet', {
    params: { officerId, date }
  });
  return response.data;
};

export const generateDailySheet = async (officerId, date) => {
  const response = await api.post('/collection/daily-sheet/generate', null, {
    params: { officerId, date }
  });
  return response.data;
};

export const recordCollection = async (planId, data) => {
  const response = await api.post(`/collection/record/${planId}`, data);
  return response.data;
};

export const recordMissedCollection = async (planId, data) => {
  const response = await api.post(`/collection/missed/${planId}`, data);
  return response.data;
};

export const getCollectionSummary = async (officerId, date) => {
  const response = await api.get('/collection/summary', {
    params: { officerId, date }
  });
  return response.data;
};

// Loan Repayments
export const getEmiSchedule = async (loanId) => {
  const response = await api.get(`/loans/${loanId}/emi-schedule`);
  return response.data;
};

export const recordRepayment = async (loanId, data) => {
  const response = await api.post(`/loans/${loanId}/repayments`, data);
  return response.data;
};

export const getOutstanding = async (loanId) => {
  const response = await api.get(`/loans/${loanId}/outstanding`);
  return response.data;
};

// Digital Payments
export const generateUpiPaymentLink = async (data) => {
  const response = await api.post('/payments/upi-link', data);
  return response.data;
};

export const registerNachMandate = async (data) => {
  const response = await api.post('/payments/nach-mandates', data);
  return response.data;
};
