import React, { useEffect, useState } from 'react';
import { dispatcherApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function DispatcherDriverHistoryPage() {
  const notifications = useNotifications();
  const [drivers, setDrivers] = useState([]);
  const [driverId, setDriverId] = useState('');
  const [rows, setRows] = useState([]);
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');

  useEffect(() => {
    dispatcherApi.getDrivers().then(({ data }) => {
      setDrivers(data);
      if (data[0]) setDriverId(String(data[0].id));
    });
  }, []);

  const load = async () => {
    if (!driverId) return;
    try {
      const { data } = await dispatcherApi.getDriverHistory(driverId, { dateFrom, dateTo, page: 0, size: 100 });
      setRows(data.content);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить историю водителя'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form form--inline" onSubmit={(e) => { e.preventDefault(); load(); }}>
          <select value={driverId} onChange={(e) => setDriverId(e.target.value)}>
            {drivers.map((d) => <option key={d.id} value={d.id}>{d.fullName}</option>)}
          </select>
          <input type="date" value={dateFrom} onChange={(e) => setDateFrom(e.target.value)} />
          <input type="date" value={dateTo} onChange={(e) => setDateTo(e.target.value)} />
          <button type="submit">Показать</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable columns={[{ key: 'client', title: 'Клиент' }, { key: 'route', title: 'Маршрут' }, { key: 'departureDate', title: 'Дата отправки' }, { key: 'arrivalDate', title: 'Дата прибытия' }, { key: 'premium', title: 'Премия' }]} rows={rows} />
      </PageCard>
    </div>
  );
}
