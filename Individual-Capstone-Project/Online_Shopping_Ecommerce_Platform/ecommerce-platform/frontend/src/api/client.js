import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('novakart_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/login')) {
      const hasToken = localStorage.getItem('novakart_token');
      if (hasToken) {
        localStorage.removeItem('novakart_token');
        localStorage.removeItem('novakart_user');
      }
    }
    return Promise.reject(error);
  }
);

export const extractError = (err, fallback = 'Something went wrong. Please try again.') =>
  err?.response?.data?.message || err?.message || fallback;

export const AuthAPI = {
  register: (payload) => api.post('/auth/register', payload),
  login: (payload) => api.post('/auth/login', payload),
  me: () => api.get('/auth/me'),
  updateMe: (payload) => api.put('/auth/me', payload),
  getAddresses: () => api.get('/auth/addresses'),
  addAddress: (payload) => api.post('/auth/addresses', payload),
  deleteAddress: (id) => api.delete(`/auth/addresses/${id}`),
  listUsers: () => api.get('/auth/admin/users'),
};

export const ProductAPI = {
  list: (params) => api.get('/products', { params }),
  listAdminAll: () => api.get('/products/admin/all'),
  get: (id) => api.get(`/products/${id}`),
  create: (payload) => api.post('/products', payload),
  update: (id, payload) => api.put(`/products/${id}`, payload),
  remove: (id) => api.delete(`/products/${id}`),
  getReviews: (id) => api.get(`/products/${id}/reviews`),
  addReview: (id, payload) => api.post(`/products/${id}/reviews`, payload),
};

export const CategoryAPI = {
  list: () => api.get('/categories'),
  create: (payload) => api.post('/categories', payload),
  update: (id, payload) => api.put(`/categories/${id}`, payload),
  remove: (id) => api.delete(`/categories/${id}`),
};

export const WishlistAPI = {
  get: () => api.get('/wishlist'),
  add: (productId) => api.post(`/wishlist/items/${productId}`),
  remove: (productId) => api.delete(`/wishlist/items/${productId}`),
};

export const CartAPI = {
  get: () => api.get('/cart'),
  addItem: (productId, quantity = 1) => api.post('/cart/items', { productId, quantity }),
  updateItem: (itemId, quantity) => api.put(`/cart/items/${itemId}`, { quantity }),
  removeItem: (itemId) => api.delete(`/cart/items/${itemId}`),
  clear: () => api.delete('/cart'),
};

export const InventoryAPI = {
  listAll: () => api.get('/inventory'),
  getByProduct: (productId) => api.get(`/inventory/product/${productId}`),
  update: (productId, payload) => api.put(`/inventory/product/${productId}`, payload),
};

export const OrderAPI = {
  checkout: (payload) => api.post('/orders/checkout', payload),
  myOrders: () => api.get('/orders/my'),
  get: (id) => api.get(`/orders/${id}`),
  cancel: (id) => api.post(`/orders/${id}/cancel`),
  listAllAdmin: () => api.get('/orders/admin/all'),
  dashboard: () => api.get('/orders/admin/dashboard'),
};

export const PaymentAPI = {
  getByOrder: (orderId) => api.get(`/payments/order/${orderId}`),
  getByTxn: (txnId) => api.get(`/payments/transaction/${txnId}`),
};

export const DeliveryAPI = {
  track: (trackingId) => api.get(`/deliveries/track/${trackingId}`),
  getByOrder: (orderId) => api.get(`/deliveries/order/${orderId}`),
  listAll: () => api.get('/deliveries'),
  updateStage: (trackingId, payload) => api.put(`/deliveries/${trackingId}/stage`, payload),
};

export default api;
