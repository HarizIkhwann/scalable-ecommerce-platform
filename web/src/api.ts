import { request } from './http';

export interface Category {
  slug: string;
  name: string;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  priceSen: number;
  inStock: boolean;
  category: string;
  imagePath: string;
}

export interface ProductPage {
  items: Product[];
  total: number;
  pageSize: number;
}

export const fetchCategories = (signal: AbortSignal) => request<Category[]>('/api/categories', { signal });

export function fetchProducts(
  { category, q, page }: { category: string; q: string; page: number },
  signal: AbortSignal,
) {
  const params = new URLSearchParams({ category, q, page: String(page) });
  return request<ProductPage>(`/api/products?${params}`, { signal });
}

export interface User {
  email: string;
  role: 'CUSTOMER' | 'ADMIN';
}

export interface Profile {
  name: string;
  phone: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  postcode: string;
}

export const fetchMe = () => request<User>('/api/auth/me');

export const signIn = (email: string, password: string) =>
  request<User>('/api/auth/login', { method: 'POST', body: { email, password } });

export const register = (email: string, password: string) =>
  request<User>('/api/auth/register', { method: 'POST', body: { email, password } });

export const signOut = () => request<void>('/api/auth/logout', { method: 'POST' });

export const fetchProfile = (signal: AbortSignal) => request<Profile>('/api/profile', { signal });

export const saveProfile = (profile: Profile) =>
  request<Profile>('/api/profile', { method: 'PUT', body: profile });
