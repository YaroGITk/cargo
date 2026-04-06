import React, { useEffect, useMemo, useState } from 'react';
import { accountantApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

function buildDriverValue(driver) {
  return `${driver.fullName} [ID:${driver.id}]`;
}

function parseDriverId(query, drivers) {
  if (!query.trim()) return '';
  const byPattern = query.match(/\[ID:(\d+)\]$/);
  if (byPattern) return byPattern[1];
  const found = drivers.find((d) => d.fullName.toLowerCase() === query.trim().toLowerCase());
  return found ? String(found.id) : '';
}

export function AccountantDriverHistoryPage() {
  const notifications = useNotifications();
  const [drivers, setDrivers] = useState([]);
  const [driverQuery, setDriverQuery] = useState('');
  const [driverId, setDriverId] = useState('');
  const [rows, setRows] = useState([]);
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');

  useEffect(() => {
    accountantApi.getDrivers()
      .then(({ data }) => {
        setDrivers(data);
        if (data[0]) {
          setDriverId(String(data[0].id));
          setDriverQuery(buildDriverValue(data[0]));
        }
      })
      .catch((error) => notifications.error(getApiErrorMessage(error, 'Не удалось загрузить водителей')));
  }, []);

  const driverOptions = useMemo(() => drivers.map(buildDriverValue), [drivers]);

  const onDriverQueryChange = (value) => {
    setDriverQuery(value);
    setDriverId(parseDriverId(value, drivers));
  };

  const load = async (e) => {
    e?.preventDefault();
    if (!driverId) {
      notifications.error('Выберите водителя из списка');
      return;
    }
    try {
      const { data } = await accountantApi.getDriverHistory(driverId, { dateFrom, dateTo, page: 0, size: 100 });
      setRows(data.content);
      notifications.success('История водителя загружена');
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить историю водителя'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <form className="form form--inline" onSubmit={load}>
          <input
            list="accountant-driver-history-list"
            value={driverQuery}
            placeholder="Поиск водителя: Иван Петров [ID:3]"
            onChange={(e) => onDriverQueryChange(e.target.value)}
          />
          <datalist id="accountant-driver-history-list">
            {driverOptions.map((value) => <option key={value} value={value} />)}
          </datalist>
          <input type="date" value={dateFrom} onChange={(e) => setDateFrom(e.target.value)} />
          <input type="date" value={dateTo} onChange={(e) => setDateTo(e.target.value)} />
          <button type="submit">Показать</button>
        </form>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'client', title: 'Клиент' },
            { key: 'route', title: 'Маршрут' },
            { key: 'departureDate', title: 'Дата отправки' },
            { key: 'arrivalDate', title: 'Дата прибытия' }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
