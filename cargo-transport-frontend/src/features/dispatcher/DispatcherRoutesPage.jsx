import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { PageCard } from '../../shared/ui/PageCard';
import { DataTable } from '../../shared/ui/DataTable';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DispatcherRoutesPage() {
  const notifications = useNotifications();
  const [clients, setClients] = useState([]);
  const [clientId, setClientId] = useState('');
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({ routeName: '', distance: '', basePayment: '' });
  const [errors, setErrors] = useState({});

  useEffect(() => {
    dispatcherApi.getClients(false).then(({ data }) => {
      setClients(data);
      if (data[0]) setClientId(String(data[0].id));
    });
  }, []);

  const loadRoutes = async (id) => {
    if (!id) return;
    const { data } = await dispatcherApi.getRoutes(id, false);
    setRows(data);
  };

  useEffect(() => { loadRoutes(clientId); }, [clientId]);

  const submit = async (e) => {
    e.preventDefault();
    const nextErrors = {};
    if (!clientId) nextErrors.clientId = 'Выберите клиента';
    if (!form.routeName.trim()) nextErrors.routeName = 'Введите название маршрута';
    if (!form.distance || Number(form.distance) < 0) nextErrors.distance = 'Расстояние должно быть неотрицательным';
    if (!form.basePayment || Number(form.basePayment) < 0) nextErrors.basePayment = 'Базовая оплата должна быть неотрицательной';
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;
    try {
      await dispatcherApi.createRoute({
        ...form,
        clientId: Number(clientId),
        distance: Number(form.distance),
        basePayment: Number(form.basePayment)
      });
      setForm({ routeName: '', distance: '', basePayment: '' });
      notifications.success('Маршрут добавлен');
      loadRoutes(clientId);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось сохранить маршрут'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <label>Клиент</label>
        <select value={clientId} onChange={(e) => setClientId(e.target.value)}>
          {clients.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        {errors.clientId && <span className="form__error">{errors.clientId}</span>}
        <form className="form" onSubmit={submit}>
          <h3>Добавить маршрут</h3>
          <input placeholder="Например: Красноярск - Новосибирск" value={form.routeName} onChange={(e) => setForm({ ...form, routeName: e.target.value })} required />
          {errors.routeName && <span className="form__error">{errors.routeName}</span>}
          <input placeholder="Например: 790" value={form.distance} onChange={(e) => setForm({ ...form, distance: e.target.value.replace(',', '.') })} required />
          {errors.distance && <span className="form__error">{errors.distance}</span>}
          <input placeholder="Например: 15000" value={form.basePayment} onChange={(e) => setForm({ ...form, basePayment: e.target.value.replace(',', '.') })} required />
          {errors.basePayment && <span className="form__error">{errors.basePayment}</span>}
          <button type="submit">Сохранить</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'clientName', title: 'Клиент' },
            { key: 'routeName', title: 'Маршрут' },
            { key: 'distance', title: 'Расстояние' },
            { key: 'basePayment', title: 'Базовая оплата' },
            { key: 'status', title: 'Статус' },
            {
              key: 'action',
              title: 'Действие',
              render: (r) => (r.status === 'ACTIVE'
                ? <button type="button" onClick={() => dispatcherApi.archiveRoute(r.id).then(() => { notifications.success('Маршрут архивирован'); loadRoutes(clientId); }).catch((e) => notifications.error(getApiErrorMessage(e, 'Не удалось архивировать маршрут')))}>Архивировать</button>
                : '-')
            }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
