import api from './axios';

export const getBorrowerBankAccounts = async (borrowerId) => {
  const response = await api.get(`/bank-accounts/borrower/${borrowerId}`);
  return response.data;
};

export const addBankAccount = async (data) => {
  const response = await api.post('/bank-accounts', data);
  return response.data;
};

export const verifyBankAccount = async (bankAccountId) => {
  const response = await api.post(`/bank-accounts/${bankAccountId}/verify`);
  return response.data;
};
