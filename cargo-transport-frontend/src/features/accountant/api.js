import { api } from '../../shared/api/client';

export const accountantApi = {
  getClients: () => api.get('/accountant/clients'),
  getDrivers: () => api.get('/accountant/drivers'),

  getTransportations: (params) => api.get('/accountant/transportations', { params }),
  calculatePayments: () => api.post('/accountant/payments/calculate'),
  getPayments: (params) => api.get('/accountant/payments', { params }),
  correctPayment: (id, payload) => api.put(`/accountant/payments/${id}/correction`, payload),

  getCoefficients: () => api.get('/accountant/coefficients'),
  createCoefficient: (payload) => api.post('/accountant/coefficients', payload),
  updateCoefficient: (id, payload) => api.put(`/accountant/coefficients/${id}`, payload),
  deleteCoefficient: (id) => api.delete(`/accountant/coefficients/${id}`),

  getDriverHistory: (driverId, params) => api.get(`/accountant/drivers/${driverId}/history`, { params }),

  reportTransportations: (params) => api.get('/accountant/reports/transportations', { params }),
  reportRoutes: (params) => api.get('/accountant/reports/routes', { params }),
  reportAccruals: (params) => api.get('/accountant/reports/accruals', { params }),
  exportTransportations: (params) => api.get('/accountant/reports/transportations/excel', { params, responseType: 'blob' }),
  exportRoutes: (params) => api.get('/accountant/reports/routes/excel', { params, responseType: 'blob' }),
  exportAccruals: (params) => api.get('/accountant/reports/accruals/excel', { params, responseType: 'blob' })
};
