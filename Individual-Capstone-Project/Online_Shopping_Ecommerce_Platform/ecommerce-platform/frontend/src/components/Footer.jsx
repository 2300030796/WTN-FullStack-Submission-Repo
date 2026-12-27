import React from 'react';
import { Link } from 'react-router-dom';
import { ShoppingBag, ShieldCheck, Truck, CreditCard, RefreshCw } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-navy-900 text-slate-300 mt-16 border-t border-white/10">
      <div className="border-b border-white/10">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
          <div className="flex items-center gap-3">
            <Truck className="text-brand-500 shrink-0" size={22} />
            <div><p className="font-semibold text-white">Fast Delivery</p><p className="text-xs text-slate-400">Free above ₹999</p></div>
          </div>
          <div className="flex items-center gap-3">
            <ShieldCheck className="text-emerald-400 shrink-0" size={22} />
            <div><p className="font-semibold text-white">JWT Secured</p><p className="text-xs text-slate-400">Role-based protection</p></div>
          </div>
          <div className="flex items-center gap-3">
            <CreditCard className="text-indigo-400 shrink-0" size={22} />
            <div><p className="font-semibold text-white">Flexible Payments</p><p className="text-xs text-slate-400">UPI, Card &amp; COD</p></div>
          </div>
          <div className="flex items-center gap-3">
            <RefreshCw className="text-amber-400 shrink-0" size={22} />
            <div><p className="font-semibold text-white">Easy Tracking</p><p className="text-xs text-slate-400">6-stage live updates</p></div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 grid grid-cols-1 md:grid-cols-4 gap-8">
        <div className="md:col-span-2">
          <div className="flex items-center gap-2 mb-3">
            <div className="w-8 h-8 rounded-lg bg-brand-500 flex items-center justify-center">
              <ShoppingBag size={18} className="text-white" />
            </div>
            <span className="text-lg font-extrabold text-white">Nova<span className="text-brand-500">Kart</span></span>
          </div>
          <p className="text-sm text-slate-400 max-w-md leading-relaxed">
            Full-stack modular microservices e-commerce platform built with React.js, Spring Boot 3, Java 21,
            Spring Security JWT, MySQL 8, and optional Apache Kafka event streaming.
          </p>
        </div>

        <div>
          <h4 className="text-sm font-bold text-white uppercase tracking-wider mb-3">Shop</h4>
          <ul className="space-y-2 text-sm">
            <li><Link to="/products" className="hover:text-brand-400 transition">All Products</Link></li>
            <li><Link to="/products?category=electronics" className="hover:text-brand-400 transition">Electronics</Link></li>
            <li><Link to="/products?category=audio-accessories" className="hover:text-brand-400 transition">Audio &amp; Accessories</Link></li>
            <li><Link to="/products?category=fashion" className="hover:text-brand-400 transition">Fashion</Link></li>
          </ul>
        </div>

        <div>
          <h4 className="text-sm font-bold text-white uppercase tracking-wider mb-3">Account &amp; Help</h4>
          <ul className="space-y-2 text-sm">
            <li><Link to="/orders" className="hover:text-brand-400 transition">My Orders</Link></li>
            <li><Link to="/track-order" className="hover:text-brand-400 transition">Track Order</Link></li>
            <li><Link to="/wishlist" className="hover:text-brand-400 transition">Wishlist</Link></li>
            <li><Link to="/profile" className="hover:text-brand-400 transition">Customer Profile</Link></li>
          </ul>
        </div>
      </div>

      <div className="border-t border-white/10 py-4 text-center text-xs text-slate-500">
        © {new Date().getFullYear()} NovaKart E-Commerce Platform · Academic Full-Stack Project
      </div>
    </footer>
  );
}
