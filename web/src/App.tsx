import { useEffect, useState } from 'react';
import { fetchCategories, fetchProducts, type Category, type ProductPage } from './api';
import { formatPrice } from './money';

export function App() {
  const [categories, setCategories] = useState<Category[]>([]);
  const [query, setQuery] = useState({ category: '', q: '', page: 0 });
  const [result, setResult] = useState<ProductPage | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    fetchCategories(controller.signal)
      .then(setCategories)
      .catch(() => {});
    return () => controller.abort();
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    fetchProducts(query, controller.signal)
      .then((page) => {
        setResult(page);
        setFailed(false);
      })
      .catch(() => {
        if (!controller.signal.aborted) setFailed(true);
      });
    return () => controller.abort();
  }, [query]);

  const pages = result ? Math.ceil(result.total / result.pageSize) : 0;

  return (
    <>
      <header>
        <h1>Kedai</h1>
        <p>A small demo shop</p>
      </header>
      <main>
        <form className="filters" onSubmit={(event) => event.preventDefault()}>
          <label>
            Search
            <input
              type="search"
              maxLength={100}
              value={query.q}
              onChange={(event) => setQuery({ ...query, q: event.target.value, page: 0 })}
            />
          </label>
          <label>
            Category
            <select
              value={query.category}
              onChange={(event) => setQuery({ ...query, category: event.target.value, page: 0 })}
            >
              <option value="">All</option>
              {categories.map((category) => (
                <option key={category.slug} value={category.slug}>
                  {category.name}
                </option>
              ))}
            </select>
          </label>
        </form>

        {failed && <p role="alert">The shop is not reachable right now. Try again shortly.</p>}
        {!failed && result?.items.length === 0 && <p>No products match.</p>}

        <ul className="products">
          {result?.items.map((product) => (
            <li key={product.id}>
              <img src={product.imagePath} alt="" width="240" height="180" />
              <h2>{product.name}</h2>
              <p>{product.description}</p>
              <p className="price">{formatPrice(product.priceSen)}</p>
              {!product.inStock && <p className="sold-out">Out of stock</p>}
            </li>
          ))}
        </ul>

        {pages > 1 && (
          <nav aria-label="Pages">
            <button disabled={query.page === 0} onClick={() => setQuery({ ...query, page: query.page - 1 })}>
              Previous
            </button>
            <span>
              Page {query.page + 1} of {pages}
            </span>
            <button
              disabled={query.page + 1 >= pages}
              onClick={() => setQuery({ ...query, page: query.page + 1 })}
            >
              Next
            </button>
          </nav>
        )}
      </main>
    </>
  );
}
