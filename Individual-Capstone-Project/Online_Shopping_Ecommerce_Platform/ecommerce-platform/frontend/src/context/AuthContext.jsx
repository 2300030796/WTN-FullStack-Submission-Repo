import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { AuthAPI } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('novakart_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('novakart_token'));
  const [loading, setLoading] = useState(!!localStorage.getItem('novakart_token'));

  const logout = useCallback(() => {
    localStorage.removeItem('novakart_token');
    localStorage.removeItem('novakart_user');
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    const verify = async () => {
      if (!token) {
        setLoading(false);
        return;
      }
      try {
        const res = await AuthAPI.me();
        const u = res.data.data;
        setUser(u);
        localStorage.setItem('novakart_user', JSON.stringify(u));
      } catch {
        logout();
      } finally {
        setLoading(false);
      }
    };
    verify();
  }, [token, logout]);

  const setSession = (newToken, newUser) => {
    localStorage.setItem('novakart_token', newToken);
    localStorage.setItem('novakart_user', JSON.stringify(newUser));
    setToken(newToken);
    setUser(newUser);
  };

  const login = async (email, password) => {
    const res = await AuthAPI.login({ email, password });
    const { token: t, user: u } = res.data.data;
    setSession(t, u);
    return u;
  };

  const register = async (payload) => {
    const res = await AuthAPI.register(payload);
    const { token: t, user: u } = res.data.data;
    setSession(t, u);
    return u;
  };

  const refreshUser = async () => {
    const res = await AuthAPI.me();
    const u = res.data.data;
    setUser(u);
    localStorage.setItem('novakart_user', JSON.stringify(u));
    return u;
  };

  const isAuthenticated = !!user && !!token;
  const isAdmin = user?.role === 'ROLE_ADMIN';

  return (
    <AuthContext.Provider value={{ user, token, loading, isAuthenticated, isAdmin, login, register, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
