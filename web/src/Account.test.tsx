import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { App } from './App';

const aina = { email: 'aina@example.com', role: 'CUSTOMER' };
const blankProfile = {
  name: '',
  phone: '',
  addressLine1: '',
  addressLine2: '',
  city: '',
  state: '',
  postcode: '',
};

type Reply = [status: number, body?: unknown];

function stubApi(replies: Record<string, Reply>) {
  const fetch = vi.fn(async (url: string, init?: RequestInit) => {
    const [status, body] = replies[`${init?.method ?? 'GET'} ${url}`] ?? [200, []];
    return new Response(body === undefined ? null : JSON.stringify(body), { status });
  });
  vi.stubGlobal('fetch', fetch);
  return fetch;
}

function visit(path: string) {
  window.history.pushState({}, '', path);
  render(<App />);
}

function type(label: string, value: string) {
  fireEvent.change(screen.getByLabelText(label), { target: { value } });
}

beforeEach(() => {
  document.cookie = 'XSRF-TOKEN=token-123';
});

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

test('asks a visitor to sign in, then returns them to the page they wanted', async () => {
  const fetch = stubApi({
    'GET /api/auth/me': [401],
    'POST /api/auth/login': [200, aina],
    'GET /api/profile': [200, blankProfile],
  });
  visit('/profile');
  await screen.findByRole('heading', { name: 'Sign in' });
  type('Email', 'aina@example.com');
  type('Password', 'correct-horse');
  fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));

  expect(await screen.findByRole('heading', { name: 'Your profile' })).toBeTruthy();
  const login = fetch.mock.calls.find(([url]) => url === '/api/auth/login');
  expect(new Headers(login?.[1]?.headers).get('X-XSRF-TOKEN')).toBe('token-123');
});

test('does not follow a return address that leaves the shop', async () => {
  stubApi({ 'GET /api/auth/me': [401], 'POST /api/auth/login': [200, aina] });
  visit('/sign-in?next=//evil.example');
  await screen.findByRole('heading', { name: 'Sign in' });
  type('Email', 'aina@example.com');
  type('Password', 'correct-horse');
  fireEvent.click(screen.getByRole('button', { name: 'Sign in' }));
  await screen.findByRole('button', { name: 'Sign out' });
  expect(window.location.pathname).toBe('/');
});

test('shows why registration was refused', async () => {
  stubApi({
    'GET /api/auth/me': [401],
    'POST /api/auth/register': [409, { detail: 'Email already registered' }],
  });
  visit('/register');
  await screen.findByRole('heading', { name: 'Create an account' });
  type('Email', 'aina@example.com');
  type('Password', 'correct-horse');
  fireEvent.click(screen.getByRole('button', { name: 'Create account' }));
  expect((await screen.findByRole('alert')).textContent).toContain('Email already registered');
  expect(screen.getByRole('link', { name: 'Sign in instead' })).toBeTruthy();
});

test('names the profile field that is wrong', async () => {
  stubApi({
    'GET /api/auth/me': [200, aina],
    'GET /api/profile': [200, blankProfile],
    'PUT /api/profile': [400, { detail: 'Invalid', errors: { postcode: 'must be 5 digits' } }],
  });
  visit('/profile');
  await screen.findByRole('heading', { name: 'Your profile' });
  fireEvent.submit(screen.getByRole('form', { name: 'Profile' }));
  expect(await screen.findByText('must be 5 digits')).toBeTruthy();
});

test('sends a customer whose session ended back to sign in', async () => {
  stubApi({ 'GET /api/auth/me': [200, aina], 'GET /api/profile': [401] });
  visit('/profile');
  expect(await screen.findByRole('heading', { name: 'Sign in' })).toBeTruthy();
});
