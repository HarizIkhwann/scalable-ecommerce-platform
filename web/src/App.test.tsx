import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import { App } from './App';

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

const mug = {
  id: 1,
  name: 'Ceramic Mug',
  description: 'A mug',
  priceSen: 3500,
  inStock: false,
  category: 'kitchen',
  imagePath: '/images/mug.svg',
};

function stubApi(status = 200) {
  const fetch = vi.fn(async (url: string) => {
    if (url === '/api/auth/me') return new Response(null, { status: 401 });
    const body = url.startsWith('/api/categories')
      ? [{ slug: 'kitchen', name: 'Kitchen' }]
      : { items: [mug], total: 1, pageSize: 20 };
    return new Response(JSON.stringify(body), { status });
  });
  vi.stubGlobal('fetch', fetch);
  return fetch;
}

test('shows each product with its price and stock state', async () => {
  stubApi();
  render(<App />);
  expect(await screen.findByText('Ceramic Mug')).toBeTruthy();
  expect(screen.getByText('RM 35.00')).toBeTruthy();
  expect(screen.getByText('Out of stock')).toBeTruthy();
});

test('asks the catalog for the typed search', async () => {
  const fetch = stubApi();
  render(<App />);
  fireEvent.change(screen.getByLabelText('Search'), { target: { value: 'mug' } });
  await vi.waitFor(() =>
    expect(fetch).toHaveBeenCalledWith('/api/products?category=&q=mug&page=0', expect.anything()),
  );
});

test('says so when the shop cannot be reached', async () => {
  stubApi(503);
  render(<App />);
  expect((await screen.findByRole('alert')).textContent).toContain('not reachable');
});
