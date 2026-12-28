import { useState, type FormEvent } from 'react';
import { Link, Navigate, useSearchParams } from 'react-router';
import { register, signIn } from './api';
import { returnPath, useAuth } from './auth';
import { ApiError } from './http';

export function CredentialsPage({ mode }: { mode: 'sign-in' | 'register' }) {
  const { user, setUser } = useAuth();
  const [search] = useSearchParams();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<ApiError | null>(null);
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to={returnPath(search.get('next'))} replace />;

  const registering = mode === 'register';
  const keepNext = search.size > 0 ? `?${search}` : '';

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      setUser(await (registering ? register : signIn)(email, password));
    } catch (failure) {
      setError(failure instanceof ApiError ? failure : new ApiError(0, 'The shop is not reachable.'));
      setBusy(false);
    }
  }

  return (
    <form className="panel" onSubmit={submit}>
      <h2>{registering ? 'Create an account' : 'Sign in'}</h2>
      {error && (
        <p role="alert">
          {error.message}{' '}
          {registering && error.status === 409 && (
            <Link to={`/sign-in${keepNext}`}>Sign in instead</Link>
          )}
        </p>
      )}
      <label>
        Email
        <input
          type="email"
          required
          maxLength={254}
          autoComplete="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
        />
      </label>
      <label>
        Password
        <input
          type="password"
          required
          minLength={registering ? 8 : undefined}
          maxLength={72}
          autoComplete={registering ? 'new-password' : 'current-password'}
          value={password}
          onChange={(e) => setPassword(e.target.value)}
        />
      </label>
      <button disabled={busy}>{registering ? 'Create account' : 'Sign in'}</button>
      <p>
        {registering ? (
          <Link to={`/sign-in${keepNext}`}>I already have an account</Link>
        ) : (
          <Link to={`/register${keepNext}`}>Create an account</Link>
        )}
      </p>
    </form>
  );
}
