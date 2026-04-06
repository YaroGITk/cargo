import { api } from '../../shared/api/client';

export const dispatcherApi = {
  getClients: (includeDeleted = false) => api.get('/dispatcher/clients', { params: { includeDeleted } }),
  createClient: (payload) => api.post('/dispatcher/clients', payload),
  updateClient: (id, payload) => api.put(`/dispatcher/clients/${id}`, payload),
  deleteClient: (id) => api.delete(`/dispatcher/clients/${id}`),
  archiveClient: (id) => api.post(`/dispatcher/clients/${id}/archive`),
  restoreClient: (id) => api.post(`/dispatcher/clients/${id}/restore`),

  getRoutes: (clientId, onlyActive = false) => api.get('/dispatcher/routes', { params: { clientId, onlyActive } }),
  createRoute: (payload) => api.post('/dispatcher/routes', payload),
  updateRoute: (id, payload) => api.put(`/dispatcher/routes/${id}`, payload),
  archiveRoute: (id) => api.post(`/dispatcher/routes/${id}/archive`),

  getDrivers: () => api.get('/dispatcher/drivers'),
  createDriver: (payload) => api.post('/dispatcher/drivers', payload),
  updateDriver: (id, payload) => api.put(`/dispatcher/drivers/${id}`, payload),

  createTransportation: (payload) => api.post('/dispatcher/transportations', payload),
  getTransportations: (params) => api.get('/dispatcher/transportations', { params }),
  getDriverHistory: (driverId, params) => api.get(`/dispatcher/drivers/${driverId}/history`, { params })
};
