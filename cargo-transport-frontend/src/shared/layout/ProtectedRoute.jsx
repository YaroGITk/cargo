import React from 'react';
import { Navigate } from 'react-router-dom';
import { readAuth } from '../api/authStorage';

export function ProtectedRoute({ allowedRoles, children }) {
  const auth = readAuth();
  if (!auth?.token) {
    return <Navigate to="/login" replace />;
  }
  if (allowedRoles && !allowedRoles.includes(auth.role)) {
    return <Navigate to="/login" replace />;
  }
  return children;
}
