import { useEffect, useState } from 'react';
import { BrowserRouter, Link, Route, Routes } from 'react-router';
import { fetchMe, signOut, type User } from './api';
import { AuthContext } from './auth';
import { CredentialsPage } from './CredentialsPage';
import { ProfilePage } from './ProfilePage';
import { Shop } from './Shop';

export function App() {
  const [user, setUser] = useState<User | null>();

  useEffect(() => {
    fetchMe()
      .then(setUser)
      .catch(() => setUser(null));
  }, []);

  return (
    <AuthContext.Provider value={{ user, setUser }}>
      <BrowserRouter>
        <header>
          <div>
            <h1>
              <Link to="/">Kedai</Link>
            </h1>
            <p>A small demo shop</p>
          </div>
          <nav aria-label="Account">
            {user === null && <Link to="/sign-in">Sign in</Link>}
            {user?.role === 'CUSTOMER' && <Link to="/profile">Profile</Link>}
            {user && (
              <button
                onClick={() => {
                  signOut()
                    .then(() => setUser(null))
                    .catch(() => {});
                }}
              >
                Sign out
              </button>
            )}
          </nav>
        </header>
        <main>
          <Routes>
            <Route path="/sign-in" element={<CredentialsPage mode="sign-in" />} />
            <Route path="/register" element={<CredentialsPage mode="register" />} />
            <Route path="/profile" element={<ProfilePage />} />
            <Route path="*" element={<Shop />} />
          </Routes>
        </main>
      </BrowserRouter>
    </AuthContext.Provider>
  );
}
