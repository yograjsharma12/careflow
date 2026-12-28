import { createContext, use, useCallback, useMemo, useState } from 'react';
import { createApi, login as sendLogin } from '../api/client.js';

const AuthContext = createContext(null);
const STORAGE_KEY = 'careflow-user';

// sessionStorage survives a page refresh, and is cleared when the tab is closed.
function readSavedUser() {
  try {
    return JSON.parse(sessionStorage.getItem(STORAGE_KEY));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readSavedUser);
  const [notice, setNotice] = useState('');

  const login = useCallback(async (email, password) => {
    const { token, name, role } = await sendLogin(email, password);
    const loggedIn = { token, name, role };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(loggedIn));
    setNotice('');
    setUser(loggedIn);
  }, []);

  const logout = useCallback((message = '') => {
    sessionStorage.removeItem(STORAGE_KEY);
    setNotice(message);
    setUser(null);
  }, []);

  const value = useMemo(
    () => ({ user, notice, login, logout, api: user && createApi(user.token) }),
    [user, notice, login, logout],
  );

  return <AuthContext value={value}>{children}</AuthContext>;
}

export function useAuth() {
  return use(AuthContext);
}
