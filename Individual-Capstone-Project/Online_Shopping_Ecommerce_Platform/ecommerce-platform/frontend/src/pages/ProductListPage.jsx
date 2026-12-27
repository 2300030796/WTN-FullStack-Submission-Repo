import React, { useEffect, useState, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Search, SlidersHorizontal, RotateCcw, PackageOpen } from 'lucide-react';
import { CategoryAPI, ProductAPI } from '../api/client';
import ProductCard from '../components/ProductCard';
import Loader from '../components/Loader';

export default function ProductListPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  const [query, setQuery] = useState(searchParams.get('q') || '');
  const [categorySlug, setCategorySlug] = useState(searchParams.get('category') || '');
  const [minPrice, setMinPrice] = useState(searchParams.get('minPrice') || '');
  const [maxPrice, setMaxPrice] = useState(searchParams.get('maxPrice') || '');
  const [sortBy, setSortBy] = useState(searchParams.get('sort') || 'featured');
  const [featuredOnly, setFeaturedOnly] = useState(searchParams.get('featured') === 'true');
  const [trendingOnly, setTrendingOnly] = useState(searchParams.get('trending') === 'true');

  useEffect(() => {
    CategoryAPI.list().then((res) => setCategories(res.data.data || []));
  }, []);

  useEffect(() => {
    setQuery(searchParams.get('q') || '');
    setCategorySlug(searchParams.get('category') || '');
    setFeaturedOnly(searchParams.get('featured') === 'true');
    setTrendingOnly(searchParams.get('trending') === 'true');
  }, [searchParams]);

  const fetchProducts = useCallback(async () => {
    setLoading(true);
    try {
      const params = {};
      if (query.trim()) params.q = query.trim();
      if (categorySlug) params.category = categorySlug;
      if (minPrice) params.minPrice = minPrice;
      if (maxPrice) params.maxPrice = maxPrice;
      if (featuredOnly) params.featured = true;
      if (trendingOnly) params.trending = true;
      if (sortBy) params.sort = sortBy;

      const res = await ProductAPI.list(params);
      setProducts(res.data.data || []);
    } finally {
      setLoading(false);
    }
  }, [query, categorySlug, minPrice, maxPrice, featuredOnly, trendingOnly, sortBy]);

  useEffect(() => {
    const t = setTimeout(fetchProducts, 180);
    return () => clearTimeout(t);
  }, [fetchProducts]);

  const clearFilters = () => {
    setQuery('');
    setCategorySlug('');
    setMinPrice('');
    setMaxPrice('');
    setSortBy('featured');
    setFeaturedOnly(false);
    setTrendingOnly(false);
    setSearchParams({});
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4 mb-6">
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900">
            {categorySlug
              ? categories.find((c) => c.slug === categorySlug)?.name || 'Products'
              : query
                ? `Results for "${query}"`
                : 'All Products'}
          </h1>
          <p className="text-sm text-slate-500 mt-1">
            Showing <span className="font-semibold text-slate-800">{products.length}</span> product{products.length !== 1 ? 's' : ''}
          </p>
        </div>

        <div className="flex items-center gap-3">
          <label className="text-xs font-semibold text-slate-500 uppercase tracking-wide">Sort by</label>
          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value)}
            className="h-10 py-0 leading-10 px-3 rounded-xl border border-slate-300 bg-white text-sm font-medium focus:outline-none focus:ring-2 focus:ring-brand-500"
          >
            <option value="featured">Featured</option>
            <option value="price_asc">Price: Low to High</option>
            <option value="price_desc">Price: High to Low</option>
            <option value="rating">Top Rated</option>
            <option value="newest">Newest</option>
          </select>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Filters Sidebar */}
        <aside className="lg:col-span-3 space-y-5">
          <div className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm space-y-5 sticky top-24">
            <div className="flex items-center justify-between">
              <h2 className="font-bold text-slate-900 inline-flex items-center gap-2">
                <SlidersHorizontal size={17} className="text-brand-500" /> Filters
              </h2>
              <button
                onClick={clearFilters}
                className="text-xs font-semibold text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1"
              >
                <RotateCcw size={13} /> Reset
              </button>
            </div>

            {/* Search */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">Search</label>
              <div className="relative">
                <Search size={15} className="absolute left-3 top-3 text-slate-400" />
                <input
                  type="text"
                  value={query}
                  onChange={(e) => setQuery(e.target.value)}
                  placeholder="Product name or brand"
                  className="w-full h-10 pl-9 pr-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
            </div>

            {/* Category */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">Category</label>
              <div className="space-y-1">
                <button
                  onClick={() => setCategorySlug('')}
                  className={`w-full text-left px-3 py-2 rounded-lg text-sm font-medium transition ${
                    !categorySlug ? 'bg-navy-900 text-white' : 'text-slate-700 hover:bg-slate-100'
                  }`}
                >
                  All Categories
                </button>
                {categories.map((cat) => (
                  <button
                    key={cat.id}
                    onClick={() => setCategorySlug(cat.slug)}
                    className={`w-full text-left px-3 py-2 rounded-lg text-sm font-medium transition ${
                      categorySlug === cat.slug ? 'bg-navy-900 text-white' : 'text-slate-700 hover:bg-slate-100'
                    }`}
                  >
                    {cat.name}
                  </button>
                ))}
              </div>
            </div>

            {/* Price Range */}
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">Price Range (₹)</label>
              <div className="grid grid-cols-2 gap-2">
                <input
                  type="number"
                  min="0"
                  placeholder="Min"
                  value={minPrice}
                  onChange={(e) => setMinPrice(e.target.value)}
                  className="h-10 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
                <input
                  type="number"
                  min="0"
                  placeholder="Max"
                  value={maxPrice}
                  onChange={(e) => setMaxPrice(e.target.value)}
                  className="h-10 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
            </div>

            {/* Toggles */}
            <div className="space-y-2 pt-2 border-t border-slate-100">
              <label className="flex items-center gap-2 text-sm text-slate-700 cursor-pointer">
                <input
                  type="checkbox"
                  checked={featuredOnly}
                  onChange={(e) => setFeaturedOnly(e.target.checked)}
                  className="rounded text-brand-500 focus:ring-brand-500"
                />
                Featured only
              </label>
              <label className="flex items-center gap-2 text-sm text-slate-700 cursor-pointer">
                <input
                  type="checkbox"
                  checked={trendingOnly}
                  onChange={(e) => setTrendingOnly(e.target.checked)}
                  className="rounded text-brand-500 focus:ring-brand-500"
                />
                Trending only
              </label>
            </div>
          </div>
        </aside>

        {/* Product Grid */}
        <div className="lg:col-span-9">
          {loading ? (
            <Loader label="Searching catalog..." />
          ) : products.length === 0 ? (
            <div className="bg-white rounded-3xl border border-slate-200 p-16 text-center">
              <PackageOpen size={48} className="mx-auto text-slate-300 mb-3" />
              <h3 className="text-xl font-bold text-slate-800">No products match your filters</h3>
              <p className="text-sm text-slate-500 mt-1 mb-5">Try adjusting your search keywords or price range.</p>
              <button
                onClick={clearFilters}
                className="px-5 py-2.5 rounded-xl bg-navy-900 text-white text-sm font-semibold hover:bg-brand-500 transition"
              >
                Reset All Filters
              </button>
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-5">
              {products.map((p) => (
                <ProductCard key={p.id} product={p} />
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
