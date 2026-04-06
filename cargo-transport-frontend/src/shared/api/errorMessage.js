export function getApiErrorMessage(error, fallback = 'Ошибка выполнения запроса') {
  const data = error?.response?.data;
  if (!data) return fallback;
  if (typeof data.error === 'string' && data.error.trim()) return data.error;
  if (data.fieldErrors && typeof data.fieldErrors === 'object') {
    const first = Object.values(data.fieldErrors)[0];
    if (first) return first;
  }
  return fallback;
}
