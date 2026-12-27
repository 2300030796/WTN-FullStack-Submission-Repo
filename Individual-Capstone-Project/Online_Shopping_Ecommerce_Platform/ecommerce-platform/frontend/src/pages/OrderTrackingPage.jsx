import React, { useEffect, useState, useCallback } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Search, Truck, MapPin, Calendar } from 'lucide-react';
import { DeliveryAPI, extractError } from '../api/client';
import DeliveryTracker from '../components/DeliveryTracker';
import { formatDate, statusBadgeClass } from '../utils/format';

export default function OrderTrackingPage() {
  const { trackingId: paramId } = useParams();
  const navigate = useNavigate();

  const [inputId, setInputId] = useState(paramId || '');
  const [delivery, setDelivery] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const lookup = useCallback(async (id) => {
    if (!id || !id.trim()) return;
    setLoading(true);
    setError('');
    try {
      const res = await DeliveryAPI.track(id.trim());
      setDelivery(res.data.data);
    } catch (err) {
      setDelivery(null);
      setError(extractError(err, 'No shipment found with that tracking ID.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (paramId) {
      setInputId(paramId);
      lookup(paramId);
    }
  }, [paramId, lookup]);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!inputId.trim()) return;
    navigate(`/track-order/${encodeURIComponent(inputId.trim())}`);
  };

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div className="bg-gradient-to-br from-navy-900 to-indigo-950 rounded-3xl p-8 text-white shadow-xl">
        <h1 className="text-3xl font-extrabold flex items-center gap-3">
          <Truck size={30} className="text-brand-400" /> Track Your Order
        </h1>
        <p className="text-sm text-slate-300 mt-1 mb-6">
          Enter your NovaKart tracking ID (e.g., NK-TRK-XXXXXXXX) to view live 6-stage delivery progress.
        </p>

        <form onSubmit={handleSubmit} className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Search size={18} className="absolute left-4 top-3.5 text-slate-400" />
            <input
              type="text"
              value={inputId}
              onChange={(e) => setInputId(e.target.value)}
              placeholder="Enter tracking ID..."
              className="w-full h-12 pl-11 pr-4 rounded-xl bg-white text-slate-900 text-sm font-mono focus:ring-2 focus:ring-brand-500 outline-none"
            />
          </div>
          <button
            type="submit"
            disabled={loading}
            className="h-12 px-7 rounded-xl bg-brand-500 hover:bg-brand-600 font-bold text-sm transition shadow-md"
          >
            {loading ? 'Tracking...' : 'Track Shipment'}
          </button>
        </form>
      </div>

      {error && (
        <div className="bg-rose-50 border border-rose-200 rounded-2xl p-5 text-rose-700 text-sm font-medium">
          {error}
        </div>
      )}

      {delivery && (
        <div className="bg-white rounded-3xl border border-slate-200/80 shadow-sm p-6 sm:p-8 space-y-8">
          <div className="flex flex-wrap items-start justify-between gap-4 pb-6 border-b border-slate-200">
            <div>
              <p className="text-xs font-bold uppercase tracking-wider text-slate-400">Tracking Number</p>
              <h2 className="text-2xl font-mono font-extrabold text-slate-900">{delivery.trackingId}</h2>
              <p className="text-xs text-slate-500 mt-1">
                Order: <span className="font-mono font-semibold text-slate-700">{delivery.orderNumber}</span> · Carrier: {delivery.carrierName}
              </p>
            </div>
            <span className={`px-4 py-1.5 rounded-full text-xs font-bold ring-1 ${statusBadgeClass(delivery.currentStage)}`}>
              {delivery.currentStageLabel}
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="bg-slate-50 rounded-2xl p-4 flex items-center gap-3">
              <MapPin className="text-indigo-600 shrink-0" size={22} />
              <div>
                <p className="text-[11px] font-bold uppercase text-slate-400">Current Location</p>
                <p className="text-sm font-bold text-slate-900">{delivery.currentLocation}</p>
              </div>
            </div>
            <div className="bg-slate-50 rounded-2xl p-4 flex items-center gap-3">
              <Calendar className="text-emerald-600 shrink-0" size={22} />
              <div>
                <p className="text-[11px] font-bold uppercase text-slate-400">Estimated Delivery</p>
                <p className="text-sm font-bold text-slate-900">
                  {delivery.deliveredAt ? `Delivered ${formatDate(delivery.deliveredAt)}` : formatDate(delivery.estimatedDeliveryDate)}
                </p>
              </div>
            </div>
          </div>

          <DeliveryTracker delivery={delivery} />
        </div>
      )}
    </div>
  );
}
