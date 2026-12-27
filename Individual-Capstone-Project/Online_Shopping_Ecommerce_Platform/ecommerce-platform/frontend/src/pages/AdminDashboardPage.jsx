import React, { useEffect, useState, useCallback } from 'react';
import toast from 'react-hot-toast';
import {
  LayoutDashboard, Package, Tags, Boxes, ShoppingBag, Truck,
  Users, IndianRupee, Plus, Pencil, Trash2, AlertTriangle, Save,
} from 'lucide-react';
import {
  OrderAPI, ProductAPI, CategoryAPI, InventoryAPI, DeliveryAPI, extractError,
} from '../api/client';
import { formatINR, formatDateTime, statusBadgeClass, DELIVERY_STAGES } from '../utils/format';
import Loader from '../components/Loader';

const TABS = [
  { id: 'overview', label: 'Overview', icon: LayoutDashboard },
  { id: 'products', label: 'Products', icon: Package },
  { id: 'categories', label: 'Categories', icon: Tags },
  { id: 'inventory', label: 'Inventory', icon: Boxes },
  { id: 'orders', label: 'Orders & Delivery', icon: ShoppingBag },
];

const emptyProductForm = {
  sku: '', name: '', description: '', price: '', originalPrice: '',
  imageUrl: '/images/products/laptop.svg', brand: '', categoryId: '',
  initialStock: 20, featured: false, trending: false, active: true,
};

export default function AdminDashboardPage() {
  const [tab, setTab] = useState('overview');
  const [loading, setLoading] = useState(true);
  const [dashboard, setDashboard] = useState(null);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [inventory, setInventory] = useState([]);
  const [orders, setOrders] = useState([]);

  const [productForm, setProductForm] = useState(emptyProductForm);
  const [editingProductId, setEditingProductId] = useState(null);
  const [catForm, setCatForm] = useState({ name: '', description: '', icon: 'Package' });
  const [stockDrafts, setStockDrafts] = useState({});
  const [stageDrafts, setStageDrafts] = useState({});

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const [dRes, pRes, cRes, iRes, oRes] = await Promise.all([
        OrderAPI.dashboard(),
        ProductAPI.listAdminAll(),
        CategoryAPI.list(),
        InventoryAPI.listAll(),
        OrderAPI.listAllAdmin(),
      ]);
      setDashboard(dRes.data.data);
      setProducts(pRes.data.data || []);
      setCategories(cRes.data.data || []);
      setInventory(iRes.data.data || []);
      setOrders(oRes.data.data || []);
    } catch (err) {
      toast.error(extractError(err, 'Failed to load admin data'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleSaveProduct = async (e) => {
    e.preventDefault();
    const payload = {
      ...productForm,
      price: Number(productForm.price),
      originalPrice: productForm.originalPrice ? Number(productForm.originalPrice) : null,
      categoryId: Number(productForm.categoryId),
      initialStock: Number(productForm.initialStock),
    };
    try {
      if (editingProductId) {
        await ProductAPI.update(editingProductId, payload);
        toast.success('Product updated');
      } else {
        await ProductAPI.create(payload);
        toast.success('Product added');
      }
      setProductForm(emptyProductForm);
      setEditingProductId(null);
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const startEditProduct = (p) => {
    setEditingProductId(p.id);
    setProductForm({
      sku: p.sku, name: p.name, description: p.description, price: p.price,
      originalPrice: p.originalPrice || '', imageUrl: p.imageUrl, brand: p.brand,
      categoryId: p.categoryId, initialStock: p.stockQuantity,
      featured: p.featured, trending: p.trending, active: p.active,
    });
    setTab('products');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDeleteProduct = async (id) => {
    if (!window.confirm('Deactivate this product from the store catalog?')) return;
    try {
      await ProductAPI.remove(id);
      toast.success('Product removed from catalog');
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleAddCategory = async (e) => {
    e.preventDefault();
    try {
      await CategoryAPI.create(catForm);
      toast.success('Category created');
      setCatForm({ name: '', description: '', icon: 'Package' });
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleUpdateStock = async (productId, currentQty, reorderLevel) => {
    const qty = stockDrafts[productId] ?? currentQty;
    try {
      await InventoryAPI.update(productId, { quantityAvailable: Number(qty), reorderLevel });
      toast.success('Inventory updated');
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleUpdateStage = async (trackingId, currentStage) => {
    const draft = stageDrafts[trackingId] || { stage: currentStage, location: '', note: '' };
    try {
      await DeliveryAPI.updateStage(trackingId, draft);
      toast.success(`Delivery updated to ${draft.stage.replaceAll('_', ' ')}`);
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  if (loading && !dashboard) return <Loader label="Loading Admin Dashboard..." />;

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-slate-900">Admin Dashboard</h1>
          <p className="text-sm text-slate-500">Manage products, categories, inventory, orders &amp; delivery tracking</p>
        </div>
        <div className="flex flex-wrap gap-2">
          {TABS.map((t) => {
            const Icon = t.icon;
            return (
              <button
                key={t.id}
                onClick={() => setTab(t.id)}
                className={`inline-flex items-center gap-1.5 px-4 py-2 rounded-xl text-sm font-semibold transition ${
                  tab === t.id
                    ? 'bg-navy-900 text-white shadow-md'
                    : 'bg-white border border-slate-200 text-slate-700 hover:bg-slate-50'
                }`}
              >
                <Icon size={16} /> {t.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        {[
          { label: 'Total Products', value: dashboard?.totalProducts ?? 0, icon: Package, color: 'bg-indigo-50 text-indigo-600' },
          { label: 'Total Customers', value: dashboard?.totalCustomers ?? 0, icon: Users, color: 'bg-emerald-50 text-emerald-600' },
          { label: 'Total Orders', value: dashboard?.totalOrders ?? 0, icon: ShoppingBag, color: 'bg-brand-50 text-brand-600' },
          { label: 'Total Revenue', value: formatINR(dashboard?.totalRevenue ?? 0), icon: IndianRupee, color: 'bg-violet-50 text-violet-600' },
        ].map((kpi) => {
          const Icon = kpi.icon;
          return (
            <div key={kpi.label} className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm flex items-center justify-between">
              <div>
                <p className="text-xs font-bold uppercase tracking-wider text-slate-500">{kpi.label}</p>
                <p className="text-2xl font-extrabold text-slate-900 mt-1">{kpi.value}</p>
              </div>
              <div className={`w-12 h-12 rounded-2xl flex items-center justify-center ${kpi.color}`}>
                <Icon size={24} />
              </div>
            </div>
          );
        })}
      </div>

      {/* OVERVIEW */}
      {tab === 'overview' && (
        <div className="bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden">
          <div className="p-5 border-b border-slate-200 flex items-center justify-between">
            <h2 className="text-lg font-extrabold text-slate-900">Recent Orders</h2>
            {dashboard?.lowStockCount > 0 && (
              <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-amber-50 text-amber-700 text-xs font-bold">
                <AlertTriangle size={14} /> {dashboard.lowStockCount} Low Stock Alert{dashboard.lowStockCount > 1 ? 's' : ''}
              </span>
            )}
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">Order #</th>
                  <th className="px-5 py-3">Customer</th>
                  <th className="px-5 py-3">Amount</th>
                  <th className="px-5 py-3">Payment</th>
                  <th className="px-5 py-3">Status</th>
                  <th className="px-5 py-3">Tracking ID</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {(dashboard?.recentOrders || []).map((o) => (
                  <tr key={o.id} className="hover:bg-slate-50">
                    <td className="px-5 py-3 font-mono font-bold text-slate-900">{o.orderNumber}</td>
                    <td className="px-5 py-3">{o.customerName}</td>
                    <td className="px-5 py-3 font-bold">{formatINR(o.totalAmount)}</td>
                    <td className="px-5 py-3">{o.paymentMethod} ({o.paymentStatus})</td>
                    <td className="px-5 py-3">
                      <span className={`inline-flex items-center whitespace-nowrap px-2.5 py-1 rounded-full text-xs font-bold ring-1 ${statusBadgeClass(o.status)}`}>
                        {o.status.replaceAll('_', ' ')}
                      </span>
                    </td>
                    <td className="px-5 py-3 font-mono text-xs text-indigo-600">{o.trackingId || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* PRODUCTS CRUD */}
      {tab === 'products' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          <form onSubmit={handleSaveProduct} className="lg:col-span-4 bg-white rounded-3xl border border-slate-200/80 p-5 shadow-sm space-y-3 h-fit">
            <h2 className="text-lg font-extrabold text-slate-900 flex items-center gap-2">
              {editingProductId ? <Pencil size={18} /> : <Plus size={18} />}
              {editingProductId ? 'Edit Product' : 'Add New Product'}
            </h2>
            <input required placeholder="SKU (e.g. NK-NEW-001)" value={productForm.sku} onChange={(e) => setProductForm({ ...productForm, sku: e.target.value })} className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            <input required placeholder="Product Name" value={productForm.name} onChange={(e) => setProductForm({ ...productForm, name: e.target.value })} className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            <textarea required rows={3} placeholder="Description" value={productForm.description} onChange={(e) => setProductForm({ ...productForm, description: e.target.value })} className="w-full p-3 rounded-xl border border-slate-300 text-sm" />
            <div className="grid grid-cols-2 gap-2">
              <input required type="number" step="0.01" placeholder="Price (₹)" value={productForm.price} onChange={(e) => setProductForm({ ...productForm, price: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input type="number" step="0.01" placeholder="MRP (₹)" value={productForm.originalPrice} onChange={(e) => setProductForm({ ...productForm, originalPrice: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            </div>
            <div className="grid grid-cols-2 gap-2">
              <input required placeholder="Brand" value={productForm.brand} onChange={(e) => setProductForm({ ...productForm, brand: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required type="number" min="0" placeholder="Stock" value={productForm.initialStock} onChange={(e) => setProductForm({ ...productForm, initialStock: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            </div>
            <select required value={productForm.categoryId} onChange={(e) => setProductForm({ ...productForm, categoryId: e.target.value })} className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm bg-white">
              <option value="">Select Category</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            <input required placeholder="Image URL" value={productForm.imageUrl} onChange={(e) => setProductForm({ ...productForm, imageUrl: e.target.value })} className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            <div className="flex gap-4 text-xs font-medium text-slate-700">
              <label className="flex items-center gap-1.5"><input type="checkbox" checked={productForm.featured} onChange={(e) => setProductForm({ ...productForm, featured: e.target.checked })} /> Featured</label>
              <label className="flex items-center gap-1.5"><input type="checkbox" checked={productForm.trending} onChange={(e) => setProductForm({ ...productForm, trending: e.target.checked })} /> Trending</label>
            </div>
            <div className="flex gap-2 pt-1">
              <button type="submit" className="flex-1 h-10 rounded-xl bg-brand-500 hover:bg-brand-600 text-white font-bold text-sm">
                {editingProductId ? 'Save Changes' : 'Create Product'}
              </button>
              {editingProductId && (
                <button type="button" onClick={() => { setEditingProductId(null); setProductForm(emptyProductForm); }} className="px-4 h-10 rounded-xl bg-slate-100 text-slate-700 font-semibold text-sm">
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="lg:col-span-8 bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                  <tr>
                    <th className="px-4 py-3">Product</th>
                    <th className="px-4 py-3">Category</th>
                    <th className="px-4 py-3">Price</th>
                    <th className="px-4 py-3">Stock</th>
                    <th className="px-4 py-3">Status</th>
                    <th className="px-4 py-3 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {products.map((p) => (
                    <tr key={p.id} className="hover:bg-slate-50">
                      <td className="px-4 py-3 flex items-center gap-3">
                        <img src={p.imageUrl} alt={p.name} className="w-10 h-9 rounded-lg bg-slate-100 object-cover" />
                        <div>
                          <p className="font-bold text-slate-900 line-clamp-1">{p.name}</p>
                          <p className="text-[11px] font-mono text-slate-400">{p.sku}</p>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-xs">{p.categoryName}</td>
                      <td className="px-4 py-3 font-bold">{formatINR(p.price)}</td>
                      <td className="px-4 py-3 font-semibold">{p.stockQuantity}</td>
                      <td className="px-4 py-3">
                        <span className={`px-2 py-0.5 rounded-full text-[11px] font-bold ${p.active ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-100 text-slate-500'}`}>
                          {p.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right whitespace-nowrap">
                        <button onClick={() => startEditProduct(p)} className="p-1.5 text-indigo-600 hover:bg-indigo-50 rounded-lg mr-1"><Pencil size={15} /></button>
                        {p.active && <button onClick={() => handleDeleteProduct(p.id)} className="p-1.5 text-rose-500 hover:bg-rose-50 rounded-lg"><Trash2 size={15} /></button>}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* CATEGORIES */}
      {tab === 'categories' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
          <form onSubmit={handleAddCategory} className="lg:col-span-4 bg-white rounded-3xl border border-slate-200/80 p-5 shadow-sm space-y-3 h-fit">
            <h2 className="text-lg font-extrabold text-slate-900">Add Category</h2>
            <input required placeholder="Category Name" value={catForm.name} onChange={(e) => setCatForm({ ...catForm, name: e.target.value })} className="w-full h-10 px-3 rounded-xl border border-slate-300 text-sm" />
            <textarea rows={3} placeholder="Description" value={catForm.description} onChange={(e) => setCatForm({ ...catForm, description: e.target.value })} className="w-full p-3 rounded-xl border border-slate-300 text-sm" />
            <button type="submit" className="w-full h-10 rounded-xl bg-navy-900 hover:bg-brand-500 text-white font-bold text-sm">Create Category</button>
          </form>
          <div className="lg:col-span-8 grid grid-cols-1 sm:grid-cols-2 gap-4">
            {categories.map((c) => (
              <div key={c.id} className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm">
                <p className="font-extrabold text-slate-900">{c.name}</p>
                <p className="text-xs font-mono text-indigo-600 mt-0.5">/{c.slug}</p>
                <p className="text-xs text-slate-500 mt-2">{c.description}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* INVENTORY */}
      {tab === 'inventory' && (
        <div className="bg-white rounded-3xl border border-slate-200/80 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3">SKU</th>
                  <th className="px-5 py-3">Product</th>
                  <th className="px-5 py-3">Category</th>
                  <th className="px-5 py-3">Available Stock</th>
                  <th className="px-5 py-3">Health</th>
                  <th className="px-5 py-3 text-right">Update</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {inventory.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50">
                    <td className="px-5 py-3 font-mono text-xs text-slate-600">{item.sku}</td>
                    <td className="px-5 py-3 font-bold text-slate-900">{item.productName}</td>
                    <td className="px-5 py-3 text-xs text-slate-500">{item.categoryName}</td>
                    <td className="px-5 py-3">
                      <input
                        type="number"
                        min="0"
                        value={stockDrafts[item.productId] ?? item.quantityAvailable}
                        onChange={(e) => setStockDrafts({ ...stockDrafts, [item.productId]: e.target.value })}
                        className="w-24 h-9 px-2.5 rounded-lg border border-slate-300 text-sm font-bold"
                      />
                    </td>
                    <td className="px-5 py-3">
                      <span className={`px-2.5 py-1 rounded-full text-xs font-bold ${item.lowStock ? 'bg-amber-50 text-amber-700' : 'bg-emerald-50 text-emerald-700'}`}>
                        {item.lowStock ? 'Low Stock' : 'Healthy'}
                      </span>
                    </td>
                    <td className="px-5 py-3 text-right">
                      <button
                        onClick={() => handleUpdateStock(item.productId, item.quantityAvailable, item.reorderLevel)}
                        className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-navy-900 hover:bg-brand-500 text-white text-xs font-bold transition"
                      >
                        <Save size={13} /> Save
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ORDERS & DELIVERY UPDATES */}
      {tab === 'orders' && (
        <div className="space-y-4">
          {orders.map((o) => {
            const draft = stageDrafts[o.trackingId] || { stage: o.deliveryStage || 'PROCESSING', location: '', note: '' };
            return (
              <div key={o.id} className="bg-white rounded-2xl border border-slate-200/80 p-5 shadow-sm space-y-4">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <span className="font-mono font-extrabold text-slate-900">{o.orderNumber}</span>
                    <span className="mx-2 text-slate-300">|</span>
                    <span className="text-sm font-semibold text-slate-700">{o.customerName} ({o.customerEmail})</span>
                    <p className="text-xs text-slate-500 mt-0.5">{formatDateTime(o.createdAt)} · {o.items.length} item(s) · {formatINR(o.totalAmount)} · {o.paymentMethod}</p>
                  </div>
                  <span className={`inline-flex items-center whitespace-nowrap px-3 py-1 rounded-full text-xs font-bold ring-1 ${statusBadgeClass(o.status)}`}>
                    {o.status.replaceAll('_', ' ')}
                  </span>
                </div>

                {o.trackingId && o.status !== 'CANCELLED' && (
                  <div className="bg-slate-50 rounded-xl p-3.5 flex flex-col md:flex-row md:items-center gap-3">
                    <span className="text-xs font-mono font-bold text-indigo-600 flex items-center gap-1.5 shrink-0">
                      <Truck size={15} /> {o.trackingId}
                    </span>
                    <select
                      value={draft.stage}
                      onChange={(e) => setStageDrafts({ ...stageDrafts, [o.trackingId]: { ...draft, stage: e.target.value } })}
                      className="h-9 py-0 leading-9 px-3 rounded-lg border border-slate-300 bg-white text-xs font-semibold"
                    >
                      {DELIVERY_STAGES.map((s) => (
                        <option key={s.key} value={s.key}>{s.label}</option>
                      ))}
                    </select>
                    <input
                      placeholder="Location (optional)"
                      value={draft.location}
                      onChange={(e) => setStageDrafts({ ...stageDrafts, [o.trackingId]: { ...draft, location: e.target.value } })}
                      className="h-9 px-3 rounded-lg border border-slate-300 bg-white text-xs flex-1"
                    />
                    <input
                      placeholder="Status note (optional)"
                      value={draft.note}
                      onChange={(e) => setStageDrafts({ ...stageDrafts, [o.trackingId]: { ...draft, note: e.target.value } })}
                      className="h-9 px-3 rounded-lg border border-slate-300 bg-white text-xs flex-1"
                    />
                    <button
                      onClick={() => handleUpdateStage(o.trackingId, o.deliveryStage)}
                      className="h-9 px-4 rounded-lg bg-brand-500 hover:bg-brand-600 text-white text-xs font-bold shrink-0"
                    >
                      Update Stage
                    </button>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
