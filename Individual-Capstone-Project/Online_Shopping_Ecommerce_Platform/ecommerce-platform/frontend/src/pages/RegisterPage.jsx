import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { UserPlus, User, Mail, Phone, Lock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { extractError } from '../api/client';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: '',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.fullName.trim().length < 2) return setError('Full name must be at least 2 characters.');
    if (!/^[0-9+\-\s]{10,15}$/.test(form.phone.trim())) return setError('Enter a valid 10-digit phone number.');
    if (form.password.length < 6) return setError('Password must be at least 6 characters.');
    if (form.password !== form.confirmPassword) return setError('Passwords do not match.');

    try {
      setSubmitting(true);
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        password: form.password,
      });
      toast.success('Account created! Welcome to NovaKart.');
      navigate('/', { replace: true });
    } catch (err) {
      setError(extractError(err, 'Registration failed. Please check your details.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-[calc(100vh-140px)] flex items-center justify-center px-4 py-12">
      <div className="w-full max-w-md bg-white rounded-3xl shadow-xl border border-slate-200/80 p-8">
        <div className="text-center mb-7">
          <div className="w-12 h-12 rounded-2xl bg-indigo-600 text-white flex items-center justify-center mx-auto mb-3 shadow-lg shadow-indigo-500/30">
            <UserPlus size={24} />
          </div>
          <h1 className="text-2xl font-extrabold text-slate-900">Create Your Account</h1>
          <p className="text-sm text-slate-500 mt-1">Start shopping with fast checkout &amp; order tracking</p>
        </div>

        {error && (
          <div className="mb-4 px-4 py-3 rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-sm font-medium">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          {[
            { name: 'fullName', label: 'Full Name', type: 'text', placeholder: 'Rahul Verma', icon: User },
            { name: 'email', label: 'Email Address', type: 'email', placeholder: 'rahul@example.com', icon: Mail },
            { name: 'phone', label: 'Phone Number', type: 'tel', placeholder: '9876543210', icon: Phone },
            { name: 'password', label: 'Password', type: 'password', placeholder: 'Minimum 6 characters', icon: Lock },
            { name: 'confirmPassword', label: 'Confirm Password', type: 'password', placeholder: 'Re-enter password', icon: Lock },
          ].map((field) => {
            const Icon = field.icon;
            return (
              <div key={field.name}>
                <label className="block text-sm font-semibold text-slate-700 mb-1.5">{field.label}</label>
                <div className="relative">
                  <Icon size={17} className="absolute left-3.5 top-3.5 text-slate-400" />
                  <input
                    name={field.name}
                    type={field.type}
                    value={form[field.name]}
                    onChange={handleChange}
                    required
                    placeholder={field.placeholder}
                    className="w-full h-11 pl-10 pr-4 rounded-xl border border-slate-300 focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 outline-none text-sm"
                  />
                </div>
              </div>
            );
          })}

          <button
            type="submit"
            disabled={submitting}
            className="w-full h-12 rounded-xl bg-brand-500 hover:bg-brand-600 disabled:bg-slate-400 text-white font-bold inline-flex items-center justify-center gap-2 transition shadow-md"
          >
            <UserPlus size={18} />
            {submitting ? 'Creating Account...' : 'Create Account'}
          </button>
        </form>

        <p className="text-center text-sm text-slate-600 mt-6">
          Already have an account?{' '}
          <Link to="/login" className="font-bold text-indigo-600 hover:text-indigo-700">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
