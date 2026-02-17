import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { ticketAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { StatusBadge, PriorityBadge, timeAgo } from '../utils/helpers';
import { Ticket, Plus, Clock, CheckCircle, AlertCircle, Loader } from 'lucide-react';
import Layout from '../components/layout/Layout';

function StatCard({ icon: Icon, label, value, color, sub }) {
  return (
    <div className="card p-5">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs text-slate-500 uppercase tracking-wider font-medium">{label}</p>
          <p className={`text-3xl font-semibold mt-1 ${color}`}>{value ?? '—'}</p>
          {sub && <p className="text-xs text-slate-500 mt-1">{sub}</p>}
        </div>
        <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${color.replace('text-', 'bg-').replace('-400', '-500/15')}`}>
          <Icon size={18} className={color} />
        </div>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const { user, isAdmin, isTechnician } = useAuth();
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const res = isTechnician
          ? await ticketAPI.getAll({ page: 0, size: 50 })
          : await ticketAPI.getMine(0, 50);
        const list = res.data.data?.content ?? [];
        setTickets(list);
      } catch { /* handled by interceptor */ }
      finally { setLoading(false); }
    };
    load();
  }, [isTechnician]);

  const open       = tickets.filter(t => t.status === 'OPEN').length;
  const inProgress = tickets.filter(t => t.status === 'IN_PROGRESS').length;
  const resolved   = tickets.filter(t => t.status === 'RESOLVED').length;
  const critical   = tickets.filter(t => t.priority === 'CRITICAL' && t.status !== 'CLOSED').length;

  const recent = [...tickets]
    .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    .slice(0, 8);

  return (
    <Layout>
      <div className="p-8 animate-fade-in">
        {/* Header */}
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-2xl font-semibold text-white">
              Good {new Date().getHours() < 12 ? 'morning' : 'afternoon'}, {user?.name?.split(' ')[0]} 👋
            </h1>
            <p className="text-slate-400 text-sm mt-1">Here's what's happening today</p>
          </div>
          <Link to="/tickets/new" className="btn-primary">
            <Plus size={16} /> New Ticket
          </Link>
        </div>

        {loading ? (
          <div className="flex items-center justify-center h-64 text-slate-500">
            <Loader size={24} className="animate-spin mr-3" /> Loading...
          </div>
        ) : (
          <>
            {/* Stats */}
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
              <StatCard icon={Ticket}      label="Open"        value={open}       color="text-blue-400"    sub="Awaiting assignment" />
              <StatCard icon={Clock}       label="In Progress" value={inProgress} color="text-amber-400"   sub="Being worked on" />
              <StatCard icon={CheckCircle} label="Resolved"    value={resolved}   color="text-emerald-400" sub="Completed tickets" />
              <StatCard icon={AlertCircle} label="Critical"    value={critical}   color="text-red-400"     sub="Needs immediate attention" />
            </div>

            {/* Recent tickets */}
            <div className="card overflow-hidden">
              <div className="flex items-center justify-between px-6 py-4 border-b border-slate-800">
                <h2 className="text-sm font-semibold text-white">Recent Tickets</h2>
                <Link to={isTechnician ? '/tickets/all' : '/tickets/mine'}
                      className="text-xs text-indigo-400 hover:text-indigo-300">
                  View all →
                </Link>
              </div>

              {recent.length === 0 ? (
                <div className="text-center py-16 text-slate-500">
                  <Ticket size={32} className="mx-auto mb-3 opacity-30" />
                  <p>No tickets yet</p>
                  <Link to="/tickets/new" className="text-indigo-400 text-sm hover:underline mt-1 block">Submit your first ticket</Link>
                </div>
              ) : (
                <div className="divide-y divide-slate-800">
                  {recent.map(ticket => (
                    <Link key={ticket.id} to={`/tickets/${ticket.id}`}
                          className="flex items-center px-6 py-4 hover:bg-slate-800/40 transition-colors group">
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-3">
                          <span className="text-xs font-mono text-slate-500">#{ticket.id}</span>
                          <p className="text-sm font-medium text-slate-200 truncate group-hover:text-white transition-colors">
                            {ticket.title}
                          </p>
                        </div>
                        <div className="flex items-center gap-3 mt-1.5">
                          <span className="text-xs text-slate-500">{ticket.department}</span>
                          <span className="text-slate-700">·</span>
                          <span className="text-xs text-slate-500">{timeAgo(ticket.createdAt)}</span>
                          {ticket.assignedToName && (
                            <>
                              <span className="text-slate-700">·</span>
                              <span className="text-xs text-slate-500">→ {ticket.assignedToName}</span>
                            </>
                          )}
                        </div>
                      </div>
                      <div className="flex items-center gap-3 ml-4 shrink-0">
                        <PriorityBadge priority={ticket.priority} />
                        <StatusBadge status={ticket.status} />
                      </div>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          </>
        )}
      </div>
    </Layout>
  );
}
