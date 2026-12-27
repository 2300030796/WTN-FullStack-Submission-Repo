import React from 'react';
import { Star } from 'lucide-react';

export default function RatingStars({ rating = 0, size = 15, showValue = false, count }) {
  const value = Number(rating || 0);
  return (
    <div className="inline-flex items-center gap-1">
      <div className="flex items-center">
        {[1, 2, 3, 4, 5].map((star) => (
          <Star
            key={star}
            size={size}
            className={star <= Math.round(value) ? 'fill-amber-400 text-amber-400' : 'text-slate-200 fill-slate-100'}
          />
        ))}
      </div>
      {showValue && <span className="text-xs font-semibold text-slate-700">{value.toFixed(1)}</span>}
      {typeof count === 'number' && <span className="text-xs text-slate-500">({count})</span>}
    </div>
  );
}
