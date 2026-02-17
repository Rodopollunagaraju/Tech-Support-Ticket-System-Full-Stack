import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { extractError } from '../utils/helpers';
import toast from 'react-hot-toast';
import { Ticket, Eye, EyeOff, LogIn } from 'lucide-react';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [show, setShow] = useState(false);
  const [loading, setLoading] = useState(false);

  const handle = (e) => setForm(p => ({ ...p, [e.target.name]: e.target.value }));

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const user = await login(form.email, form.password);
      toast.success(`Welcome back, ${user.name}!`);
      navigate('/dashboard');
    } catch (err) {
      toast.error(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  const fillDemo = (email) => setForm({ email, password: 'password123' });

  return (
    <div className="min-h-screen bg-slate-950 flex items-center justify-center p-4">
      {/* Background grid */}
      <div className="absolute inset-0 bg-[linear-gradient(rgba(99,102,241,0.03)_1px,transparent_1px),linear-gradient(90deg,rgba(99,102,241,0.03)_1px,transparent_1px)] bg-[size:64px_64px]" />

      <div className="relative w-full max-w-md animate-slide-up">
        {/* Logo */}
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-14 h-14 rounded-2xl bg-indigo-600/20 border border-indigo-500/30 mb-4">
            <Ticket className="w-7 h-7 text-indigo-400" />
          </div>
          <h1 className="text-2xl font-semibold text-white tracking-tight">SupportDesk</h1>
          <p className="text-slate-400 text-sm mt-1">IT Ticket Management System</p>
        </div>

        {/* Card */}
        <div className="card p-8">
          <h2 className="text-lg font-semibold text-white mb-6">Sign in to your account</h2>

          <form onSubmit={submit} className="space-y-4">
            <div>
              <label className="label">Email address</label>
              <input name="email" type="email" className="input" placeholder="you@company.com"
                     value={form.email} onChange={handle} required />
            </div>
            <div>
              <label className="label">Password</label>
              <div className="relative">
                <input name="password" type={show ? 'text' : 'password'} className="input pr-10"
                       placeholder="••••••••" value={form.password} onChange={handle} required />
                <button type="button" onClick={() => setShow(s => !s)}
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-200">
                  {show ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <button type="submit" disabled={loading} className="btn-primary w-full justify-center mt-2">
              {loading ? (
                <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              ) : <LogIn size={16} />}
              {loading ? 'Signing in...' : 'Sign in'}
            </button>
          </form>

          <p className="text-center text-slate-400 text-sm mt-4">
            Don't have an account?{' '}
            <Link to="/register" className="text-indigo-400 hover:text-indigo-300 transition-colors">
              Register
            </Link>
          </p>
        </div>

        {/* Demo accounts */}
        <div className="mt-4 card p-4">
          <p className="text-xs text-slate-500 uppercase tracking-wider font-medium mb-3">Demo accounts</p>
          <div className="grid grid-cols-3 gap-2">
            {[
              { label: 'Admin',      email: 'admin@company.com' },
              { label: 'Technician', email: 'tech@company.com' },
              { label: 'User',       email: 'employee@company.com' },
            ].map(({ label, email }) => (
              <button key={email} onClick={() => fillDemo(email)}
                      className="text-xs bg-slate-800 hover:bg-slate-700 border border-slate-700
                                 rounded-lg px-3 py-2 text-slate-300 transition-colors text-left">
                <div className="font-medium">{label}</div>
                <div className="text-slate-500 font-mono truncate">{email.split('@')[0]}</div>
              </button>
            ))}
          </div>
          <p className="text-xs text-slate-600 mt-2">Password: password123</p>
        </div>
      </div>
    </div>
  );
}
