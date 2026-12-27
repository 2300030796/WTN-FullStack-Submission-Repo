import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import {
  MapPin, CreditCard, Smartphone, Banknote, ShieldCheck, AlertTriangle, Lock,
} from 'lucide-react';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { AuthAPI, OrderAPI, extractError } from '../api/client';
import { formatINR } from '../utils/format';

export default function CheckoutPage() {
  const { cart, refreshCart } = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    shippingName: user?.fullName || '',
    shippingPhone: user?.phone || '',
    shippingStreet: '',
    shippingCity: '',
    shippingState: '',
    shippingPostalCode: '',
    shippingCountry: 'India',
    paymentMethod: 'UPI',
    paymentReference: 'demo@okaxis',
    simulatePaymentFailure: false,
    notes: '',
  });
  const [savedAddresses, setSavedAddresses] = useState([]);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    AuthAPI.getAddresses()
      .then((res) => {
        const list = res.data.data || [];
        setSavedAddresses(list);
        if (list.length > 0) {
          const def = list.find((a) => a.defaultAddress) || list[0];
          setForm((f) => ({
            ...f,
            shippingName: def.recipientName,
            shippingPhone: def.phone,
            shippingStreet: def.streetAddress,
            shippingCity: def.city,
            shippingState: def.state,
            shippingPostalCode: def.postalCode,
            shippingCountry: def.country,
          }));
        }
      })
      .catch(() => {});
  }, []);

  if (!cart.items || cart.items.length === 0) {
    return (
      <div className="max-w-xl mx-auto px-4 py-20 text-center">
        <div className="bg-white rounded-3xl border border-slate-200 p-10 shadow-sm">
          <h2 className="text-xl font-bold text-slate-900">Your cart is empty</h2>
          <p className="text-sm text-slate-500 mt-1 mb-5">Add items to your cart before proceeding to checkout.</p>
          <button
            onClick={() => navigate('/products')}
            className="px-6 py-2.5 rounded-xl bg-brand-500 text-white font-bold text-sm"
          >
            Browse Products
          </button>
        </div>
      </div>
    );
  }

  const selectAddress = (a) => {
    setForm((f) => ({
      ...f,
      shippingName: a.recipientName,
      shippingPhone: a.phone,
      shippingStreet: a.streetAddress,
      shippingCity: a.city,
      shippingState: a.state,
      shippingPostalCode: a.postalCode,
      shippingCountry: a.country,
    }));
  };

  const handlePlaceOrder = async (e) => {
    e.preventDefault();
    try {
      setSubmitting(true);
      const res = await OrderAPI.checkout(form);
      await refreshCart();
      navigate('/payment-result', { state: { result: res.data.data } });
    } catch (err) {
      // Handle HTTP 402 payment failure response with structured CheckoutResponse!
      if (err?.response?.status === 402 && err?.response?.data?.data) {
        navigate('/payment-result', { state: { result: err.response.data.data } });
        return;
      }
      toast.error(extractError(err, 'Checkout failed. Please verify your details.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-extrabold text-slate-900 mb-6">Checkout</h1>

      <form onSubmit={handlePlaceOrder} className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Left: Shipping + Payment */}
        <div className="lg:col-span-7 space-y-6">
          {/* Shipping Address */}
          <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-4">
            <h2 className="text-lg font-extrabold text-slate-900 flex items-center gap-2">
              <MapPin size={20} className="text-brand-500" /> Shipping Address
            </h2>

            {savedAddresses.length > 0 && (
              <div className="space-y-2 pb-3 border-b border-slate-100">
                <p className="text-xs font-semibold uppercase text-slate-400">Saved Addresses</p>
                <div className="flex flex-wrap gap-2">
                  {savedAddresses.map((a) => (
                    <button
                      type="button"
                      key={a.id}
                      onClick={() => selectAddress(a)}
                      className="px-3 py-2 rounded-xl border border-slate-200 hover:border-brand-500 hover:bg-brand-50 text-left text-xs transition"
                    >
                      <span className="font-bold text-slate-800 block">{a.recipientName}</span>
                      <span className="text-slate-500">{a.city}, {a.state}</span>
                    </button>
                  ))}
                </div>
              </div>
            )}

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">Full Name *</label>
                <input
                  required
                  value={form.shippingName}
                  onChange={(e) => setForm({ ...form, shippingName: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">Phone *</label>
                <input
                  required
                  value={form.shippingPhone}
                  onChange={(e) => setForm({ ...form, shippingPhone: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="block text-xs font-bold text-slate-600 mb-1">Street Address *</label>
                <input
                  required
                  placeholder="House/Flat No, Building, Street"
                  value={form.shippingStreet}
                  onChange={(e) => setForm({ ...form, shippingStreet: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">City *</label>
                <input
                  required
                  value={form.shippingCity}
                  onChange={(e) => setForm({ ...form, shippingCity: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">State *</label>
                <input
                  required
                  value={form.shippingState}
                  onChange={(e) => setForm({ ...form, shippingState: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">Postal Code *</label>
                <input
                  required
                  value={form.shippingPostalCode}
                  onChange={(e) => setForm({ ...form, shippingPostalCode: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">Country</label>
                <input
                  value={form.shippingCountry}
                  onChange={(e) => setForm({ ...form, shippingCountry: e.target.value })}
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
            </div>
          </div>

          {/* Payment Method (Simulated Gateway) */}
          <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-extrabold text-slate-900 flex items-center gap-2">
                <CreditCard size={20} className="text-indigo-600" /> Payment Method
              </h2>
              <span className="text-[11px] font-bold uppercase tracking-wider px-2.5 py-1 rounded-full bg-indigo-50 text-indigo-700">
                Simulated Gateway
              </span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
              {[
                { key: 'UPI', label: 'UPI Payment', sub: 'Google Pay / PhonePe', icon: Smartphone, ref: 'demo@okaxis' },
                { key: 'CARD', label: 'Card (Demo)', sub: 'No real card stored', icon: CreditCard, ref: 'CARD-SIM-DEMO' },
                { key: 'COD', label: 'Cash on Delivery', sub: 'Pay at doorstep', icon: Banknote, ref: 'Pay on Delivery' },
              ].map((m) => {
                const Icon = m.icon;
                const active = form.paymentMethod === m.key;
                return (
                  <button
                    key={m.key}
                    type="button"
                    onClick={() => setForm({ ...form, paymentMethod: m.key, paymentReference: m.ref, simulatePaymentFailure: m.key === 'COD' ? false : form.simulatePaymentFailure })}
                    className={`p-4 rounded-2xl border-2 text-left transition ${
                      active ? 'border-brand-500 bg-brand-50/70' : 'border-slate-200 hover:border-slate-300'
                    }`}
                  >
                    <Icon size={22} className={active ? 'text-brand-600' : 'text-slate-500'} />
                    <p className="font-bold text-sm text-slate-900 mt-2">{m.label}</p>
                    <p className="text-xs text-slate-500">{m.sub}</p>
                  </button>
                );
              })}
            </div>

            {form.paymentMethod === 'UPI' && (
              <div>
                <label className="block text-xs font-bold text-slate-600 mb-1">Simulated UPI ID (Demo label only)</label>
                <input
                  value={form.paymentReference}
                  onChange={(e) => setForm({ ...form, paymentReference: e.target.value })}
                  placeholder="yourname@okaxis"
                  className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
                />
              </div>
            )}

            {form.paymentMethod === 'CARD' && (
              <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 text-xs text-slate-600 flex items-start gap-2.5">
                <Lock size={16} className="text-emerald-600 shrink-0 mt-0.5" />
                <div>
                  <p className="font-bold text-slate-800">Safe Academic Simulation Mode</p>
                  <p className="mt-0.5">
                    For security, this application never collects or stores real card numbers, CVVs, or PINs.
                    Clicking &ldquo;Place Order&rdquo; runs a simulated authorization.
                  </p>
                </div>
              </div>
            )}

            {form.paymentMethod !== 'COD' && (
              <label className="flex items-start gap-2.5 p-3.5 rounded-xl bg-amber-50 border border-amber-200 cursor-pointer text-xs text-amber-800">
                <input
                  type="checkbox"
                  checked={form.simulatePaymentFailure}
                  onChange={(e) => setForm({ ...form, simulatePaymentFailure: e.target.checked })}
                  className="mt-0.5 rounded text-amber-600"
                />
                <span>
                  <strong className="inline-flex items-center gap-1"><AlertTriangle size={13} /> Simulate Payment Failure (Test Mode)</strong>
                  <span className="block text-amber-700 mt-0.5">
                    Demonstrates that failed payments do NOT confirm orders, clear the cart, or deduct inventory stock.
                  </span>
                </span>
              </label>
            )}
          </div>
        </div>

        {/* Right: Order Summary */}
        <div className="lg:col-span-5">
          <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm sticky top-24 space-y-5">
            <h2 className="text-lg font-extrabold text-slate-900">Order Summary ({cart.totalItems} items)</h2>

            <div className="divide-y divide-slate-100 max-h-72 overflow-y-auto custom-scrollbar pr-1">
              {cart.items.map((item) => (
                <div key={item.id} className="py-3 flex items-center gap-3">
                  <img src={item.imageUrl} alt={item.productName} className="w-14 h-12 rounded-lg bg-slate-50 object-cover shrink-0" />
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-semibold text-slate-900 truncate">{item.productName}</p>
                    <p className="text-xs text-slate-500">Qty: {item.quantity} × {formatINR(item.unitPrice)}</p>
                  </div>
                  <p className="text-sm font-bold text-slate-900">{formatINR(item.lineTotal)}</p>
                </div>
              ))}
            </div>

            <div className="space-y-2.5 text-sm border-t border-slate-200 pt-4">
              <div className="flex justify-between text-slate-600">
                <span>Subtotal</span>
                <span className="font-semibold text-slate-900">{formatINR(cart.subtotal)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>GST (5%)</span>
                <span className="font-semibold text-slate-900">{formatINR(cart.taxAmount)}</span>
              </div>
              <div className="flex justify-between text-slate-600">
                <span>Shipping</span>
                <span className={`font-semibold ${Number(cart.shippingFee) === 0 ? 'text-emerald-600' : 'text-slate-900'}`}>
                  {Number(cart.shippingFee) === 0 ? 'FREE' : formatINR(cart.shippingFee)}
                </span>
              </div>
              <div className="border-t border-slate-200 pt-3 flex justify-between text-lg font-extrabold text-slate-900">
                <span>Payable Total</span>
                <span>{formatINR(cart.totalAmount)}</span>
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full h-12 rounded-xl bg-brand-500 hover:bg-brand-600 disabled:bg-slate-400 text-white font-bold shadow-lg shadow-brand-500/25 transition"
            >
              {submitting
                ? 'Processing Order...'
                : form.paymentMethod === 'COD'
                  ? `Place COD Order · ${formatINR(cart.totalAmount)}`
                  : `Pay ${formatINR(cart.totalAmount)} & Place Order`}
            </button>

            <p className="text-xs text-slate-500 flex items-center justify-center gap-1.5">
              <ShieldCheck size={15} className="text-emerald-500" /> Transactional stock safety enabled
            </p>
          </div>
        </div>
      </form>
    </div>
  );
}
