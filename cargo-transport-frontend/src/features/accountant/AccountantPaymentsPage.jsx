import React, { useState } from 'react';
import { accountantApi } from './api';
import { DataTable } from '../../shared/ui/DataTable';
import { PageCard } from '../../shared/ui/PageCard';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function AccountantPaymentsPage() {
  const notifications = useNotifications();
  const [rows, setRows] = useState([]);

  const load = async () => {
    try {
      const { data } = await accountantApi.getPayments({ page: 0, size: 100 });
      setRows(data.content);
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось загрузить начисления'));
    }
  };

  const calculatePayments = async () => {
    try {
      await accountantApi.calculatePayments();
      notifications.success('Расчет выполнен');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось выполнить расчет'));
    }
  };

  const correct = async (row) => {
    const premium = prompt('Новая премия', row.premium);
    const finalAmount = prompt('Новая итоговая сумма', row.finalAmount);
    if (premium === null && finalAmount === null) {
      return;
    }
    if ((premium !== null && Number.isNaN(Number(premium))) || (finalAmount !== null && Number.isNaN(Number(finalAmount)))) {
      notifications.error('Введите корректные числовые значения');
      return;
    }

    try {
      await accountantApi.correctPayment(row.id, { premium: Number(premium), finalAmount: Number(finalAmount) });
      notifications.success('Начисление обновлено');
      load();
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось скорректировать начисление'));
    }
  };

  return (
    <div className="page-grid">
      <PageCard>
        <div className="form form--inline">
          <button type="button" onClick={calculatePayments}>Рассчитать</button>
          <button type="button" onClick={load}>Обновить</button>
        </div>
      </PageCard>
      <PageCard>
        <DataTable
          columns={[
            { key: 'driver', title: 'Водитель' },
            { key: 'client', title: 'Клиент' },
            { key: 'route', title: 'Маршрут' },
            { key: 'basePayment', title: 'Базовая оплата' },
            { key: 'experienceCoefficient', title: 'Коэф.' },
            { key: 'premium', title: 'Премия' },
            { key: 'autoCalculatedAmount', title: 'Авторасчет' },
            { key: 'finalAmount', title: 'Итог' },
            { key: 'manualCorrection', title: 'Ручная', render: (r) => (r.manualCorrection ? 'Да' : 'Нет') },
            { key: 'action', title: 'Действие', render: (r) => <button type="button" onClick={() => correct(r)}>Корректировать</button> }
          ]}
          rows={rows}
        />
      </PageCard>
    </div>
  );
}
