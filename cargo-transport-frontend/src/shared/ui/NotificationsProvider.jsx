import React, { createContext, useContext, useMemo, useState } from 'react';

const NotificationsContext = createContext(null);

let seq = 1;

export function NotificationsProvider({ children }) {
  const [items, setItems] = useState([]);

  const remove = (id) => setItems((prev) => prev.filter((x) => x.id !== id));

  const push = (type, message) => {
    const id = seq++;
    setItems((prev) => [...prev, { id, type, message }]);
    window.setTimeout(() => remove(id), 4500);
  };

  const api = useMemo(() => ({
    success: (message) => push('success', message),
    error: (message) => push('error', message)
  }), []);

  return (
    <NotificationsContext.Provider value={api}>
      {children}
      <div className="toast-stack">
        {items.map((item) => (
          <div key={item.id} className={`toast toast--${item.type}`}>
            <span>{item.message}</span>
            <button type="button" onClick={() => remove(item.id)}>x</button>
          </div>
        ))}
      </div>
    </NotificationsContext.Provider>
  );
}

export function useNotifications() {
  const value = useContext(NotificationsContext);
  if (!value) {
    throw new Error('useNotifications must be used within NotificationsProvider');
  }
  return value;
}
