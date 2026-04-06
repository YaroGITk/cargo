import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DispatcherDriversPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({ fullName: '', experienceYears: '', active: true });
  const [errors, setErrors] = useState({});

  const load = async () => {
    const { data } = await dispatcherApi.getDrivers();
    setRows(data);
  };

  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const nextErrors = {};
    if (!form.fullName.trim()) nextErrors.fullName = 'Введите ФИО';
    if (!/^\d+$/.test(String(form.experienceYears)) || Number(form.experienceYears) < 0) {
      nextErrors.experienceYears = 'Стаж должен быть неотрицательным целым числом';
    }
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;
    try {
      await dispatcherApi.createDriver({ ...form, experienceYears: Number(form.experienceYears) });
      setForm({ fullName: '', experienceYears: '', active: true });
      notifications.success('Водитель добавлен');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось добавить водителя'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form" onSubmit={submit}>
          <h3>Добавить водителя</h3>
          <input placeholder="Например: Сергей Козлов" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
          {errors.fullName && <span className="form__error">{errors.fullName}</span>}
          <input placeholder="Например: 5" value={form.experienceYears} onChange={(e) => setForm({ ...form, experienceYears: e.target.value.replace(/\D/g, '') })} required />
          {errors.experienceYears && <span className="form__error">{errors.experienceYears}</span>}
          <label><input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} /> Активный</label>
          <button type="submit">Сохранить</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable columns={[{ key: 'fullName', title: 'ФИО' }, { key: 'experienceYears', title: 'Стаж' }, { key: 'active', title: 'Активен', render: (r) => (r.active ? 'Да' : 'Нет') }]} rows={rows} />
      </PageCard>
    </div>
  );
}
