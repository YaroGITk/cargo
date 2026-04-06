import { api } from '../../shared/api/client';

export const driverApi = {
  getMyTransportations: (params) => api.get('/driver/transportations', { params }),
  getMyPayments: (params) => api.get('/driver/payments', { params })
};
