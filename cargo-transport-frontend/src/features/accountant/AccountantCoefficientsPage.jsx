import React, { useEffect, useState } from 'react';
import { accountantApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function AccountantCoefficientsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({ minExperience: '', maxExperience: '', coefficient: '' });
  const [errors, setErrors] = useState({});

  const load = async () => {
    try {
      const { data } = await accountantApi.getCoefficients();
      setRows(data);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить коэффициенты'));
    }
  };

  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const nextErrors = {};
    if (!/^\d+$/.test(form.minExperience)) nextErrors.minExperience = 'Введите минимальный стаж (целое >= 0)';
    if (!/^\d+$/.test(form.maxExperience)) nextErrors.maxExperience = 'Введите максимальный стаж (целое >= 0)';
    if (!form.coefficient || Number(form.coefficient) < 0) nextErrors.coefficient = 'Коэффициент должен быть неотрицательным';
    if (Number(form.maxExperience) < Number(form.minExperience)) nextErrors.maxExperience = 'Максимальный стаж не может быть меньше минимального';
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;
    try {
      await accountantApi.createCoefficient({
        minExperience: Number(form.minExperience),
        maxExperience: Number(form.maxExperience),
        coefficient: Number(form.coefficient)
      });
      setForm({ minExperience: '', maxExperience: '', coefficient: '' });
      notifications.success('Коэффициент добавлен');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось сохранить коэффициент'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form" onSubmit={submit}>
          <input placeholder="Например: 0" value={form.minExperience} onChange={(e) => setForm({ ...form, minExperience: e.target.value.replace(/\D/g, '') })} required />
          {errors.minExperience && <span className="form__error">{errors.minExperience}</span>}
          <input placeholder="Например: 5" value={form.maxExperience} onChange={(e) => setForm({ ...form, maxExperience: e.target.value.replace(/\D/g, '') })} required />
          {errors.maxExperience && <span className="form__error">{errors.maxExperience}</span>}
          <input placeholder="Например: 1.10" value={form.coefficient} onChange={(e) => setForm({ ...form, coefficient: e.target.value.replace(',', '.') })} required />
          {errors.coefficient && <span className="form__error">{errors.coefficient}</span>}
          <button type="submit">Сохранить</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'minExperience', title: 'Мин' },
            { key: 'maxExperience', title: 'Макс' },
            { key: 'coefficient', title: 'Коэфф.' },
            {
              key: 'action',
              title: 'Удалить',
              render: (r) => <button type="button" onClick={() => accountantApi.deleteCoefficient(r.id).then(() => { notifications.success('Коэффициент удален'); load(); }).catch((e) => notifications.error(getApiErrorMessage(e, 'Не удалось удалить коэффициент')))}>Удалить</button>
            }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
