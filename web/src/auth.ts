import { createContext, useContext } from 'react';
import type { User } from './api';

interface Auth {
  /** undefined while still finding out, null when signed out. */
  user: User | null | undefined;
  setUser: (user: User | null) => void;
}

export const AuthContext = createContext<Auth>({ user: undefined, setUser: () => {} });

export const useAuth = () => useContext(AuthContext);

/** Only paths inside the shop may be returned to after signing in. */
export function returnPath(next: string | null): string {
  return next && /^\/(?![/\\])/.test(next) ? next : '/';
}
