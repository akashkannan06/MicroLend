import api from './axios';

export const communicationApi = {
    sendSms: (request) => api.post('/communication/sms', request),
    getAuditLogs: (limit = 50) => api.get(`/communication/audit-logs?limit=${limit}`),
    getLegalNotices: () => api.get('/npa/legal-notices')
};
