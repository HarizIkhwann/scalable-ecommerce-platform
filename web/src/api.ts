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

async function get<T>(path: string, signal: AbortSignal): Promise<T> {
  const response = await fetch(path, { signal });
  if (!response.ok) throw new Error(`Request failed: ${response.status}`);
  return (await response.json()) as T;
}

export const fetchCategories = (signal: AbortSignal) => get<Category[]>('/api/categories', signal);

export function fetchProducts(
  { category, q, page }: { category: string; q: string; page: number },
  signal: AbortSignal,
) {
  const params = new URLSearchParams({ category, q, page: String(page) });
  return get<ProductPage>(`/api/products?${params}`, signal);
}
