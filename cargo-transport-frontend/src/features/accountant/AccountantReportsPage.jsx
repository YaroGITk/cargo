import React, { useEffect, useMemo, useState } from 'react';
import { accountantApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { downloadBlob } from '../../shared/ui/downloadBlob';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

function toLookupValue(name, id) {
  return `${name} [ID:${id}]`;
}

function parseLookupId(query, items, fieldName) {
  if (!query.trim()) return '';
  const byPattern = query.match(/\[ID:(\d+)\]$/);
  if (byPattern) return byPattern[1];
  const found = items.find((x) => String(x[fieldName]).toLowerCase() === query.trim().toLowerCase());
  return found ? String(found.id) : '';
}

export function AccountantReportsPage() {
  const notifications = useNotifications();
  const [transportRows, setTransportRows] = useState([]);
  const [routeRows, setRouteRows] = useState([]);
  const [accrualRows, setAccrualRows] = useState([]);
  const [clients, setClients] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [filters, setFilters] = useState({ dateFrom: '', dateTo: '', clientId: '', driverId: '' });
  const [clientQuery, setClientQuery] = useState('');
  const [driverQuery, setDriverQuery] = useState('');

  useEffect(() => {
    Promise.all([accountantApi.getClients(), accountantApi.getDrivers()])
      .then(([c, d]) => {
        setClients(c.data);
        setDrivers(d.data);
      })
      .catch((error) => notifications.error(getApiErrorMessage(error, 'Не удалось загрузить справочники для фильтра')));
  }, []);

  const clientOptions = useMemo(() => clients.map((c) => toLookupValue(c.name, c.id)), [clients]);
  const driverOptions = useMemo(() => drivers.map((d) => toLookupValue(d.fullName, d.id)), [drivers]);

  const cleanParams = () => {
    const params = { ...filters };
    if (!params.clientId) delete params.clientId;
    if (!params.driverId) delete params.driverId;
    return params;
  };

  const load = async () => {
    const params = cleanParams();
    try {
      const [t, r, a] = await Promise.all([
        accountantApi.reportTransportations(params),
        accountantApi.reportRoutes({ clientId: params.clientId }),
        accountantApi.reportAccruals(params)
      ]);
      setTransportRows(t.data);
      setRouteRows(r.data);
      setAccrualRows(a.data);
      notifications.success('Отчеты сформированы');
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось сформировать отчеты'));
    }
  };

  const download = async (type) => {
    const params = cleanParams();
    try {
      if (type === 't') {
        const res = await accountantApi.exportTransportations(params);
        downloadBlob(res.data, 'transportations.xlsx');
        notifications.success('Excel по перевозкам скачан');
      }
      if (type === 'r') {
        const res = await accountantApi.exportRoutes({ clientId: params.clientId });
        downloadBlob(res.data, 'routes.xlsx');
        notifications.success('Excel по маршрутам скачан');
      }
      if (type === 'a') {
        const res = await accountantApi.exportAccruals(params);
        downloadBlob(res.data, 'accruals.xlsx');
        notifications.success('Excel по начислениям скачан');
      }
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Ошибка выгрузки Excel'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <div className="form form--inline">
          <input type="date" value={filters.dateFrom} onChange={(e) => setFilters({ ...filters, dateFrom: e.target.value })} />
          <input type="date" value={filters.dateTo} onChange={(e) => setFilters({ ...filters, dateTo: e.target.value })} />

          <input
            list="accountant-reports-client-list"
            placeholder="Поиск клиента: ООО Логистика [ID:1]"
            value={clientQuery}
            onChange={(e) => {
              const value = e.target.value;
              setClientQuery(value);
              setFilters({ ...filters, clientId: parseLookupId(value, clients, 'name') });
            }}
          />
          <datalist id="accountant-reports-client-list">
            {clientOptions.map((value) => <option key={value} value={value} />)}
          </datalist>

          <input
            list="accountant-reports-driver-list"
            placeholder="Поиск водителя: Иван Петров [ID:2]"
            value={driverQuery}
            onChange={(e) => {
              const value = e.target.value;
              setDriverQuery(value);
              setFilters({ ...filters, driverId: parseLookupId(value, drivers, 'fullName') });
            }}
          />
          <datalist id="accountant-reports-driver-list">
            {driverOptions.map((value) => <option key={value} value={value} />)}
          </datalist>

          <button type="button" onClick={load}>Сформировать</button>
        </div>
      </PageCard>
      <PageCard>
        <h3>Отчет по перевозкам <button type="button" onClick={() => download('t')}>Excel</button></h3>
        <DataTable columns={[{ key: 'transportationId', title: '№' }, { key: 'client', title: 'Клиент' }, { key: 'route', title: 'Маршрут' }, { key: 'drivers', title: 'Водители' }, { key: 'departureDate', title: 'Отправка' }, { key: 'arrivalDate', title: 'Прибытие' }, { key: 'premium', title: 'Премия' }]} rows={transportRows} />
      </PageCard>
      <PageCard>
        <h3>Отчет по маршрутам клиента <button type="button" onClick={() => download('r')}>Excel</button></h3>
        <DataTable columns={[{ key: 'routeId', title: '№' }, { key: 'client', title: 'Клиент' }, { key: 'route', title: 'Маршрут' }, { key: 'distance', title: 'Расстояние' }, { key: 'basePayment', title: 'Базовая' }, { key: 'status', title: 'Статус' }]} rows={routeRows} />
      </PageCard>
      <PageCard>
        <h3>Отчет по начислениям <button type="button" onClick={() => download('a')}>Excel</button></h3>
        <DataTable columns={[{ key: 'paymentId', title: '№' }, { key: 'driver', title: 'Водитель' }, { key: 'client', title: 'Клиент' }, { key: 'route', title: 'Маршрут' }, { key: 'basePayment', title: 'База' }, { key: 'coefficient', title: 'Коэфф.' }, { key: 'premium', title: 'Премия' }, { key: 'autoAmount', title: 'Авто' }, { key: 'finalAmount', title: 'Итог' }, { key: 'manualCorrection', title: 'Ручная', render: (r) => (r.manualCorrection ? 'Да' : 'Нет') }]} rows={accrualRows} />
      </PageCard>
    </div>
  );
}
