import api from './axios';

export const initiateDisbursement = async (data) => {
  const response = await api.post('/disbursements', data);
  return response.data;
};

export const approveCashDisbursement = async (disbursementId, data) => {
  const response = await api.post(`/disbursements/${disbursementId}/approve`, data);
  return response.data;
};

export const getPendingCashApprovals = async () => {
  const response = await api.get('/disbursements/pending-approval');
  return response.data;
};

export const generateBulkNeftBatch = async (data) => {
  const response = await api.post('/disbursements/bulk-neft', data, {
    responseType: 'blob'
  });
  return response.data;
};
