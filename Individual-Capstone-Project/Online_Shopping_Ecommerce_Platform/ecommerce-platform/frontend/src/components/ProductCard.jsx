import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Heart, ShoppingCart, Package } from 'lucide-react';
import RatingStars from './RatingStars';
import { formatINR, discountPercent } from '../utils/format';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export default function ProductCard({ product }) {
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { addToCart, toggleWishlist, isWishlisted } = useCart();

  const discount = discountPercent(product.price, product.originalPrice);
  const saved = isWishlisted(product.id);

  const handleAddToCart = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (!isAuthenticated) {
      navigate('/login', { state: { from: `/products/${product.id}` } });
      return;
    }
    await addToCart(product.id, 1);
  };

  const handleWishlist = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    await toggleWishlist(product.id);
  };

  return (
    <Link
      to={`/products/${product.id}`}
      className="group bg-white rounded-2xl border border-slate-200/80 overflow-hidden shadow-sm hover:shadow-xl hover:border-slate-300 transition-all duration-300 flex flex-col"
    >
      <div className="relative bg-slate-50 aspect-[5/4] overflow-hidden">
        <img
          src={product.imageUrl}
          alt={product.name}
          className="product-card-img w-full h-full object-cover"
          loading="lazy"
        />
        {discount > 0 && (
          <span className="absolute top-3 left-3 px-2.5 py-1 rounded-full bg-brand-500 text-white text-xs font-bold shadow-sm">
            {discount}% OFF
          </span>
        )}
        <button
          onClick={handleWishlist}
          aria-label="Toggle wishlist"
          className={`absolute top-3 right-3 w-9 h-9 rounded-full flex items-center justify-center shadow-sm backdrop-blur-sm transition ${
            saved
              ? 'bg-rose-500 text-white'
              : 'bg-white/90 text-slate-600 hover:bg-white hover:text-rose-500'
          }`}
        >
          <Heart size={16} className={saved ? 'fill-white' : ''} />
        </button>
        {!product.inStock && (
          <div className="absolute inset-0 bg-slate-900/45 flex items-center justify-center">
            <span className="px-3 py-1.5 rounded-full bg-white text-slate-900 text-xs font-bold uppercase tracking-wider">
              Out of Stock
            </span>
          </div>
        )}
      </div>

      <div className="p-4 flex flex-col flex-1">
        <div className="flex items-center justify-between text-xs text-slate-500 mb-1">
          <span className="font-semibold text-indigo-600 uppercase tracking-wide">{product.categoryName}</span>
          <span>{product.brand}</span>
        </div>

        <h3 className="font-semibold text-slate-900 text-sm sm:text-base line-clamp-2 group-hover:text-brand-600 transition-colors mb-1.5">
          {product.name}
        </h3>

        <div className="mb-3">
          <RatingStars rating={product.averageRating} size={14} showValue count={product.reviewCount} />
        </div>

        <div className="mt-auto">
          <div className="flex items-baseline gap-2 mb-3">
            <span className="text-lg font-extrabold text-slate-900">{formatINR(product.price)}</span>
            {product.originalPrice && Number(product.originalPrice) > Number(product.price) && (
              <span className="text-xs text-slate-400 line-through">{formatINR(product.originalPrice)}</span>
            )}
          </div>

          <div className="flex items-center justify-between gap-2">
            <button
              onClick={handleAddToCart}
              disabled={!product.inStock}
              className="flex-1 inline-flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-xl bg-navy-900 hover:bg-brand-500 disabled:bg-slate-200 disabled:text-slate-400 text-white text-xs sm:text-sm font-semibold transition-colors"
            >
              <ShoppingCart size={15} />
              <span>{product.inStock ? 'Add to Cart' : 'Unavailable'}</span>
            </button>
          </div>
          {product.inStock && product.stockQuantity <= 5 && (
            <p className="mt-2 flex items-center gap-1 text-[11px] font-medium text-amber-600">
              <Package size={12} /> Only {product.stockQuantity} left in stock
            </p>
          )}
        </div>
      </div>
    </Link>
  );
}
