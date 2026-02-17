import { useState, useEffect } from 'react';
import { adminAPI } from '../services/api';
import { extractError } from '../utils/helpers';
import toast from 'react-hot-toast';
import { Users, ToggleLeft, ToggleRight, Loader } from 'lucide-react';
import Layout from '../components/layout/Layout';

const ROLE_COLORS = {
  ADMIN:      'bg-red-500/15 text-red-400 border border-red-500/25',
  TECHNICIAN: 'bg-indigo-500/15 text-indigo-400 border border-indigo-500/25',
  USER:       'bg-slate-500/15 text-slate-400 border border-slate-500/25',
};

export default function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminAPI.getUsers()
      .then(res => setUsers(res.data.data ?? []))
      .catch(() => toast.error('Failed to load users'))
      .finally(() => setLoading(false));
  }, []);

  const toggleUser = async (id, currentEnabled) => {
    try {
      await adminAPI.toggleUser(id);
      setUsers(prev => prev.map(u => u.id === id ? { ...u, enabled: !u.enabled } : u));
      toast.success(`User ${currentEnabled ? 'disabled' : 'enabled'}`);
    } catch (err) {
      toast.error(extractError(err));
    }
  };

  const active   = users.filter(u => u.enabled).length;
  const disabled = users.filter(u => !u.enabled).length;

  return (
    <Layout>
      <div className="p-8 animate-fade-in">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-2xl font-semibold text-white">User Management</h1>
            <p className="text-slate-400 text-sm mt-1">{active} active · {disabled} disabled</p>
          </div>
        </div>

        <div className="card overflow-hidden">
          {loading ? (
            <div className="flex items-center justify-center py-20 text-slate-500">
              <Loader size={20} className="animate-spin mr-3" /> Loading users...
            </div>
          ) : (
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-800">
                  {['Name', 'Email', 'Role', 'Status', 'Joined', 'Actions'].map(h => (
                    <th key={h} className="text-left text-xs text-slate-500 uppercase tracking-wider font-medium px-5 py-3">
                      {h}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/50">
                {users.map(u => (
                  <tr key={u.id} className={`transition-colors ${!u.enabled ? 'opacity-50' : 'hover:bg-slate-800/30'}`}>
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-indigo-600/30 border border-indigo-500/30 flex items-center justify-center shrink-0">
                          <span className="text-xs font-semibold text-indigo-300">{u.name.charAt(0)}</span>
                        </div>
                        <span className="text-sm font-medium text-slate-200">{u.name}</span>
                      </div>
                    </td>
                    <td className="px-5 py-4">
                      <span className="text-sm font-mono text-slate-400">{u.email}</span>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${ROLE_COLORS[u.role]}`}>
                        {u.role}
                      </span>
                    </td>
                    <td className="px-5 py-4">
                      <span className={`inline-flex items-center gap-1.5 text-xs font-medium ${u.enabled ? 'text-emerald-400' : 'text-slate-500'}`}>
                        <span className={`w-1.5 h-1.5 rounded-full ${u.enabled ? 'bg-emerald-400' : 'bg-slate-500'}`} />
                        {u.enabled ? 'Active' : 'Disabled'}
                      </span>
                    </td>
                    <td className="px-5 py-4">
                      <span className="text-xs text-slate-500 font-mono">
                        {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}
                      </span>
                    </td>
                    <td className="px-5 py-4">
                      <button onClick={() => toggleUser(u.id, u.enabled)}
                              className="flex items-center gap-1.5 text-xs text-slate-400 hover:text-slate-200 transition-colors">
                        {u.enabled
                          ? <><ToggleRight size={16} className="text-emerald-400" /> Disable</>
                          : <><ToggleLeft size={16} className="text-slate-500" /> Enable</>}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </Layout>
  );
}
