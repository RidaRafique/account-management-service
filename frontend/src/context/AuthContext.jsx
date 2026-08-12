import { createContext, useContext, useEffect, useState } from 'react';

const STORAGE_KEY = 'ams.session';
const TOKEN_KEY = 'ams.token';

const storage = sessionStorage;

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = storage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  });

  useEffect(() => {
    if (user) {
      storage.setItem(STORAGE_KEY, JSON.stringify(user));
    } else {
      storage.removeItem(STORAGE_KEY);
      storage.removeItem(TOKEN_KEY);
    }
  }, [user]);

  function loginAs(sessionUser) {
    if (!sessionUser) return;
    const { token, ...userWithoutToken } = sessionUser;
    if (token) storage.setItem(TOKEN_KEY, token);
    setUser(userWithoutToken);
  }

  function logout() {
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loginAs, logout }}>{children}</AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}

export { TOKEN_KEY };
