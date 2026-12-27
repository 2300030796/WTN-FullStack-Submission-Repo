import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ShoppingBag, Search, ShoppingCart, Heart, User, ShieldCheck,
  Package, LogOut, Menu, X, Truck,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { cart, wishlist } = useCart();
  const navigate = useNavigate();
  const [searchTerm, setSearchTerm] = useState('');
  const [menuOpen, setMenuOpen] = useState(false);

  const handleSearch = (e) => {
    e.preventDefault();
    const q = searchTerm.trim();
    navigate(q ? `/products?q=${encodeURIComponent(q)}` : '/products');
    setMenuOpen(false);
  };

  const handleLogout = () => {
    logout();
    navigate('/');
    setMenuOpen(false);
  };

  return (
    <header className="sticky top-0 z-50 bg-navy-900 text-white shadow-lg border-b border-white/10">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between gap-2 lg:gap-3 h-16 sm:h-[70px]">
          {/* Logo */}
          <Link to="/" className="flex items-center gap-2 shrink-0 group">
            <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-brand-500 to-amber-400 flex items-center justify-center shadow-md shadow-brand-500/30 group-hover:scale-105 transition">
              <ShoppingBag size={20} className="text-white" />
            </div>
            <div>
              <span className="text-lg sm:text-xl font-extrabold tracking-tight">
                Nova<span className="text-brand-500">Kart</span>
              </span>
              <span className="hidden lg:block text-[10px] text-slate-400 -mt-1 tracking-wider uppercase">
                Smart Commerce
              </span>
            </div>
          </Link>

          {/* Search Bar (Desktop) */}
          <form onSubmit={handleSearch} className="hidden md:flex flex-1 min-w-[200px] max-w-md lg:max-w-lg mx-1">
            <div className="relative w-full">
              <input
                type="text"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                placeholder="Search laptops, headphones, mouse..."
                className="w-full h-10 pl-3.5 pr-11 rounded-xl bg-white text-slate-900 text-sm placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-brand-500"
              />
              <button
                type="submit"
                aria-label="Search products"
                className="absolute right-1 top-1 h-8 w-8 rounded-lg bg-brand-500 hover:bg-brand-600 text-white flex items-center justify-center transition"
              >
                <Search size={15} />
              </button>
            </div>
          </form>

          {/* Right Navigation Actions */}
          <div className="hidden md:flex items-center gap-1 shrink-0">
            <Link
              to="/products"
              className="px-2.5 py-2 rounded-lg text-sm font-medium text-slate-200 hover:text-white hover:bg-white/10 transition whitespace-nowrap"
            >
              Products
            </Link>
            <Link
              to="/track-order"
              title="Track Order"
              className="inline-flex items-center gap-1 px-2.5 py-2 rounded-lg text-sm font-medium text-slate-200 hover:text-white hover:bg-white/10 transition whitespace-nowrap"
            >
              <Truck size={16} /> <span className="hidden xl:inline">Track</span>
            </Link>

            {isAdmin && (
              <Link
                to="/admin"
                className="inline-flex items-center gap-1 px-2.5 py-2 rounded-lg text-sm font-semibold bg-indigo-600 hover:bg-indigo-500 text-white transition whitespace-nowrap"
              >
                <ShieldCheck size={15} /> Admin
              </Link>
            )}

            <Link
              to="/wishlist"
              aria-label="Wishlist"
              title="Wishlist"
              className="relative p-2 rounded-lg text-slate-200 hover:text-white hover:bg-white/10 transition"
            >
              <Heart size={19} />
              {wishlist.itemCount > 0 && (
                <span className="absolute -top-0.5 -right-0.5 min-w-[17px] h-[17px] px-1 rounded-full bg-rose-500 text-white text-[10px] font-bold flex items-center justify-center">
                  {wishlist.itemCount}
                </span>
              )}
            </Link>

            <Link
              to="/cart"
              aria-label="Shopping cart"
              title="Shopping Cart"
              className="relative p-2 rounded-lg text-slate-200 hover:text-white hover:bg-white/10 transition"
            >
              <ShoppingCart size={19} />
              {cart.totalItems > 0 && (
                <span className="absolute -top-0.5 -right-0.5 min-w-[17px] h-[17px] px-1 rounded-full bg-brand-500 text-white text-[10px] font-bold flex items-center justify-center">
                  {cart.totalItems}
                </span>
              )}
            </Link>

            {isAuthenticated ? (
              <div className="flex items-center gap-1 pl-2 ml-1 border-l border-white/15 shrink-0">
                <Link
                  to="/orders"
                  title="My Orders"
                  className="inline-flex items-center gap-1 px-2.5 py-2 rounded-lg text-sm font-medium text-slate-200 hover:text-white hover:bg-white/10 transition whitespace-nowrap"
                >
                  <Package size={16} /> <span className="hidden xl:inline">Orders</span>
                </Link>
                <Link
                  to="/profile"
                  title={user?.fullName}
                  className="inline-flex items-center gap-1.5 px-2.5 py-2 rounded-lg text-sm font-medium bg-white/10 hover:bg-white/20 text-white transition whitespace-nowrap"
                >
                  <User size={15} />
                  <span className="max-w-[78px] truncate">{user?.fullName?.split(' ')[0]}</span>
                </Link>
                <button
                  onClick={handleLogout}
                  title="Logout"
                  aria-label="Logout"
                  className="p-2 rounded-lg text-slate-300 hover:text-rose-400 hover:bg-white/10 transition shrink-0"
                >
                  <LogOut size={17} />
                </button>
              </div>
            ) : (
              <div className="flex items-center gap-1.5 pl-2 ml-1 border-l border-white/15 shrink-0">
                <Link
                  to="/login"
                  className="px-3 py-2 rounded-lg text-sm font-semibold text-white hover:bg-white/10 transition whitespace-nowrap"
                >
                  Login
                </Link>
                <Link
                  to="/register"
                  className="px-3 py-2 rounded-lg text-sm font-semibold bg-brand-500 hover:bg-brand-600 text-white transition shadow-sm whitespace-nowrap"
                >
                  Sign Up
                </Link>
              </div>
            )}
          </div>

          {/* Mobile Controls */}
          <div className="flex md:hidden items-center gap-2">
            <Link to="/cart" className="relative p-2 rounded-lg hover:bg-white/10">
              <ShoppingCart size={20} />
              {cart.totalItems > 0 && (
                <span className="absolute -top-0.5 -right-0.5 min-w-[18px] h-[18px] px-1 rounded-full bg-brand-500 text-white text-[10px] font-bold flex items-center justify-center">
                  {cart.totalItems}
                </span>
              )}
            </Link>
            <button onClick={() => setMenuOpen(!menuOpen)} className="p-2 rounded-lg hover:bg-white/10">
              {menuOpen ? <X size={22} /> : <Menu size={22} />}
            </button>
          </div>
        </div>

        {/* Mobile Search & Drawer */}
        {menuOpen && (
          <div className="md:hidden pb-4 space-y-3 border-t border-white/10 pt-3">
            <form onSubmit={handleSearch} className="flex gap-2">
              <input
                type="text"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                placeholder="Search products..."
                className="flex-1 h-10 px-3 rounded-lg bg-white text-slate-900 text-sm"
              />
              <button type="submit" className="px-4 rounded-lg bg-brand-500 text-white text-sm font-semibold">
                Go
              </button>
            </form>
            <div className="grid grid-cols-2 gap-2 text-sm">
              <Link to="/products" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/5 hover:bg-white/10">Products</Link>
              <Link to="/wishlist" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/5 hover:bg-white/10">Wishlist ({wishlist.itemCount})</Link>
              <Link to="/orders" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/5 hover:bg-white/10">My Orders</Link>
              <Link to="/track-order" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/5 hover:bg-white/10">Track Order</Link>
              {isAdmin && (
                <Link to="/admin" onClick={() => setMenuOpen(false)} className="col-span-2 px-3 py-2 rounded-lg bg-indigo-600 text-center font-semibold">Admin Dashboard</Link>
              )}
              {isAuthenticated ? (
                <>
                  <Link to="/profile" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/10">Profile</Link>
                  <button onClick={handleLogout} className="px-3 py-2 rounded-lg bg-rose-500/20 text-rose-300 font-semibold">Logout</button>
                </>
              ) : (
                <>
                  <Link to="/login" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-white/10 text-center font-semibold">Login</Link>
                  <Link to="/register" onClick={() => setMenuOpen(false)} className="px-3 py-2 rounded-lg bg-brand-500 text-center font-semibold">Sign Up</Link>
                </>
              )}
            </div>
          </div>
        )}
      </div>
    </header>
  );
}
