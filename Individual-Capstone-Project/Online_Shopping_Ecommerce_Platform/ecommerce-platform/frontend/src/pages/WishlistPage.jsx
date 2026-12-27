import React from 'react';
import { Link } from 'react-router-dom';
import { Heart, ShoppingCart, Trash2, ArrowRight } from 'lucide-react';
import { useCart } from '../context/CartContext';
import { formatINR } from '../utils/format';

export default function WishlistPage() {
  const { wishlist, toggleWishlist, addToCart } = useCart();

  const handleMoveToCart = async (product) => {
    const ok = await addToCart(product.id, 1);
    if (ok) await toggleWishlist(product.id);
  };

  if (!wishlist.items || wishlist.items.length === 0) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-20 text-center">
        <div className="bg-white rounded-3xl border border-slate-200 p-12 shadow-sm">
          <div className="w-20 h-20 rounded-full bg-rose-50 text-rose-400 flex items-center justify-center mx-auto mb-5">
            <Heart size={36} />
          </div>
          <h1 className="text-2xl font-extrabold text-slate-900">Your wishlist is empty</h1>
          <p className="text-slate-500 mt-2 mb-6 text-sm">Save products you love and move them to your cart anytime.</p>
          <Link
            to="/products"
            className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-navy-900 hover:bg-brand-500 text-white font-bold transition"
          >
            Explore Catalog <ArrowRight size={18} />
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <h1 className="text-3xl font-extrabold text-slate-900 mb-6">
        My Wishlist <span className="text-lg font-medium text-slate-500">({wishlist.itemCount} saved)</span>
      </h1>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        {wishlist.items.map(({ id, product }) => (
          <div key={id} className="bg-white rounded-2xl border border-slate-200/80 overflow-hidden shadow-sm flex flex-col">
            <Link to={`/products/${product.id}`} className="aspect-[5/4] bg-slate-50 overflow-hidden">
              <img src={product.imageUrl} alt={product.name} className="w-full h-full object-cover" />
            </Link>
            <div className="p-4 flex flex-col flex-1">
              <p className="text-xs font-semibold text-indigo-600 uppercase">{product.categoryName}</p>
              <Link to={`/products/${product.id}`} className="font-bold text-slate-900 text-sm line-clamp-2 mt-1 hover:text-brand-600">
                {product.name}
              </Link>
              <p className="text-lg font-extrabold text-slate-900 mt-2 mb-4">{formatINR(product.price)}</p>

              <div className="mt-auto flex gap-2">
                <button
                  onClick={() => handleMoveToCart(product)}
                  disabled={!product.inStock}
                  className="flex-1 inline-flex items-center justify-center gap-1.5 h-10 rounded-xl bg-navy-900 hover:bg-brand-500 disabled:bg-slate-200 text-white text-xs font-bold transition"
                >
                  <ShoppingCart size={14} /> Move to Cart
                </button>
                <button
                  onClick={() => toggleWishlist(product.id)}
                  className="w-10 h-10 rounded-xl border border-slate-200 text-rose-500 hover:bg-rose-50 flex items-center justify-center transition"
                  aria-label="Remove from wishlist"
                >
                  <Trash2 size={16} />
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
