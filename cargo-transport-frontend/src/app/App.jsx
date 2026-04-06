import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { LoginPage } from '../features/auth/LoginPage';
import { ProtectedRoute } from '../shared/layout/ProtectedRoute';
import { RoleLayout } from '../shared/layout/RoleLayout';
import { DispatcherClientsPage } from '../features/dispatcher/DispatcherClientsPage';
import { DispatcherRoutesPage } from '../features/dispatcher/DispatcherRoutesPage';
import { DispatcherDriversPage } from '../features/dispatcher/DispatcherDriversPage';
import { DispatcherTransportationCreatePage } from '../features/dispatcher/DispatcherTransportationCreatePage';
import { DispatcherTransportationsPage } from '../features/dispatcher/DispatcherTransportationsPage';
import { DispatcherDriverHistoryPage } from '../features/dispatcher/DispatcherDriverHistoryPage';
import { AccountantTransportationsPage } from '../features/accountant/AccountantTransportationsPage';
import { AccountantPaymentsPage } from '../features/accountant/AccountantPaymentsPage';
import { AccountantCoefficientsPage } from '../features/accountant/AccountantCoefficientsPage';
import { AccountantDriverHistoryPage } from '../features/accountant/AccountantDriverHistoryPage';
import { AccountantReportsPage } from '../features/accountant/AccountantReportsPage';
import { DriverTransportationsPage } from '../features/driver/DriverTransportationsPage';
import { DriverPaymentsPage } from '../features/driver/DriverPaymentsPage';

function DispatcherPage({ title, children }) {
  return (
    <ProtectedRoute allowedRoles={['DISPATCHER']}>
      <RoleLayout title={title}>{children}</RoleLayout>
    </ProtectedRoute>
  );
}

function AccountantPage({ title, children }) {
  return (
    <ProtectedRoute allowedRoles={['ACCOUNTANT']}>
      <RoleLayout title={title}>{children}</RoleLayout>
    </ProtectedRoute>
  );
}

function DriverPage({ title, children }) {
  return (
    <ProtectedRoute allowedRoles={['DRIVER']}>
      <RoleLayout title={title}>{children}</RoleLayout>
    </ProtectedRoute>
  );
}

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route path="/dispatcher/clients" element={<DispatcherPage title="Справочник клиентов"><DispatcherClientsPage /></DispatcherPage>} />
      <Route path="/dispatcher/routes" element={<DispatcherPage title="Справочник маршрутов"><DispatcherRoutesPage /></DispatcherPage>} />
      <Route path="/dispatcher/drivers" element={<DispatcherPage title="Справочник водителей"><DispatcherDriversPage /></DispatcherPage>} />
      <Route path="/dispatcher/transportations/new" element={<DispatcherPage title="Регистрация перевозки"><DispatcherTransportationCreatePage /></DispatcherPage>} />
      <Route path="/dispatcher/transportations" element={<DispatcherPage title="Перечень перевозок"><DispatcherTransportationsPage /></DispatcherPage>} />
      <Route path="/dispatcher/history" element={<DispatcherPage title="История по водителю"><DispatcherDriverHistoryPage /></DispatcherPage>} />

      <Route path="/accountant/transportations" element={<AccountantPage title="Перевозки"><AccountantTransportationsPage /></AccountantPage>} />
      <Route path="/accountant/payments" element={<AccountantPage title="Расчет оплаты"><AccountantPaymentsPage /></AccountantPage>} />
      <Route path="/accountant/coefficients" element={<AccountantPage title="Коэффициенты стажа"><AccountantCoefficientsPage /></AccountantPage>} />
      <Route path="/accountant/history" element={<AccountantPage title="История по водителю"><AccountantDriverHistoryPage /></AccountantPage>} />
      <Route path="/accountant/reports" element={<AccountantPage title="Отчеты"><AccountantReportsPage /></AccountantPage>} />

      <Route path="/driver/transportations" element={<DriverPage title="Мои перевозки"><DriverTransportationsPage /></DriverPage>} />
      <Route path="/driver/payments" element={<DriverPage title="Моя оплата"><DriverPaymentsPage /></DriverPage>} />

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
