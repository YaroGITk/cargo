import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { loginRequest } from './api';
import { saveAuth } from '../../shared/api/authStorage';
import { useNotifications } from '../../shared/ui/NotificationsProvider';
import { getApiErrorMessage } from '../../shared/api/errorMessage';

export function LoginPage() {
  const navigate = useNavigate();
  const notifications = useNotifications();
  const [login, setLogin] = useState('');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState({});

  const onSubmit = async (event) => {
    event.preventDefault();
    const nextErrors = {};
    if (!login.trim()) nextErrors.login = 'Введите логин';
    if (!password.trim()) nextErrors.password = 'Введите пароль';
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length > 0) return;

    try {
      const data = await loginRequest({ login, password });
      saveAuth(data);
      notifications.success('Вход выполнен успешно');
      if (data.role === 'DISPATCHER') navigate('/dispatcher/clients');
      if (data.role === 'ACCOUNTANT') navigate('/accountant/transportations');
      if (data.role === 'DRIVER') navigate('/driver/transportations');
    } catch (error) {
      notifications.error(getApiErrorMessage(error, 'Не удалось выполнить вход'));
    }
  };

  return (
    <div className="login-page">
      <form className="login-page__form" onSubmit={onSubmit}>
        <h1 className="login-page__title">Вход в систему</h1>
        <label className="login-page__field">
          <span>Логин</span>
          <input
            value={login}
            onChange={(e) => setLogin(e.target.value)}
            placeholder="Например: dispatcher"
            required
          />
          {errors.login && <span className="form__error">{errors.login}</span>}
        </label>
        <label className="login-page__field">
          <span>Пароль</span>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="Например: password"
            required
          />
          {errors.password && <span className="form__error">{errors.password}</span>}
        </label>
        <button type="submit">Войти</button>
      </form>
    </div>
  );
}
