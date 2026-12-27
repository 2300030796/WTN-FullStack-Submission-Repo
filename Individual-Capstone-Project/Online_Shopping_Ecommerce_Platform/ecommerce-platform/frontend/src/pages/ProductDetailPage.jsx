import React, { useEffect, useState, useCallback } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import {
  ShoppingCart, Heart, Minus, Plus, CheckCircle2, XCircle,
  Truck, ShieldCheck, ArrowLeft, Star,
} from 'lucide-react';
import { ProductAPI, extractError } from '../api/client';
import RatingStars from '../components/RatingStars';
import Loader from '../components/Loader';
import { formatINR, discountPercent, formatDate } from '../utils/format';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export default function ProductDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  const { addToCart, toggleWishlist, isWishlisted } = useCart();

  const [product, setProduct] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [qty, setQty] = useState(1);

  const [reviewForm, setReviewForm] = useState({ rating: 5, title: '', comment: '' });
  const [submittingReview, setSubmittingReview] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [pRes, rRes] = await Promise.all([ProductAPI.get(id), ProductAPI.getReviews(id)]);
      setProduct(pRes.data.data);
      setReviews(rRes.data.data || []);
    } catch {
      toast.error('Product not found');
      navigate('/products');
    } finally {
      setLoading(false);
    }
  }, [id, navigate]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  if (loading) return <Loader label="Loading product details..." />;
  if (!product) return null;

  const discount = discountPercent(product.price, product.originalPrice);
  const saved = isWishlisted(product.id);

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      navigate('/login', { state: { from: `/products/${product.id}` } });
      return;
    }
    await addToCart(product.id, qty);
  };

  const handleBuyNow = async () => {
    if (!isAuthenticated) {
      navigate('/login', { state: { from: `/products/${product.id}` } });
      return;
    }
    const ok = await addToCart(product.id, qty);
    if (ok) navigate('/checkout');
  };

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) {
      navigate('/login', { state: { from: `/products/${product.id}` } });
      return;
    }
    try {
      setSubmittingReview(true);
      await ProductAPI.addReview(product.id, reviewForm);
      toast.success('Review submitted! Thank you.');
      setReviewForm({ rating: 5, title: '', comment: '' });
      await loadData();
    } catch (err) {
      toast.error(extractError(err, 'Could not submit review'));
    } finally {
      setSubmittingReview(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-12">
      <Link to="/products" className="inline-flex items-center gap-1.5 text-sm font-semibold text-slate-600 hover:text-brand-600">
        <ArrowLeft size={16} /> Back to Products
      </Link>

      {/* Main Product Panel */}
      <div className="bg-white rounded-3xl border border-slate-200/80 shadow-sm p-6 sm:p-10 grid grid-cols-1 lg:grid-cols-12 gap-10">
        <div className="lg:col-span-6">
          <div className="relative bg-slate-50 rounded-2xl overflow-hidden aspect-[5/4] border border-slate-100">
            <img src={product.imageUrl} alt={product.name} className="w-full h-full object-cover" />
            {discount > 0 && (
              <span className="absolute top-4 left-4 px-3 py-1.5 rounded-full bg-brand-500 text-white text-xs font-bold shadow">
                {discount}% OFF
              </span>
            )}
          </div>
        </div>

        <div className="lg:col-span-6 flex flex-col">
          <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider mb-2">
            <span className="text-indigo-600">{product.categoryName}</span>
            <span className="text-slate-300">•</span>
            <span className="text-slate-500">{product.brand}</span>
            <span className="text-slate-300">•</span>
            <span className="text-slate-400">SKU: {product.sku}</span>
          </div>

          <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 leading-tight">{product.name}</h1>

          <div className="mt-3 flex items-center gap-3">
            <RatingStars rating={product.averageRating} size={18} showValue count={product.reviewCount} />
          </div>

          <div className="mt-6 flex items-baseline gap-3">
            <span className="text-3xl sm:text-4xl font-extrabold text-slate-900">{formatINR(product.price)}</span>
            {product.originalPrice && Number(product.originalPrice) > Number(product.price) && (
              <span className="text-lg text-slate-400 line-through">{formatINR(product.originalPrice)}</span>
            )}
            {discount > 0 && <span className="text-sm font-bold text-emerald-600">Save {discount}%</span>}
          </div>

          <p className="mt-5 text-slate-600 leading-relaxed text-sm sm:text-base">{product.description}</p>

          <div className="mt-6 flex items-center gap-2">
            {product.inStock ? (
              <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-emerald-50 text-emerald-700 text-xs font-bold">
                <CheckCircle2 size={14} /> In Stock ({product.stockQuantity} units available)
              </span>
            ) : (
              <span className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-rose-50 text-rose-700 text-xs font-bold">
                <XCircle size={14} /> Currently Out of Stock
              </span>
            )}
          </div>

          {/* Quantity & Actions */}
          <div className="mt-8 space-y-4">
            <div className="flex items-center gap-4">
              <span className="text-sm font-semibold text-slate-700">Quantity</span>
              <div className="inline-flex items-center border border-slate-300 rounded-xl bg-slate-50">
                <button
                  onClick={() => setQty((q) => Math.max(1, q - 1))}
                  className="p-2.5 hover:bg-slate-200 rounded-l-xl transition"
                >
                  <Minus size={16} />
                </button>
                <span className="w-12 text-center font-bold text-sm">{qty}</span>
                <button
                  onClick={() => setQty((q) => Math.min(product.stockQuantity || 1, q + 1))}
                  disabled={!product.inStock}
                  className="p-2.5 hover:bg-slate-200 rounded-r-xl transition"
                >
                  <Plus size={16} />
                </button>
              </div>
            </div>

            <div className="flex flex-wrap gap-3">
              <button
                onClick={handleAddToCart}
                disabled={!product.inStock}
                className="flex-1 min-w-[160px] h-12 rounded-xl bg-navy-900 hover:bg-brand-500 disabled:bg-slate-300 text-white font-bold inline-flex items-center justify-center gap-2 transition shadow-md"
              >
                <ShoppingCart size={18} /> Add to Cart
              </button>
              <button
                onClick={handleBuyNow}
                disabled={!product.inStock}
                className="flex-1 min-w-[140px] h-12 rounded-xl bg-brand-500 hover:bg-brand-600 disabled:bg-slate-300 text-white font-bold transition shadow-md"
              >
                Buy Now
              </button>
              <button
                onClick={() => (isAuthenticated ? toggleWishlist(product.id) : navigate('/login'))}
                className={`h-12 w-12 rounded-xl border flex items-center justify-center transition ${
                  saved ? 'bg-rose-500 border-rose-500 text-white' : 'border-slate-300 text-slate-600 hover:text-rose-500 hover:border-rose-400'
                }`}
                aria-label="Save to wishlist"
              >
                <Heart size={20} className={saved ? 'fill-white' : ''} />
              </button>
            </div>
          </div>

          <div className="mt-8 pt-6 border-t border-slate-100 grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs text-slate-600">
            <div className="flex items-center gap-2"><Truck size={16} className="text-brand-500" /> Free Express Shipping above ₹999</div>
            <div className="flex items-center gap-2"><ShieldCheck size={16} className="text-emerald-500" /> Verified Inventory &amp; Safe Payment</div>
          </div>
        </div>
      </div>

      {/* Reviews Section */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        <div className="lg:col-span-5 bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm h-fit">
          <h2 className="text-xl font-extrabold text-slate-900 mb-1">Write a Review</h2>
          <p className="text-xs text-slate-500 mb-5">Share your experience with other shoppers</p>

          <form onSubmit={handleReviewSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-2">Rating</label>
              <div className="flex items-center gap-1.5">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    onClick={() => setReviewForm((f) => ({ ...f, rating: star }))}
                    className="p-1"
                  >
                    <Star
                      size={24}
                      className={star <= reviewForm.rating ? 'fill-amber-400 text-amber-400' : 'text-slate-300'}
                    />
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-1">Title</label>
              <input
                type="text"
                required
                value={reviewForm.title}
                onChange={(e) => setReviewForm((f) => ({ ...f, title: e.target.value }))}
                placeholder="Summarize your thoughts"
                className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
              />
            </div>

            <div>
              <label className="block text-sm font-semibold text-slate-700 mb-1">Comment</label>
              <textarea
                rows={4}
                required
                minLength={5}
                value={reviewForm.comment}
                onChange={(e) => setReviewForm((f) => ({ ...f, comment: e.target.value }))}
                placeholder="What did you like or dislike?"
                className="w-full p-3 rounded-xl border border-slate-300 text-sm focus:ring-2 focus:ring-brand-500 outline-none"
              />
            </div>

            <button
              type="submit"
              disabled={submittingReview}
              className="w-full h-11 rounded-xl bg-navy-900 hover:bg-brand-500 text-white font-bold text-sm transition"
            >
              {submittingReview ? 'Submitting...' : 'Submit Review'}
            </button>
          </form>
        </div>

        <div className="lg:col-span-7 space-y-4">
          <h2 className="text-xl font-extrabold text-slate-900">
            Customer Reviews ({reviews.length})
          </h2>
          {reviews.length === 0 ? (
            <div className="bg-white rounded-2xl border border-slate-200 p-10 text-center text-slate-500 text-sm">
              No reviews yet. Be the first to review this product!
            </div>
          ) : (
            reviews.map((r) => (
              <div key={r.id} className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm">
                <div className="flex items-center justify-between gap-3 mb-2">
                  <div className="flex items-center gap-2">
                    <div className="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 font-bold text-xs flex items-center justify-center">
                      {r.userName?.charAt(0) || 'U'}
                    </div>
                    <div>
                      <p className="text-sm font-bold text-slate-900">{r.userName}</p>
                      <p className="text-[11px] text-slate-400">{formatDate(r.createdAt)}</p>
                    </div>
                  </div>
                  <RatingStars rating={r.rating} size={14} />
                </div>
                <h4 className="font-bold text-slate-800 text-sm mt-2">{r.title}</h4>
                <p className="text-sm text-slate-600 mt-1 leading-relaxed">{r.comment}</p>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
