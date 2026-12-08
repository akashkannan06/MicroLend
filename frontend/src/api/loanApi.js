import api from './axios';

// ================= LOAN APPLICATIONS =================

export const searchLoanApplications = async (branchId, borrowerId, status, page = 0, size = 10) => {
  const params = { page, size };
  if (branchId) params.branchId = branchId;
  if (borrowerId) params.borrowerId = borrowerId;
  if (status) params.status = status;
  
  const response = await api.get('/loan-applications', { params });
  return response.data;
};

export const getLoanApplication = async (id) => {
  const response = await api.get(`/loan-applications/${id}`);
  return response.data;
};

export const createLoanApplication = async (data) => {
  const response = await api.post('/loan-applications', data);
  return response.data;
};

export const submitLoanApplication = async (id) => {
  const response = await api.post(`/loan-applications/${id}/submit`);
  return response.data;
};

export const recommendLoanApplication = async (id, data) => {
  const response = await api.put(`/loan-applications/${id}/recommend`, data);
  return response.data;
};

export const reviewLoanApplication = async (id, data) => {
  const response = await api.put(`/loan-applications/${id}/review`, data);
  return response.data;
};

export const simulateESign = async (id) => {
  const response = await api.post(`/loan-applications/${id}/e-sign`);
  return response.data;
};


// ================= LOANS =================

export const searchLoans = async (branchId, borrowerId, status, page = 0, size = 10) => {
  const params = { page, size };
  if (branchId) params.branchId = branchId;
  if (borrowerId) params.borrowerId = borrowerId;
  if (status) params.status = status;
  
  const response = await api.get('/loans', { params });
  return response.data;
};

export const getLoan = async (id) => {
  const response = await api.get(`/loans/${id}`);
  return response.data;
};

export const createLoan = async (data) => {
  const response = await api.post('/loans', data);
  return response.data;
};

export const getEmiSchedule = async (id) => {
  const response = await api.get(`/loans/${id}/emi-schedule`);
  return response.data;
};

export const getOutstanding = async (id) => {
  const response = await api.get(`/loans/${id}/outstanding`);
  return response.data;
};

export const recordRepayment = async (id, data) => {
  const response = await api.post(`/loans/${id}/repayments`, data);
  return response.data;
};

export const getRepaymentHistory = async (id, page = 0, size = 10) => {
  const response = await api.get(`/loans/${id}/repayments`, { params: { page, size } });
  return response.data;
};

export const prepayLoan = async (id, data) => {
  const response = await api.post(`/loans/${id}/prepay`, data);
  return response.data;
};

export const forecloseLoan = async (id, data) => {
  const response = await api.post(`/loans/${id}/foreclose`, data);
  return response.data;
};

// ================= DISBURSEMENTS =================

export const initiateDisbursement = async (data) => {
  const response = await api.post('/disbursements', data);
  return response.data;
};

export const approveDisbursement = async (id, approvedBy) => {
  const response = await api.post(`/disbursements/${id}/approve`, { approvedBy });
  return response.data;
};
