import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { CheckCircle2, XCircle, Truck, Package, ShoppingCart, ArrowRight } from 'lucide-react';
import { formatINR } from '../utils/format';

export default function PaymentResultPage() {
  const { state } = useLocation();
  const result = state?.result;

  if (!result) {
    return (
      <div className="max-w-xl mx-auto px-4 py-20 text-center">
        <div className="bg-white rounded-3xl border border-slate-200 p-10">
          <h2 className="text-xl font-bold text-slate-900">No recent payment found</h2>
          <Link to="/orders" className="mt-4 inline-flex items-center gap-2 px-5 py-2.5 rounded-xl bg-navy-900 text-white text-sm font-semibold">
            View My Orders <ArrowRight size={16} />
          </Link>
        </div>
      </div>
    );
  }

  const { paymentSuccess, message, order, payment, delivery } = result;

  return (
    <div className="max-w-2xl mx-auto px-4 py-12">
      <div className="bg-white rounded-3xl border border-slate-200/80 shadow-xl p-8 sm:p-10 text-center space-y-6">
        <div
          className={`w-20 h-20 rounded-full flex items-center justify-center mx-auto ${
            paymentSuccess ? 'bg-emerald-100 text-emerald-600' : 'bg-rose-100 text-rose-600'
          }`}
        >
          {paymentSuccess ? <CheckCircle2 size={44} /> : <XCircle size={44} />}
        </div>

        <div>
          <h1 className={`text-3xl font-extrabold ${paymentSuccess ? 'text-emerald-700' : 'text-rose-700'}`}>
            {paymentSuccess ? 'Order Confirmed!' : 'Payment Failed'}
          </h1>
          <p className="text-sm text-slate-600 mt-2 max-w-md mx-auto">{message}</p>
        </div>

        <div className="bg-slate-50 rounded-2xl p-5 text-left space-y-2.5 text-sm border border-slate-200/70">
          <div className="flex justify-between">
            <span className="text-slate-500">Order Number</span>
            <span className="font-bold text-slate-900">{order?.orderNumber}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Transaction ID</span>
            <span className="font-mono font-semibold text-slate-800">{payment?.transactionId}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Payment Method</span>
            <span className="font-semibold text-slate-800">{payment?.paymentMethod}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Payment Status</span>
            <span className={`font-bold ${paymentSuccess ? 'text-emerald-600' : 'text-rose-600'}`}>
              {payment?.status}
            </span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Amount</span>
            <span className="font-extrabold text-slate-900">{formatINR(order?.totalAmount)}</span>
          </div>
          {delivery?.trackingId && (
            <div className="flex justify-between pt-2 border-t border-slate-200">
              <span className="text-slate-500">Tracking ID</span>
              <span className="font-mono font-bold text-indigo-600">{delivery.trackingId}</span>
            </div>
          )}
        </div>

        <div className="flex flex-wrap justify-center gap-3 pt-2">
          {paymentSuccess ? (
            <>
              {delivery?.trackingId && (
                <Link
                  to={`/track-order/${delivery.trackingId}`}
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold text-sm transition"
                >
                  <Truck size={17} /> Track Order
                </Link>
              )}
              <Link
                to="/orders"
                className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-navy-900 hover:bg-slate-800 text-white font-bold text-sm transition"
              >
                <Package size={17} /> My Orders
              </Link>
            </>
          ) : (
            <>
              <Link
                to="/checkout"
                className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold text-sm transition"
              >
                Retry Checkout
              </Link>
              <Link
                to="/cart"
                className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-sm transition"
              >
                <ShoppingCart size={17} /> Return to Cart
              </Link>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
