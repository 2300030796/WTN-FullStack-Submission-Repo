import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { User, MapPin, Plus, Trash2, Package, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { AuthAPI, OrderAPI, extractError } from '../api/client';
import { formatINR, statusBadgeClass } from '../utils/format';

export default function ProfilePage() {
  const { user, refreshUser } = useAuth();
  const [profile, setProfile] = useState({ fullName: user?.fullName || '', phone: user?.phone || '' });
  const [addresses, setAddresses] = useState([]);
  const [orders, setOrders] = useState([]);
  const [saving, setSaving] = useState(false);

  const [newAddr, setNewAddr] = useState({
    recipientName: user?.fullName || '',
    phone: user?.phone || '',
    streetAddress: '',
    city: '',
    state: '',
    postalCode: '',
    country: 'India',
    defaultAddress: true,
  });

  const loadAll = async () => {
    const [aRes, oRes] = await Promise.all([AuthAPI.getAddresses(), OrderAPI.myOrders()]);
    setAddresses(aRes.data.data || []);
    setOrders(oRes.data.data || []);
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    try {
      setSaving(true);
      await AuthAPI.updateMe(profile);
      await refreshUser();
      toast.success('Profile updated');
    } catch (err) {
      toast.error(extractError(err));
    } finally {
      setSaving(false);
    }
  };

  const handleAddAddress = async (e) => {
    e.preventDefault();
    try {
      await AuthAPI.addAddress(newAddr);
      toast.success('Address saved');
      setNewAddr({
        recipientName: user?.fullName || '',
        phone: user?.phone || '',
        streetAddress: '',
        city: '',
        state: '',
        postalCode: '',
        country: 'India',
        defaultAddress: false,
      });
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const handleDeleteAddress = async (id) => {
    try {
      await AuthAPI.deleteAddress(id);
      toast.success('Address removed');
      loadAll();
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-brand-500 to-indigo-600 text-white text-2xl font-extrabold flex items-center justify-center shadow-md">
            {user?.fullName?.charAt(0) || 'U'}
          </div>
          <div>
            <h1 className="text-2xl font-extrabold text-slate-900">{user?.fullName}</h1>
            <p className="text-sm text-slate-500">{user?.email} · {user?.phone}</p>
            <span className="inline-block mt-1 px-2.5 py-0.5 rounded-full bg-indigo-50 text-indigo-700 text-xs font-bold">
              {user?.role?.replace('ROLE_', '')}
            </span>
          </div>
        </div>
        <Link to="/orders" className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-xl bg-slate-100 hover:bg-slate-200 text-sm font-bold text-slate-800">
          <Package size={16} /> View All Orders ({orders.length})
        </Link>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Profile Form */}
        <div className="lg:col-span-5 space-y-6">
          <form onSubmit={handleSaveProfile} className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-4">
            <h2 className="text-lg font-extrabold text-slate-900 flex items-center gap-2">
              <User size={19} className="text-brand-500" /> Personal Information
            </h2>
            <div>
              <label className="block text-xs font-bold text-slate-600 mb-1">Full Name</label>
              <input
                required
                value={profile.fullName}
                onChange={(e) => setProfile({ ...profile, fullName: e.target.value })}
                className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-brand-500"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-600 mb-1">Phone Number</label>
              <input
                required
                value={profile.phone}
                onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
                className="w-full h-11 px-3 rounded-xl border border-slate-300 text-sm outline-none focus:ring-2 focus:ring-brand-500"
              />
            </div>
            <div>
              <label className="block text-xs font-bold text-slate-600 mb-1">Email (read-only)</label>
              <input disabled value={user?.email || ''} className="w-full h-11 px-3 rounded-xl border border-slate-200 bg-slate-50 text-slate-500 text-sm" />
            </div>
            <button type="submit" disabled={saving} className="w-full h-11 rounded-xl bg-navy-900 hover:bg-brand-500 text-white font-bold text-sm transition">
              {saving ? 'Saving...' : 'Update Profile'}
            </button>
          </form>

          {/* Recent Orders mini */}
          <div className="bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-extrabold text-slate-900">Recent Orders</h2>
              <Link to="/orders" className="text-xs font-bold text-indigo-600 inline-flex items-center gap-1">See all <ArrowRight size={13} /></Link>
            </div>
            {orders.length === 0 ? (
              <p className="text-sm text-slate-500">No orders yet.</p>
            ) : (
              orders.slice(0, 3).map((o) => (
                <div key={o.id} className="p-3 rounded-xl bg-slate-50 flex items-center justify-between gap-2 text-xs">
                  <div>
                    <p className="font-mono font-bold text-slate-800">{o.orderNumber}</p>
                    <p className="text-slate-500">{formatINR(o.totalAmount)}</p>
                  </div>
                  <span className={`px-2.5 py-1 rounded-full font-bold ring-1 ${statusBadgeClass(o.status)}`}>
                    {o.status.replaceAll('_', ' ')}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Addresses */}
        <div className="lg:col-span-7 bg-white rounded-3xl border border-slate-200/80 p-6 shadow-sm space-y-5">
          <h2 className="text-lg font-extrabold text-slate-900 flex items-center gap-2">
            <MapPin size={19} className="text-indigo-600" /> Saved Shipping Addresses
          </h2>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {addresses.map((a) => (
              <div key={a.id} className="p-4 rounded-2xl border border-slate-200 bg-slate-50/70 relative">
                {a.defaultAddress && (
                  <span className="absolute top-3 right-10 text-[10px] font-bold uppercase px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-700">
                    Default
                  </span>
                )}
                <button
                  onClick={() => handleDeleteAddress(a.id)}
                  className="absolute top-2.5 right-2.5 p-1 text-slate-400 hover:text-rose-500"
                  aria-label="Delete address"
                >
                  <Trash2 size={15} />
                </button>
                <p className="font-bold text-sm text-slate-900">{a.recipientName}</p>
                <p className="text-xs text-slate-600 mt-1">{a.streetAddress}</p>
                <p className="text-xs text-slate-600">{a.city}, {a.state} - {a.postalCode}</p>
                <p className="text-xs text-slate-500 mt-1">{a.phone}</p>
              </div>
            ))}
          </div>

          <form onSubmit={handleAddAddress} className="pt-4 border-t border-slate-200 space-y-3">
            <h3 className="text-sm font-bold text-slate-800 flex items-center gap-1.5">
              <Plus size={16} /> Add New Address
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input required placeholder="Recipient Name" value={newAddr.recipientName} onChange={(e) => setNewAddr({ ...newAddr, recipientName: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required placeholder="Phone" value={newAddr.phone} onChange={(e) => setNewAddr({ ...newAddr, phone: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required placeholder="Street Address" value={newAddr.streetAddress} onChange={(e) => setNewAddr({ ...newAddr, streetAddress: e.target.value })} className="sm:col-span-2 h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required placeholder="City" value={newAddr.city} onChange={(e) => setNewAddr({ ...newAddr, city: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required placeholder="State" value={newAddr.state} onChange={(e) => setNewAddr({ ...newAddr, state: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <input required placeholder="Postal Code" value={newAddr.postalCode} onChange={(e) => setNewAddr({ ...newAddr, postalCode: e.target.value })} className="h-10 px-3 rounded-xl border border-slate-300 text-sm" />
              <button type="submit" className="h-10 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-bold text-sm transition">
                Save Address
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}
