import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { clearAuth, readAuth } from '../api/authStorage';

const roleMenu = {
  DISPATCHER: [
    { to: '/dispatcher/clients', label: 'Клиенты' },
    { to: '/dispatcher/routes', label: 'Маршруты' },
    { to: '/dispatcher/drivers', label: 'Водители' },
    { to: '/dispatcher/transportations/new', label: 'Регистрация перевозки' },
    { to: '/dispatcher/transportations', label: 'Перевозки' },
    { to: '/dispatcher/history', label: 'История по водителю' }
  ],
  ACCOUNTANT: [
    { to: '/accountant/transportations', label: 'Перевозки' },
    { to: '/accountant/payments', label: 'Расчет оплаты' },
    { to: '/accountant/coefficients', label: 'Коэффициенты стажа' },
    { to: '/accountant/history', label: 'История по водителю' },
    { to: '/accountant/reports', label: 'Отчеты' }
  ],
  DRIVER: [
    { to: '/driver/transportations', label: 'Мои перевозки' },
    { to: '/driver/payments', label: 'Моя оплата' }
  ]
};

export function RoleLayout({ children, title }) {
  const auth = readAuth();
  const navigate = useNavigate();
  const menu = roleMenu[auth?.role] || [];

  const onLogout = () => {
    clearAuth();
    navigate('/login');
  };

  return (
    <div className="layout">
      <aside className="layout__sidebar">
        <h1 className="layout__title">Грузовые перевозки</h1>
        <div className="layout__role">Роль: {auth?.role}</div>
        <nav className="layout__nav">
          {menu.map((item) => (
            <Link className="layout__link" key={item.to} to={item.to}>
              {item.label}
            </Link>
          ))}
        </nav>
        <button className="layout__logout" onClick={onLogout} type="button">
          Выйти
        </button>
      </aside>
      <main className="layout__content">
        <h2 className="layout__page-title">{title}</h2>
        {children}
      </main>
    </div>
  );
}
