import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight, Laptop, Headphones, Shirt, Home, Dumbbell, BookOpen,
  Package, Sparkles, TrendingUp, ShieldCheck, Truck, Zap,
} from 'lucide-react';
import { CategoryAPI, ProductAPI } from '../api/client';
import ProductCard from '../components/ProductCard';
import Loader from '../components/Loader';

const CATEGORY_ICONS = { Laptop, Headphones, Shirt, Home, Dumbbell, BookOpen, Package };

export default function HomePage() {
  const [categories, setCategories] = useState([]);
  const [featured, setFeatured] = useState([]);
  const [trending, setTrending] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const [catRes, featRes, trendRes] = await Promise.all([
          CategoryAPI.list(),
          ProductAPI.list({ featured: true }),
          ProductAPI.list({ trending: true }),
        ]);
        setCategories(catRes.data.data || []);
        setFeatured(featRes.data.data || []);
        setTrending(trendRes.data.data || []);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading) return <Loader label="Loading NovaKart storefront..." />;

  return (
    <div className="space-y-14">
      {/* Hero Promotional Banner */}
      <section className="relative overflow-hidden bg-gradient-to-br from-navy-900 via-slate-900 to-indigo-950 text-white">
        <div className="absolute -top-24 -right-24 w-96 h-96 rounded-full bg-brand-500/20 blur-3xl" />
        <div className="absolute -bottom-24 -left-24 w-96 h-96 rounded-full bg-indigo-500/25 blur-3xl" />
        <div className="relative max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14 sm:py-20 grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
          <div className="lg:col-span-7 space-y-6">
            <span className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-white/10 border border-white/15 text-xs font-semibold text-amber-300 backdrop-blur">
              <Zap size={14} className="fill-amber-300" /> Mega Tech &amp; Lifestyle Festival · Up to 35% Off
            </span>
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold tracking-tight leading-[1.08]">
              Shop Smarter.<br />
              Delivered <span className="text-transparent bg-clip-text bg-gradient-to-r from-brand-500 to-amber-300">Faster.</span>
            </h1>
            <p className="text-base sm:text-lg text-slate-300 max-w-xl leading-relaxed">
              Discover flagship laptops, studio audio, wireless gear, fashion, and smart home essentials — powered by
              live inventory tracking, simulated UPI/Card/COD checkout, and 6-stage order tracking.
            </p>
            <div className="flex flex-wrap gap-3 pt-1">
              <Link
                to="/products"
                className="inline-flex items-center gap-2 px-6 py-3.5 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold shadow-lg shadow-brand-500/30 transition"
              >
                Explore Products <ArrowRight size={18} />
              </Link>
              <Link
                to="/track-order"
                className="inline-flex items-center gap-2 px-6 py-3.5 rounded-xl bg-white/10 hover:bg-white/20 text-white font-semibold border border-white/15 transition"
              >
                <Truck size={18} /> Track an Order
              </Link>
            </div>
            <div className="flex flex-wrap gap-6 pt-4 text-xs sm:text-sm text-slate-300">
              <span className="flex items-center gap-1.5"><ShieldCheck size={16} className="text-emerald-400" /> Secure JWT Checkout</span>
              <span className="flex items-center gap-1.5"><Truck size={16} className="text-brand-400" /> Free Delivery ₹999+</span>
              <span className="flex items-center gap-1.5"><Sparkles size={16} className="text-indigo-400" /> Live Stock Sync</span>
            </div>
          </div>

          {/* Showcase Trio (Case Study Products) */}
          <div className="lg:col-span-5 grid grid-cols-2 gap-4">
            <Link to="/products?q=Laptop" className="col-span-2 group bg-white/10 backdrop-blur-md border border-white/15 rounded-2xl p-4 flex items-center gap-4 hover:bg-white/15 transition">
              <img src="/images/products/laptop.svg" alt="NovaBook Pro 15 Laptop" className="w-24 h-20 object-cover rounded-xl bg-white" />
              <div>
                <p className="text-xs font-semibold text-amber-300 uppercase">Flagship Deal</p>
                <p className="font-bold text-white group-hover:text-brand-400 transition">NovaBook Pro 15</p>
                <p className="text-sm text-slate-300">Starting ₹64,999</p>
              </div>
            </Link>
            <Link to="/products?q=Headphones" className="group bg-white/10 backdrop-blur-md border border-white/15 rounded-2xl p-4 hover:bg-white/15 transition">
              <img src="/images/products/headphones.svg" alt="SoundPulse Headphones" className="w-full h-24 object-cover rounded-xl bg-white mb-2" />
              <p className="text-sm font-bold text-white">SoundPulse ANC</p>
              <p className="text-xs text-slate-300">₹4,999</p>
            </Link>
            <Link to="/products?q=Mouse" className="group bg-white/10 backdrop-blur-md border border-white/15 rounded-2xl p-4 hover:bg-white/15 transition">
              <img src="/images/products/mouse.svg" alt="GlidePro Wireless Mouse" className="w-full h-24 object-cover rounded-xl bg-white mb-2" />
              <p className="text-sm font-bold text-white">GlidePro Mouse</p>
              <p className="text-xs text-slate-300">₹1,299</p>
            </Link>
          </div>
        </div>
      </section>

      {/* Categories */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between mb-6">
          <div>
            <p className="text-xs font-bold uppercase tracking-widest text-brand-600 mb-1">Browse by Department</p>
            <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">Shop by Category</h2>
          </div>
          <Link to="/products" className="text-sm font-semibold text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1">
            View all <ArrowRight size={15} />
          </Link>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4">
          {categories.map((cat) => {
            const Icon = CATEGORY_ICONS[cat.icon] || Package;
            return (
              <Link
                key={cat.id}
                to={`/products?category=${encodeURIComponent(cat.slug)}`}
                className="group bg-white rounded-2xl p-5 border border-slate-200/80 hover:border-brand-500 hover:shadow-lg transition-all text-center flex flex-col items-center gap-3"
              >
                <div className="w-12 h-12 rounded-xl bg-slate-100 group-hover:bg-brand-50 text-navy-900 group-hover:text-brand-600 flex items-center justify-center transition">
                  <Icon size={24} />
                </div>
                <span className="text-sm font-semibold text-slate-800 group-hover:text-brand-600 transition">
                  {cat.name}
                </span>
              </Link>
            );
          })}
        </div>
      </section>

      {/* Featured Products */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between mb-6">
          <div>
            <p className="text-xs font-bold uppercase tracking-widest text-indigo-600 mb-1 inline-flex items-center gap-1">
              <Sparkles size={13} /> Handpicked
            </p>
            <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">Featured Products</h2>
          </div>
          <Link to="/products?featured=true" className="text-sm font-semibold text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1">
            See all <ArrowRight size={15} />
          </Link>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {featured.slice(0, 8).map((p) => (
            <ProductCard key={p.id} product={p} />
          ))}
        </div>
      </section>

      {/* Mid Promotional Banner */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="rounded-3xl bg-gradient-to-r from-indigo-600 via-violet-600 to-brand-500 p-8 sm:p-12 text-white flex flex-col md:flex-row items-center justify-between gap-6 shadow-xl">
          <div className="space-y-2 text-center md:text-left">
            <p className="text-xs uppercase font-bold tracking-widest text-amber-200">Workstation Bundle Idea</p>
            <h3 className="text-2xl sm:text-3xl font-extrabold">Laptop + ANC Headphones + Wireless Mouse</h3>
            <p className="text-indigo-100 text-sm sm:text-base max-w-xl">
              Try our complete end-to-end checkout workflow: add all three essentials to your cart, complete simulated
              UPI or Card payment, and track delivery progress live.
            </p>
          </div>
          <Link
            to="/products"
            className="shrink-0 px-6 py-3.5 rounded-xl bg-white text-navy-900 hover:bg-slate-100 font-bold shadow-md transition inline-flex items-center gap-2"
          >
            Start Shopping <ArrowRight size={18} />
          </Link>
        </div>
      </section>

      {/* Trending Products */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between mb-6">
          <div>
            <p className="text-xs font-bold uppercase tracking-widest text-brand-600 mb-1 inline-flex items-center gap-1">
              <TrendingUp size={13} /> Popular Right Now
            </p>
            <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">Trending Products</h2>
          </div>
          <Link to="/products?trending=true" className="text-sm font-semibold text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1">
            Browse all <ArrowRight size={15} />
          </Link>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {trending.slice(0, 8).map((p) => (
            <ProductCard key={p.id} product={p} />
          ))}
        </div>
      </section>
    </div>
  );
}
