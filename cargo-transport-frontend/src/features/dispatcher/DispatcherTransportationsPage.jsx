import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { Pagination } from '../../shared/ui/Pagination';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DispatcherTransportationsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [clients, setClients] = useState([]);
  const [filters, setFilters] = useState({ dateFrom: '', dateTo: '', clientId: '', page: 0, size: 10 });
  const [totalPages, setTotalPages] = useState(1);

  useEffect(() => { dispatcherApi.getClients(false).then(({ data }) => setClients(data)); }, []);

  const load = async (nextFilters = filters) => {
    const params = { ...nextFilters };
    if (!params.clientId) delete params.clientId;
    try {
      const { data } = await dispatcherApi.getTransportations(params);
      setRows(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить список перевозок'));
    }
  };

  useEffect(() => { load(); }, [filters.page]);

  const onFilter = (e) => {
    e.preventDefault();
    const next = { ...filters, page: 0 };
    setFilters(next);
    load(next);
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form form--inline" onSubmit={onFilter}>
          <input type="date" value={filters.dateFrom} onChange={(e) => setFilters({ ...filters, dateFrom: e.target.value })} />
          <input type="date" value={filters.dateTo} onChange={(e) => setFilters({ ...filters, dateTo: e.target.value })} />
          <select value={filters.clientId} onChange={(e) => setFilters({ ...filters, clientId: e.target.value })}>
            <option value="">Все клиенты</option>
            {clients.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <button type="submit">Применить</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'id', title: '№' },
            { key: 'client', title: 'Клиент' },
            { key: 'route', title: 'Маршрут' },
            { key: 'drivers', title: 'Водители', render: (r) => r.drivers.join(', ') },
            { key: 'departureDate', title: 'Дата отправки' },
            { key: 'arrivalDate', title: 'Дата прибытия' },
            { key: 'premium', title: 'Премия' }
          ]}
          rows={rows}
        />
        <Pagination page={filters.page} totalPages={totalPages} onChange={(p) => setFilters({ ...filters, page: p })} />
      </PageCard>
    </div>
  );
}
