import React, { useEffect, useMemo, useState } from 'react';
import { accountantApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

function toLookupValue(name, id) {
  return `${name} [ID:${id}]`;
}

function parseLookupId(query, items, nameField) {
  if (!query.trim()) return '';
  const byPattern = query.match(/\[ID:(\d+)\]$/);
  if (byPattern) return byPattern[1];
  const found = items.find((x) => String(x[nameField]).toLowerCase() === query.trim().toLowerCase());
  return found ? String(found.id) : '';
}

export function AccountantTransportationsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [clients, setClients] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [filters, setFilters] = useState({ dateFrom: '', dateTo: '', clientId: '', driverId: '', page: 0, size: 20 });
  const [clientQuery, setClientQuery] = useState('');
  const [driverQuery, setDriverQuery] = useState('');

  useEffect(() => {
    Promise.all([accountantApi.getClients(), accountantApi.getDrivers()])
      .then(([c, d]) => {
        setClients(c.data);
        setDrivers(d.data);
      })
      .catch((error) => notifications.error(getApiErrorMessage(error, 'Не удалось загрузить клиентов и водителей')));
  }, []);

  const clientOptions = useMemo(() => clients.map((c) => toLookupValue(c.name, c.id)), [clients]);
  const driverOptions = useMemo(() => drivers.map((d) => toLookupValue(d.fullName, d.id)), [drivers]);

  const load = async (e) => {
    e?.preventDefault();
    const params = { ...filters };
    if (!params.clientId) delete params.clientId;
    if (!params.driverId) delete params.driverId;
    try {
      const { data } = await accountantApi.getTransportations(params);
      setRows(data.content);
      notifications.success('Список перевозок обновлен');
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить перевозки'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form form--inline" onSubmit={load}>
          <input type="date" value={filters.dateFrom} onChange={(e) => setFilters({ ...filters, dateFrom: e.target.value })} />
          <input type="date" value={filters.dateTo} onChange={(e) => setFilters({ ...filters, dateTo: e.target.value })} />

          <input
            list="accountant-transport-client-list"
            placeholder="Поиск клиента: ООО Логистика [ID:1]"
            value={clientQuery}
            onChange={(e) => {
              const value = e.target.value;
              setClientQuery(value);
              setFilters({ ...filters, clientId: parseLookupId(value, clients, 'name') });
            }}
          />
          <datalist id="accountant-transport-client-list">
            {clientOptions.map((value) => <option key={value} value={value} />)}
          </datalist>

          <input
            list="accountant-transport-driver-list"
            placeholder="Поиск водителя: Иван Петров [ID:2]"
            value={driverQuery}
            onChange={(e) => {
              const value = e.target.value;
              setDriverQuery(value);
              setFilters({ ...filters, driverId: parseLookupId(value, drivers, 'fullName') });
            }}
          />
          <datalist id="accountant-transport-driver-list">
            {driverOptions.map((value) => <option key={value} value={value} />)}
          </datalist>

          <button type="submit">Показать</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'id', title: '№' },
            { key: 'client', title: 'Клиент' },
            { key: 'route', title: 'Маршрут' },
            { key: 'drivers', title: 'Водители', render: (r) => r.drivers.join(', ') },
            { key: 'departureDate', title: 'Отправка' },
            { key: 'arrivalDate', title: 'Прибытие' },
            { key: 'premium', title: 'Премия' }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
