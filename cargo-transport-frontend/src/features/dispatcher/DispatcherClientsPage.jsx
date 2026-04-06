import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';
import { maskPhone, unmaskPhone } from '../../shared/ui/formUtils';

export function DispatcherClientsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({ name: '', contactPerson: '', phone: '+7' });
  const [errors, setErrors] = useState({});

  const load = async () => {
    const { data } = await dispatcherApi.getClients(true);
    setRows(data);
  };

  useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault();
    const nextErrors = {};

    if (!form.name.trim()) {
      nextErrors.name = 'Введите наименование клиента';
    }
    if (!form.contactPerson.trim()) {
      nextErrors.contactPerson = 'Введите контактное лицо';
    }
    if (!/^\+7\d{10}$/.test(unmaskPhone(form.phone))) {
      nextErrors.phone = 'Введите телефон в формате +7XXXXXXXXXX';
    }

    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) {
      return;
    }

    try {
      await dispatcherApi.createClient({ ...form, phone: unmaskPhone(form.phone) });
      setForm({ name: '', contactPerson: '', phone: '+7' });
      notifications.success('Клиент успешно добавлен');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось сохранить клиента'));
    }
  };

  const archiveClient = async (id) => {
    try {
      await dispatcherApi.archiveClient(id);
      notifications.success('Клиент отправлен в архив');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось отправить клиента в архив'));
    }
  };

  const restoreClient = async (id) => {
    try {
      await dispatcherApi.restoreClient(id);
      notifications.success('Клиент восстановлен из архива');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось восстановить клиента'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form" onSubmit={submit}>
          <h3>Добавить клиента</h3>
          <input
            placeholder="Например: ООО ТрансЛогистик"
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
          {errors.name && <span className="form__error">{errors.name}</span>}
          <input
            placeholder="Например: Иван Петров"
            value={form.contactPerson}
            onChange={(e) => setForm({ ...form, contactPerson: e.target.value })}
            required
          />
          {errors.contactPerson && <span className="form__error">{errors.contactPerson}</span>}
          <input
            placeholder="Например: +7 (900) 123-45-67"
            value={form.phone}
            onChange={(e) => setForm({ ...form, phone: maskPhone(e.target.value) })}
            required
          />
          {errors.phone && <span className="form__error">{errors.phone}</span>}
          <button type="submit">Сохранить</button>
        </form>
      </PageCard>

      <PageCard>
        <DataTable
          columns={[
            { key: 'name', title: 'Наименование' },
            { key: 'contactPerson', title: 'Контактное лицо' },
            { key: 'phone', title: 'Телефон' },
            { key: 'deleted', title: 'Статус', render: (r) => (r.deleted ? 'В архиве' : 'Активен') },
            {
              key: 'action',
              title: 'Действие',
              render: (r) => (!r.deleted
                ? <button onClick={() => archiveClient(r.id)} type="button">В архив</button>
                : <button onClick={() => restoreClient(r.id)} type="button">Вернуть</button>)
            }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
