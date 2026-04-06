import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DispatcherTransportationCreatePage() {
  const notifications = useNotifications();
  const [clients, setClients] = useState([]);
  const [routes, setRoutes] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [form, setForm] = useState({ clientId: '', routeId: '', departureDate: '', arrivalDate: '', driverIds: [], premium: '' });
  const [errors, setErrors] = useState({});

  useEffect(() => {
    dispatcherApi.getClients(false).then(({ data }) => {
      setClients(data);
      if (data[0]) {
        setForm((f) => ({ ...f, clientId: String(data[0].id) }));
      }
    });
    dispatcherApi.getDrivers().then(({ data }) => setDrivers(data));
  }, []);

  useEffect(() => {
    if (!form.clientId) return;
    dispatcherApi.getRoutes(form.clientId, true).then(({ data }) => {
      setRoutes(data);
      setForm((f) => ({ ...f, routeId: data[0] ? String(data[0].id) : '' }));
    });
  }, [form.clientId]);

  const toggleDriver = (id) => {
    setForm((f) => ({
      ...f,
      driverIds: f.driverIds.includes(id) ? f.driverIds.filter((x) => x !== id) : [...f.driverIds, id]
    }));
  };

  const submit = async (e) => {
    e.preventDefault();
    const nextErrors = {};
    if (!form.clientId) nextErrors.clientId = 'Выберите клиента';
    if (!form.routeId) nextErrors.routeId = 'Выберите маршрут';
    if (!form.departureDate) nextErrors.departureDate = 'Укажите дату отправки';
    if (!form.arrivalDate) nextErrors.arrivalDate = 'Укажите дату прибытия';
    if (form.departureDate && form.arrivalDate && form.arrivalDate < form.departureDate) {
      nextErrors.arrivalDate = 'Дата прибытия не может быть раньше даты отправки';
    }
    if (form.driverIds.length === 0) nextErrors.driverIds = 'Выберите минимум одного водителя';
    if (!form.premium || Number(form.premium) < 0) nextErrors.premium = 'Премия должна быть неотрицательной';
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;
    try {
      await dispatcherApi.createTransportation({
        ...form,
        clientId: Number(form.clientId),
        routeId: Number(form.routeId),
        driverIds: form.driverIds,
        premium: Number(form.premium)
      });
      notifications.success('Перевозка зарегистрирована');
      setForm((f) => ({ ...f, departureDate: '', arrivalDate: '', driverIds: [], premium: '' }));
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось зарегистрировать перевозку'));
    }
  };

  return (
    <PageCard>
      <form className="form" onSubmit={submit}>
        <label>Клиент</label>
        <select value={form.clientId} onChange={(e) => setForm({ ...form, clientId: e.target.value })}>{clients.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}</select>
        {errors.clientId && <span className="form__error">{errors.clientId}</span>}
        <label>Маршрут (только active)</label>
        <select value={form.routeId} onChange={(e) => setForm({ ...form, routeId: e.target.value })}>{routes.map((r) => <option key={r.id} value={r.id}>{r.routeName}</option>)}</select>
        {errors.routeId && <span className="form__error">{errors.routeId}</span>}
        <input type="date" value={form.departureDate} onChange={(e) => setForm({ ...form, departureDate: e.target.value })} required />
        {errors.departureDate && <span className="form__error">{errors.departureDate}</span>}
        <input type="date" value={form.arrivalDate} onChange={(e) => setForm({ ...form, arrivalDate: e.target.value })} required />
        {errors.arrivalDate && <span className="form__error">{errors.arrivalDate}</span>}
        <input placeholder="Например: 3000" value={form.premium} onChange={(e) => setForm({ ...form, premium: e.target.value.replace(',', '.') })} required />
        {errors.premium && <span className="form__error">{errors.premium}</span>}
        <div className="checkbox-group">
          <div>Водители</div>
          {drivers.map((d) => (
            <label key={d.id}><input type="checkbox" checked={form.driverIds.includes(d.id)} onChange={() => toggleDriver(d.id)} /> {d.fullName}</label>
          ))}
        </div>
        {errors.driverIds && <span className="form__error">{errors.driverIds}</span>}
        <button type="submit">Сохранить перевозку</button>
      </form>
    </PageCard>
  );
}
