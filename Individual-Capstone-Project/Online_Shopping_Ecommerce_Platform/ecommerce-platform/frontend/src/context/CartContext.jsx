import React, { createContext, useContext, useEffect, useState, useCallback } from 'react';
import toast from 'react-hot-toast';
import { CartAPI, WishlistAPI, extractError } from '../api/client';
import { useAuth } from './AuthContext';

const CartContext = createContext(null);

const emptyCart = { items: [], totalItems: 0, subtotal: 0, taxAmount: 0, shippingFee: 0, totalAmount: 0 };
const emptyWishlist = { items: [], itemCount: 0 };

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [cart, setCart] = useState(emptyCart);
  const [wishlist, setWishlist] = useState(emptyWishlist);
  const [cartLoading, setCartLoading] = useState(false);

  const refreshCart = useCallback(async () => {
    if (!isAuthenticated) {
      setCart(emptyCart);
      return;
    }
    try {
      setCartLoading(true);
      const res = await CartAPI.get();
      setCart(res.data.data || emptyCart);
    } catch {
      setCart(emptyCart);
    } finally {
      setCartLoading(false);
    }
  }, [isAuthenticated]);

  const refreshWishlist = useCallback(async () => {
    if (!isAuthenticated) {
      setWishlist(emptyWishlist);
      return;
    }
    try {
      const res = await WishlistAPI.get();
      setWishlist(res.data.data || emptyWishlist);
    } catch {
      setWishlist(emptyWishlist);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    refreshCart();
    refreshWishlist();
  }, [refreshCart, refreshWishlist]);

  const addToCart = async (productId, quantity = 1) => {
    try {
      const res = await CartAPI.addItem(productId, quantity);
      setCart(res.data.data);
      toast.success('Added to cart');
      return true;
    } catch (err) {
      toast.error(extractError(err, 'Could not add item to cart'));
      return false;
    }
  };

  const updateCartQuantity = async (itemId, quantity) => {
    try {
      const res = await CartAPI.updateItem(itemId, quantity);
      setCart(res.data.data);
    } catch (err) {
      toast.error(extractError(err, 'Could not update quantity'));
    }
  };

  const removeFromCart = async (itemId) => {
    try {
      const res = await CartAPI.removeItem(itemId);
      setCart(res.data.data);
      toast.success('Removed from cart');
    } catch (err) {
      toast.error(extractError(err, 'Could not remove item'));
    }
  };

  const toggleWishlist = async (productId) => {
    const exists = wishlist.items?.some((i) => i.product.id === productId);
    try {
      if (exists) {
        const res = await WishlistAPI.remove(productId);
        setWishlist(res.data.data);
        toast.success('Removed from wishlist');
      } else {
        const res = await WishlistAPI.add(productId);
        setWishlist(res.data.data);
        toast.success('Saved to wishlist');
      }
      return true;
    } catch (err) {
      toast.error(extractError(err, 'Could not update wishlist'));
      return false;
    }
  };

  const isWishlisted = (productId) => !!wishlist.items?.some((i) => i.product.id === productId);

  return (
    <CartContext.Provider
      value={{
        cart,
        wishlist,
        cartLoading,
        refreshCart,
        refreshWishlist,
        addToCart,
        updateCartQuantity,
        removeFromCart,
        toggleWishlist,
        isWishlisted,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export const useCart = () => useContext(CartContext);
