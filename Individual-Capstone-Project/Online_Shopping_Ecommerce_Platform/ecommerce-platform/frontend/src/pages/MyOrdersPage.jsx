import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { Package, Truck, XCircle, ArrowRight } from 'lucide-react';
import { OrderAPI, extractError } from '../api/client';
import { formatINR, formatDateTime, statusBadgeClass } from '../utils/format';
import Loader from '../components/Loader';

export default function MyOrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const res = await OrderAPI.myOrders();
      setOrders(res.data.data || []);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const handleCancel = async (orderId) => {
    if (!window.confirm('Are you sure you want to cancel this order? Stock will be restored.')) return;
    try {
      await OrderAPI.cancel(orderId);
      toast.success('Order cancelled');
      await load();
    } catch (err) {
      toast.error(extractError(err, 'Could not cancel order'));
    }
  };

  if (loading) return <Loader label="Loading your order history..." />;

  if (orders.length === 0) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-20 text-center">
        <div className="bg-white rounded-3xl border border-slate-200 p-12 shadow-sm">
          <Package size={44} className="mx-auto text-slate-300 mb-4" />
          <h1 className="text-2xl font-extrabold text-slate-900">No orders placed yet</h1>
          <p className="text-sm text-slate-500 mt-1 mb-6">When you place an order, you can view and track it right here.</p>
          <Link to="/products" className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-brand-500 text-white font-bold text-sm">
            Start Shopping <ArrowRight size={17} />
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <h1 className="text-3xl font-extrabold text-slate-900">My Orders</h1>

      <div className="space-y-5">
        {orders.map((order) => {
          const canCancel = ['CONFIRMED', 'PROCESSING', 'PAYMENT_PENDING'].includes(order.status);
          return (
            <div key={order.id} className="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden">
              <div className="bg-slate-50 px-5 py-3.5 border-b border-slate-200 flex flex-wrap items-center justify-between gap-3 text-xs sm:text-sm">
                <div className="flex flex-wrap gap-5">
                  <div>
                    <span className="text-slate-500 block text-[11px] uppercase font-semibold">Order ID</span>
                    <span className="font-mono font-bold text-slate-900">{order.orderNumber}</span>
                  </div>
                  <div>
                    <span className="text-slate-500 block text-[11px] uppercase font-semibold">Placed On</span>
                    <span className="font-medium text-slate-800">{formatDateTime(order.createdAt)}</span>
                  </div>
                  <div>
                    <span className="text-slate-500 block text-[11px] uppercase font-semibold">Total</span>
                    <span className="font-extrabold text-slate-900">{formatINR(order.totalAmount)}</span>
                  </div>
                  <div>
                    <span className="text-slate-500 block text-[11px] uppercase font-semibold">Payment</span>
                    <span className="font-semibold text-slate-700">{order.paymentMethod} ({order.paymentStatus})</span>
                  </div>
                </div>
                <span className={`inline-flex items-center whitespace-nowrap px-3 py-1 rounded-full text-xs font-bold ring-1 ${statusBadgeClass(order.status)}`}>
                  {order.status.replaceAll('_', ' ')}
                </span>
              </div>

              <div className="p-5 flex flex-col md:flex-row md:items-center justify-between gap-5">
                <div className="space-y-3 flex-1">
                  {order.items.map((item) => (
                    <div key={item.id} className="flex items-center gap-3">
                      <img src={item.productImageUrl} alt={item.productName} className="w-16 h-14 rounded-lg bg-slate-50 object-cover border border-slate-100" />
                      <div className="flex-1 min-w-0">
                        <Link to={`/products/${item.productId}`} className="font-bold text-sm text-slate-900 hover:text-brand-600 line-clamp-1">
                          {item.productName}
                        </Link>
                        <p className="text-xs text-slate-500">Qty: {item.quantity} × {formatINR(item.unitPrice)}</p>
                      </div>
                      <span className="text-sm font-bold text-slate-800">{formatINR(item.lineTotal)}</span>
                    </div>
                  ))}
                  <p className="text-xs text-slate-500 pt-1">
                    Ship to: <span className="font-medium text-slate-700">{order.shippingName}, {order.shippingStreet}, {order.shippingCity}, {order.shippingState} {order.shippingPostalCode}</span>
                  </p>
                </div>

                <div className="flex md:flex-col gap-2 shrink-0">
                  {order.trackingId && (
                    <Link
                      to={`/track-order/${order.trackingId}`}
                      className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl bg-brand-500 hover:bg-brand-600 text-white text-xs font-bold transition"
                    >
                      <Truck size={15} /> Track Order
                    </Link>
                  )}
                  {canCancel && (
                    <button
                      onClick={() => handleCancel(order.id)}
                      className="inline-flex items-center justify-center gap-1.5 px-4 py-2.5 rounded-xl border border-rose-200 text-rose-600 hover:bg-rose-50 text-xs font-bold transition"
                    >
                      <XCircle size={15} /> Cancel
                    </button>
                  )}
                </div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
