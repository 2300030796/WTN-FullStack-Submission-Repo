import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingCart, Minus, Plus, Trash2, ArrowRight, ShieldCheck } from 'lucide-react';
import { useCart } from '../context/CartContext';
import { formatINR } from '../utils/format';
import Loader from '../components/Loader';

export default function CartPage() {
  const { cart, cartLoading, updateCartQuantity, removeFromCart } = useCart();
  const navigate = useNavigate();

  if (cartLoading) return <Loader label="Loading your shopping cart..." />;

  if (!cart.items || cart.items.length === 0) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-20 text-center">
        <div className="bg-white rounded-3xl border border-slate-200 p-12 shadow-sm">
          <div className="w-20 h-20 rounded-full bg-slate-100 text-slate-400 flex items-center justify-center mx-auto mb-5">
            <ShoppingCart size={36} />
          </div>
          <h1 className="text-2xl font-extrabold text-slate-900">Your cart is empty</h1>
          <p className="text-slate-500 mt-2 mb-6 text-sm">
            Discover laptops, headphones, wireless accessories, and more in our store.
          </p>
          <Link
            to="/products"
            className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold shadow-md transition"
          >
            Browse Products <ArrowRight size={18} />
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-extrabold text-slate-900 mb-6">
        Shopping Cart <span className="text-lg font-medium text-slate-500">({cart.totalItems} item{cart.totalItems !== 1 ? 's' : ''})</span>
      </h1>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Items */}
        <div className="lg:col-span-8 space-y-4">
          {cart.items.map((item) => (
            <div
              key={item.id}
              className="bg-white rounded-2xl border border-slate-200/80 p-4 sm:p-5 shadow-sm flex flex-col sm:flex-row gap-4 sm:items-center"
            >
              <Link to={`/products/${item.productId}`} className="w-28 h-24 rounded-xl bg-slate-50 overflow-hidden shrink-0">
                <img src={item.imageUrl} alt={item.productName} className="w-full h-full object-cover" />
              </Link>

              <div className="flex-1 min-w-0">
                <p className="text-xs font-semibold text-indigo-600 uppercase">{item.brand}</p>
                <Link to={`/products/${item.productId}`} className="font-bold text-slate-900 hover:text-brand-600 text-base line-clamp-1">
                  {item.productName}
                </Link>
                <p className="text-sm text-slate-500 mt-0.5">{formatINR(item.unitPrice)} each</p>
                <p className="text-xs text-emerald-600 mt-1">{item.availableStock} in stock</p>
              </div>

              <div className="flex items-center justify-between sm:flex-col sm:items-end gap-3">
                <p className="text-lg font-extrabold text-slate-900">{formatINR(item.lineTotal)}</p>

                <div className="flex items-center gap-2">
                  <div className="inline-flex items-center border border-slate-300 rounded-lg bg-slate-50">
                    <button
                      onClick={() => (item.quantity > 1 ? updateCartQuantity(item.id, item.quantity - 1) : removeFromCart(item.id))}
                      className="p-1.5 hover:bg-slate-200 rounded-l-lg"
                      aria-label="Decrease quantity"
                    >
                      <Minus size={14} />
                    </button>
                    <span className="w-9 text-center text-sm font-bold">{item.quantity}</span>
                    <button
                      onClick={() => updateCartQuantity(item.id, item.quantity + 1)}
                      disabled={item.quantity >= item.availableStock}
                      className="p-1.5 hover:bg-slate-200 disabled:text-slate-300 rounded-r-lg"
                      aria-label="Increase quantity"
                    >
                      <Plus size={14} />
                    </button>
                  </div>
                  <button
                    onClick={() => removeFromCart(item.id)}
                    className="p-2 rounded-lg text-rose-500 hover:bg-rose-50 transition"
                    aria-label="Remove item"
                  >
                    <Trash2 size={17} />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Summary */}
        <div className="lg:col-span-4">
          <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm sticky top-24 space-y-5">
            <h2 className="text-lg font-extrabold text-slate-900">Order Summary</h2>

            <div className="space-y-3 text-sm">
              <div className="flex justify-between text-slate-600">
                <span>Subtotal ({cart.totalItems} items)</span>
                <span className="font-semibold text-slate-900">{formatINR(cart.subtotal)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>Estimated GST (5%)</span>
                <span className="font-semibold text-slate-900">{formatINR(cart.taxAmount)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>Shipping Fee</span>
                <span className={`font-semibold ${Number(cart.shippingFee) === 0 ? 'text-emerald-600' : 'text-slate-900'}`}>
                  {Number(cart.shippingFee) === 0 ? 'FREE' : formatINR(cart.shippingFee)}
                </span>
              </div>
              <div className="border-t border-slate-200 pt-3 flex justify-between text-base font-extrabold text-slate-900">
                <span>Total Amount</span>
                <span>{formatINR(cart.totalAmount)}</span>
              </div>
            </div>

            <button
              onClick={() => navigate('/checkout')}
              className="w-full h-12 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold inline-flex items-center justify-center gap-2 shadow-md transition"
            >
              Proceed to Checkout <ArrowRight size={18} />
            </button>

            <p className="text-xs text-slate-500 flex items-center justify-center gap-1.5">
              <ShieldCheck size={15} className="text-emerald-500" /> Safe &amp; verified stock reservation on checkout
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
