import api from './axios';

export const getStaffDashboard = async (userId) => {
  const response = await api.get(`/staff/${userId}/dashboard`);
  return response.data;
};

export const getDailyPortfolio = async (startDate, endDate, branchId) => {
  const params = {};
  if (startDate) params.startDate = startDate;
  if (endDate) params.endDate = endDate;
  if (branchId) params.branchId = branchId;
  
  const response = await api.get('/reports/daily-portfolio', { params });
  return response.data;
};

export const getCollectionSummary = async (officerId, date) => {
  const params = { officerId, date };
  const response = await api.get('/field-collections/collection/summary', { params });
  return response.data;
};

export const getLoanOfficerProductivity = async (branchId) => {
  const params = branchId ? { branchId } : {};
  const response = await api.get('/reports/loan-officer-productivity', { params });
  return response.data;
};

export const getBranchPnl = async (branchId, year, month) => {
  const params = { branchId, year, month };
  const response = await api.get('/reports/branch-pnl', { params });
  return response.data;
};

export const getParMetrics = async (branchId) => {
  const url = branchId ? `/par/${branchId}` : '/par';
  const response = await api.get(url);
  return response.data;
};

export const getDelinquencyTrends = async (params) => {
  const response = await api.get('/delinquency/reports/trends', { params });
  return response.data;
};

export const exportMfinData = async (year, quarter) => {
  const params = { year, quarter };
  const response = await api.get('/reports/mfin', { params, responseType: 'blob' });
  return response.data;
};

export const exportBureauData = async (year, month) => {
  const params = { year, month };
  const response = await api.get('/reports/bureau-data', { params, responseType: 'blob' });
  return response.data;
};

export const getDailyReconciliation = async (filter) => {
  const response = await api.post('/reports/daily-reconciliation', filter);
  return response.data;
};

export const getRbiPrioritySector = async (branchId) => {
  const params = branchId ? { branchId } : {};
  const response = await api.get('/reports/rbi-priority-sector', { params });
  return response.data;
};

export const getSubsidyTracking = async () => {
  const response = await api.get('/reports/subsidy-tracking');
  return response.data;
};

export const getStateRegulatory = async () => {
  const response = await api.get('/reports/state-regulatory');
  return response.data;
};

export const getShareholderReport = async () => {
  const response = await api.get('/reports/shareholder');
  return response.data;
};

export const saveCustomReport = async (request) => {
  const response = await api.post('/reports/custom', request);
  return response.data;
};

export const generateCustomReport = async (id) => {
  const response = await api.get(`/reports/custom/${id}/generate`);
  return response.data;
};

export const exportCustomReport = async (id, format) => {
  const params = { format };
  const response = await api.post(`/reports/custom/${id}/export`, null, { params, responseType: 'blob' });
  return response.data;
};
