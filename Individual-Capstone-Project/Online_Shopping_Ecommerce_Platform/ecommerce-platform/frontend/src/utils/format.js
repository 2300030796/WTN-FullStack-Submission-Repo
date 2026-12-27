export const formatINR = (amount) => {
  const num = Number(amount || 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: num % 1 === 0 ? 0 : 2,
  }).format(num);
};

export const formatDate = (iso) => {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
};

export const formatDateTime = (iso) => {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
};

export const discountPercent = (price, originalPrice) => {
  const p = Number(price || 0);
  const o = Number(originalPrice || 0);
  if (!o || o <= p) return 0;
  return Math.round(((o - p) / o) * 100);
};

export const statusBadgeClass = (status) => {
  switch (status) {
    case 'CONFIRMED':
    case 'SUCCESS':
    case 'DELIVERED':
    case 'PAYMENT_CONFIRMED':
      return 'bg-emerald-50 text-emerald-700 ring-emerald-600/20';
    case 'PROCESSING':
    case 'SHIPPED':
    case 'OUT_FOR_DELIVERY':
    case 'ORDER_PLACED':
    case 'PENDING_COD':
      return 'bg-blue-50 text-blue-700 ring-blue-600/20';
    case 'PAYMENT_PENDING':
    case 'INITIATED':
    case 'REFUNDED':
      return 'bg-amber-50 text-amber-700 ring-amber-600/20';
    case 'FAILED':
    case 'PAYMENT_FAILED':
    case 'CANCELLED':
      return 'bg-rose-50 text-rose-700 ring-rose-600/20';
    default:
      return 'bg-slate-100 text-slate-700 ring-slate-500/20';
  }
};

export const DELIVERY_STAGES = [
  { key: 'ORDER_PLACED', label: 'Order Placed' },
  { key: 'PAYMENT_CONFIRMED', label: 'Payment Confirmed' },
  { key: 'PROCESSING', label: 'Processing' },
  { key: 'SHIPPED', label: 'Shipped' },
  { key: 'OUT_FOR_DELIVERY', label: 'Out for Delivery' },
  { key: 'DELIVERED', label: 'Delivered' },
];
