import api from './axios';

export const accountingApi = {
    getAccounts: () => api.get('/accounting/accounts'),
    getJournalEntries: () => api.get('/accounting/journal-entries')
};
