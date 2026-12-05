import React, { createContext, useContext, useEffect, useState, ReactNode } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { AuthAPI } from '../api/client';
import { User as UserType } from '../types';

interface AuthContextType {
  user: UserType | null;
  token: string | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: { name: string; email: string; password: string; role: string }) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider = ({ children }: AuthProviderProps) => {
  const [user, setUser] = useState<UserType | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const bootstrap = async () => {
      const storedToken = await AsyncStorage.getItem('token');
      const storedRole = await AsyncStorage.getItem('userRole');
      const storedUserId = await AsyncStorage.getItem('userId');

      if (storedToken) {
        setToken(storedToken);
        if (storedRole && storedUserId) {
          setUser({
            id: parseInt(storedUserId, 10),
            name: '',
            email: '',
            role: storedRole as any,
            createdAt: '',
            updatedAt: ''
          });
        }
        try {
          const me = await AuthAPI.getCurrentUser();
          setUser(me);
        } catch {}
      }
      setLoading(false);
    };
    bootstrap();
  }, []);

  const login = async (email: string, password: string) => {
    const res = await AuthAPI.login(email, password);
    await AsyncStorage.setItem('token', res.token);
    await AsyncStorage.setItem('userRole', res.role);
    await AsyncStorage.setItem('userId', String(res.userId));
    setToken(res.token);
    setUser({
      id: res.userId,
      name: '',
      email: email,
      role: res.role,
      createdAt: '',
      updatedAt: ''
    });
  };

  const register = async (data: { name: string; email: string; password: string; role: string }) => {
    const res = await AuthAPI.register(data);
    await AsyncStorage.setItem('token', res.token);
    await AsyncStorage.setItem('userRole', res.role);
    await AsyncStorage.setItem('userId', String(res.userId));
    setToken(res.token);
    setUser({
      id: res.userId,
      name: data.name,
      email: data.email,
      role: data.role as any,
      createdAt: '',
      updatedAt: ''
    });
  };

  const logout = async () => {
    try {
      await AuthAPI.logout();
    } catch {}
    await AsyncStorage.removeItem('token');
    await AsyncStorage.removeItem('userRole');
    await AsyncStorage.removeItem('userId');
    setToken(null);
    setUser(null);
  };

  const refreshUser = async () => {
    try {
      const me = await AuthAPI.getCurrentUser();
      setUser(me);
    } catch {}
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, refreshUser }}>
      {children}
    </AuthContext.Provider>
  );
};
