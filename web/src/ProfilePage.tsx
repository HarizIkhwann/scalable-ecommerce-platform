import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Navigate, useLocation } from 'react-router';
import { fetchProfile, saveProfile, type Profile } from './api';
import { useAuth } from './auth';
import { ApiError } from './http';

const STATES = [
  'Johor', 'Kedah', 'Kelantan', 'Melaka', 'Negeri Sembilan', 'Pahang', 'Perak', 'Perlis',
  'Pulau Pinang', 'Sabah', 'Sarawak', 'Selangor', 'Terengganu', 'Kuala Lumpur', 'Labuan',
  'Putrajaya',
];

const FIELDS: { key: keyof Profile; label: string; max: number; required: boolean }[] = [
  { key: 'name', label: 'Name', max: 100, required: true },
  { key: 'phone', label: 'Phone (optional)', max: 20, required: false },
  { key: 'addressLine1', label: 'Address line 1', max: 200, required: true },
  { key: 'addressLine2', label: 'Address line 2 (optional)', max: 200, required: false },
  { key: 'city', label: 'City', max: 100, required: true },
  { key: 'postcode', label: 'Postcode', max: 5, required: true },
];

export function ProfilePage() {
  const { user, setUser } = useAuth();
  const location = useLocation();
  const [profile, setProfile] = useState<Profile | null>(null);
  const [error, setError] = useState<ApiError | null>(null);
  const [saved, setSaved] = useState(false);
  const signedIn = Boolean(user);

  const fail = useCallback(
    (failure: unknown) => {
      if (failure instanceof ApiError && failure.status === 401) setUser(null);
      else setError(failure instanceof ApiError ? failure : new ApiError(0, 'The shop is not reachable.'));
    },
    [setUser],
  );

  useEffect(() => {
    if (!signedIn) return;
    const controller = new AbortController();
    fetchProfile(controller.signal)
      .then(setProfile)
      .catch((failure) => {
        if (!controller.signal.aborted) fail(failure);
      });
    return () => controller.abort();
  }, [signedIn, fail]);

  if (user === null) {
    return <Navigate to={`/sign-in?next=${encodeURIComponent(location.pathname)}`} replace />;
  }
  if (!profile) return error ? <p role="alert">{error.message}</p> : <p>Loading…</p>;

  const change = (key: keyof Profile, value: string) => {
    setProfile({ ...profile, [key]: value });
    setSaved(false);
  };

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      setProfile(await saveProfile(profile!));
      setSaved(true);
    } catch (failure) {
      fail(failure);
    }
  }

  return (
    <form className="panel" aria-label="Profile" onSubmit={submit}>
      <h2>Your profile</h2>
      {error && <p role="alert">{error.message}</p>}
      {FIELDS.map(({ key, label, max, required }) => (
        <div key={key}>
          <label>
            {label}
            <input
              maxLength={max}
              required={required}
              value={profile[key]}
              onChange={(e) => change(key, e.target.value)}
            />
          </label>
          {error?.fields[key] && <p className="field-error">{error.fields[key]}</p>}
        </div>
      ))}
      <label>
        State
        <select required value={profile.state} onChange={(e) => change('state', e.target.value)}>
          <option value="">Choose a state</option>
          {STATES.map((state) => (
            <option key={state}>{state}</option>
          ))}
        </select>
      </label>
      {error?.fields.state && <p className="field-error">{error.fields.state}</p>}
      <button>Save</button>
      {saved && <p role="status">Saved.</p>}
    </form>
  );
}
