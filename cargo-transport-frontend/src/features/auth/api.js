import { api } from '../../shared/api/client';

export async function loginRequest(payload) {
  const { data } = await api.post('/auth/login', payload);
  return data;
}
