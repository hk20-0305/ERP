import React from 'react';
import { Navigate } from 'react-router-dom';

/**
 * Wraps routes that require authentication.
 * Checks localStorage directly (no context needed here) to avoid
 * rendering the auth shell before the token check completes.
 */
const PrivateRoute = ({ children }) => {
  const token = localStorage.getItem('token');

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  // Basic expiry check without decoding the full payload
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    if (payload.exp && Date.now() >= payload.exp * 1000) {
      localStorage.removeItem('token');
      return <Navigate to="/login" replace />;
    }
  } catch {
    localStorage.removeItem('token');
    return <Navigate to="/login" replace />;
  }

  return children;
};

export default PrivateRoute;
