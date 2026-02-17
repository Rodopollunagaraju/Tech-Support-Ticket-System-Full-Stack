import { useState, useEffect, useCallback } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { ticketAPI } from '../services/api';
import { StatusBadge, PriorityBadge, timeAgo, STATUSES, PRIORITIES, DEPARTMENTS } from '../utils/helpers';
import { useAuth } from '../context/AuthContext';
import { Filter, Loader, Ticket, ChevronLeft, ChevronRight } from 'lucide-react';
import Layout from '../components/layout/Layout';

const FilterSelect = ({ label, value, onChange, options, placeholder }) => (
  <div>
    <label className="label">{label}</label>
    <select className="input text-sm py-2" value={value} onChange={e => onChange(e.target.value)}>
      <option value="">{placeholder}</option>
      {options.map(o => <option key={o} value={o}>{o}</option>)}
    </select>
  </div>
);

export default function TicketListPage({ mode = 'all' }) {
  const { isTechnician } = useAuth();
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filters, setFilters] = useState({ status: '', priority: '', department: '' });
  const [showFilters, setShowFilters] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      let res;
      if (mode === 'mine') {
        res = await ticketAPI.getMine(page, 10);
        setTickets(res.data.data?.content ?? []);
        setTotalPages(res.data.data?.totalPages ?? 0);
      } else if (mode === 'unassigned') {
        res = await ticketAPI.getUnassigned();
        setTickets(res.data.data ?? []);
      } else {
        const params = { page, size: 10, sortBy: 'createdAt', sortDir: 'desc' };
        if (filters.status)     params.status     = filters.status;
        if (filters.priority)   params.priority   = filters.priority;
        if (filters.department) params.department = filters.department;
        res = await ticketAPI.getAll(params);
        setTickets(res.data.data?.content ?? []);
        setTotalPages(res.data.data?.totalPages ?? 0);
      }
    } catch { /* handled globally */ }
    finally { setLoading(false); }
  }, [mode, page, filters]);

  useEffect(() => { load(); }, [load]);

  const titles = { mine: 'My Tickets', all: 'All Tickets', unassigned: 'Unassigned Tickets' };
  const subs   = { mine: 'Tickets you submitted', all: 'All tickets in the system', unassigned: 'Open tickets awaiting assignment' };

  return (
    <Layout>
      <div className="p-8 animate-fade-in">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h1 className="text-2xl font-semibold text-white">{titles[mode]}</h1>
            <p className="text-slate-400 text-sm mt-1">{subs[mode]}</p>
          </div>
          <div className="flex items-center gap-3">
            {mode === 'all' && (
              <button onClick={() => setShowFilters(s => !s)}
                      className={`btn-secondary ${showFilters ? 'border-indigo-500/50 text-indigo-300' : ''}`}>
                <Filter size={14} /> Filters
                {(filters.status || filters.priority || filters.department) &&
                  <span className="w-1.5 h-1.5 rounded-full bg-indigo-400" />}
              </button>
            )}
            <Link to="/tickets/new" className="btn-primary">+ New Ticket</Link>
          </div>
        </div>

        {/* Filters panel */}
        {showFilters && mode === 'all' && (
          <div className="card p-4 mb-6 grid grid-cols-3 gap-4 animate-slide-up">
            <FilterSelect label="Status"     value={filters.status}     onChange={v => setFilters(p => ({...p, status: v}))}     options={STATUSES}     placeholder="All statuses" />
            <FilterSelect label="Priority"   value={filters.priority}   onChange={v => setFilters(p => ({...p, priority: v}))}   options={PRIORITIES}   placeholder="All priorities" />
            <FilterSelect label="Department" value={filters.department} onChange={v => setFilters(p => ({...p, department: v}))} options={DEPARTMENTS} placeholder="All departments" />
            <button onClick={() => setFilters({ status: '', priority: '', department: '' })}
                    className="btn-secondary text-xs col-span-3 justify-center py-1.5">
              Clear filters
            </button>
          </div>
        )}

        {/* Table */}
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-800">
                  {['#', 'Title', 'Status', 'Priority', 'Dept', 'Assigned To', 'Created'].map(h => (
                    <th key={h} className="text-left text-xs text-slate-500 uppercase tracking-wider font-medium px-5 py-3">
                      {h}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/50">
                {loading ? (
                  <tr><td colSpan={7} className="text-center py-16 text-slate-500">
                    <Loader size={20} className="animate-spin mx-auto mb-2" />Loading...
                  </td></tr>
                ) : tickets.length === 0 ? (
                  <tr><td colSpan={7} className="text-center py-16 text-slate-500">
                    <Ticket size={28} className="mx-auto mb-2 opacity-30" />
                    No tickets found
                  </td></tr>
                ) : tickets.map(t => (
                  <tr key={t.id} className="hover:bg-slate-800/30 transition-colors group">
                    <td className="px-5 py-3.5">
                      <span className="text-xs font-mono text-slate-500">#{t.id}</span>
                    </td>
                    <td className="px-5 py-3.5 max-w-xs">
                      <Link to={`/tickets/${t.id}`}
                            className="text-sm font-medium text-slate-200 hover:text-indigo-300 transition-colors truncate block">
                        {t.title}
                      </Link>
                      <p className="text-xs text-slate-500 mt-0.5 truncate">{t.createdByName}</p>
                    </td>
                    <td className="px-5 py-3.5"><StatusBadge status={t.status} /></td>
                    <td className="px-5 py-3.5"><PriorityBadge priority={t.priority} /></td>
                    <td className="px-5 py-3.5"><span className="text-xs text-slate-400">{t.department}</span></td>
                    <td className="px-5 py-3.5">
                      <span className="text-xs text-slate-400">{t.assignedToName ?? <span className="text-slate-600 italic">Unassigned</span>}</span>
                    </td>
                    <td className="px-5 py-3.5">
                      <span className="text-xs text-slate-500">{timeAgo(t.createdAt)}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex items-center justify-between px-5 py-3 border-t border-slate-800">
              <span className="text-xs text-slate-500">Page {page + 1} of {totalPages}</span>
              <div className="flex gap-2">
                <button onClick={() => setPage(p => p - 1)} disabled={page === 0} className="btn-secondary py-1.5 px-3">
                  <ChevronLeft size={14} />
                </button>
                <button onClick={() => setPage(p => p + 1)} disabled={page >= totalPages - 1} className="btn-secondary py-1.5 px-3">
                  <ChevronRight size={14} />
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </Layout>
  );
}
