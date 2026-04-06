import React, { useState } from 'react';
import { driverApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DriverPaymentsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);
  const [filters, setFilters] = useState({ dateFrom: '', dateTo: '' });

  const load = async (e) => {
    e?.preventDefault();
    try {
      const { data } = await driverApi.getMyPayments({ ...filters, page: 0, size: 100 });
      setRows(data.content);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить мои начисления'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form form--inline" onSubmit={load}>
          <input type="date" value={filters.dateFrom} onChange={(e) => setFilters({ ...filters, dateFrom: e.target.value })} />
          <input type="date" value={filters.dateTo} onChange={(e) => setFilters({ ...filters, dateTo: e.target.value })} />
          <button type="submit">Показать</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable columns={[{ key: 'client', title: 'Клиент' }, { key: 'route', title: 'Маршрут' }, { key: 'basePayment', title: 'Базовая оплата' }, { key: 'experienceCoefficient', title: 'Коэффициент стажа' }, { key: 'premium', title: 'Премия' }, { key: 'finalAmount', title: 'Итог' }]} rows={rows} />
      </PageCard>
    </div>
  );
}
