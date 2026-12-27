import React from 'react';
import { Check, PackageCheck, CreditCard, Cog, Truck, MapPin, Home, XCircle } from 'lucide-react';
import { DELIVERY_STAGES, formatDateTime } from '../utils/format';

const ICONS = {
  ORDER_PLACED: PackageCheck,
  PAYMENT_CONFIRMED: CreditCard,
  PROCESSING: Cog,
  SHIPPED: Truck,
  OUT_FOR_DELIVERY: MapPin,
  DELIVERED: Home,
};

export default function DeliveryTracker({ delivery }) {
  if (!delivery) return null;

  const isCancelled = delivery.currentStage === 'CANCELLED';
  const activeIdx = DELIVERY_STAGES.findIndex((s) => s.key === delivery.currentStage);

  const historyMap = {};
  (delivery.stageHistory || []).forEach((h) => {
    historyMap[h.stage] = h;
  });

  if (isCancelled) {
    return (
      <div className="bg-rose-50 border border-rose-200 rounded-2xl p-6 flex items-center gap-4 text-rose-700">
        <XCircle size={36} className="shrink-0" />
        <div>
          <h3 className="font-bold text-lg">Order Cancelled</h3>
          <p className="text-sm text-rose-600">This shipment ({delivery.trackingId}) has been cancelled and eligible stock was restored.</p>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Visual Horizontal Stepper */}
      <div className="relative overflow-x-auto pb-2">
        <div className="min-w-[640px] flex items-start justify-between relative px-2">
          {/* Progress Line */}
          <div className="absolute top-6 left-10 right-10 h-1 bg-slate-200 rounded-full" />
          <div
            className="absolute top-6 left-10 h-1 bg-gradient-to-r from-emerald-500 to-brand-500 rounded-full transition-all duration-500"
            style={{
              width: activeIdx <= 0 ? '0%' : `calc(${(activeIdx / (DELIVERY_STAGES.length - 1)) * 100}% - 40px)`,
            }}
          />

          {DELIVERY_STAGES.map((stage, idx) => {
            const completed = idx < activeIdx;
            const active = idx === activeIdx;
            const Icon = ICONS[stage.key] || PackageCheck;
            const hist = historyMap[stage.key];

            return (
              <div key={stage.key} className="relative z-10 flex flex-col items-center text-center w-28">
                <div
                  className={`w-12 h-12 rounded-full flex items-center justify-center border-2 transition-all ${
                    completed
                      ? 'bg-emerald-500 border-emerald-500 text-white shadow-md shadow-emerald-200'
                      : active
                        ? 'bg-brand-500 border-brand-500 text-white shadow-lg shadow-brand-200 ring-4 ring-brand-100'
                        : 'bg-white border-slate-300 text-slate-400'
                  }`}
                >
                  {completed ? <Check size={20} strokeWidth={3} /> : <Icon size={20} />}
                </div>
                <p
                  className={`mt-3 text-xs font-bold leading-tight ${
                    active ? 'text-brand-600' : completed ? 'text-emerald-700' : 'text-slate-400'
                  }`}
                >
                  {stage.label}
                </p>
                {hist?.timestamp && (
                  <p className="mt-1 text-[10px] text-slate-500">{formatDateTime(hist.timestamp)}</p>
                )}
              </div>
            );
          })}
        </div>
      </div>

      {/* Detailed Timeline History */}
      {delivery.stageHistory && delivery.stageHistory.length > 0 && (
        <div className="bg-slate-50 rounded-2xl p-5 border border-slate-200/80">
          <h4 className="text-sm font-bold text-slate-900 mb-4">Shipment Activity Log</h4>
          <div className="space-y-4">
            {[...delivery.stageHistory].reverse().map((entry, idx) => (
              <div key={idx} className="flex items-start gap-3">
                <div className={`mt-1 w-2.5 h-2.5 rounded-full shrink-0 ${idx === 0 ? 'bg-brand-500 ring-4 ring-brand-100' : 'bg-emerald-500'}`} />
                <div className="flex-1">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="text-sm font-semibold text-slate-900">{entry.label}</span>
                    <span className="text-xs text-slate-500">{formatDateTime(entry.timestamp)}</span>
                  </div>
                  <p className="text-xs text-slate-600 mt-0.5">{entry.note}</p>
                  {entry.location && <p className="text-[11px] font-medium text-indigo-600 mt-0.5">{entry.location}</p>}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
