import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ticketAPI, adminAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { StatusBadge, PriorityBadge, STATUSES, formatDate, extractError } from '../utils/helpers';
import toast from 'react-hot-toast';
import { ArrowLeft, UserCheck, RefreshCw, Trash2, Loader, AlertCircle } from 'lucide-react';
import Layout from '../components/layout/Layout';

export default function TicketDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAdmin, isTechnician, user } = useAuth();

  const [ticket, setTicket] = useState(null);
  const [technicians, setTechnicians] = useState([]);
  const [loading, setLoading] = useState(true);
  const [assignTo, setAssignTo] = useState('');
  const [newStatus, setNewStatus] = useState('');
  const [notes, setNotes] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const [tRes, techRes] = await Promise.all([
          ticketAPI.getById(id),
          isTechnician ? adminAPI.getTechnicians() : Promise.resolve({ data: { data: [] } }),
        ]);
        const t = tRes.data.data;
        setTicket(t);
        setNotes(t.resolutionNotes ?? '');
        if (isTechnician) setTechnicians(techRes.data.data ?? []);
      } catch { navigate('/dashboard'); }
      finally { setLoading(false); }
    };
    load();
  }, [id, isTechnician, navigate]);

  const handleAssign = async () => {
    if (!assignTo) return;
    setSubmitting(true);
    try {
      const res = await ticketAPI.assign(id, assignTo);
      setTicket(res.data.data);
      toast.success('Ticket assigned!');
    } catch (err) { toast.error(extractError(err)); }
    finally { setSubmitting(false); }
  };

  const handleStatusUpdate = async () => {
    if (!newStatus) return;
    setSubmitting(true);
    try {
      const res = await ticketAPI.updateStatus(id, { status: newStatus, resolutionNotes: notes });
      setTicket(res.data.data);
      toast.success(`Status updated to ${newStatus}`);
      setNewStatus('');
    } catch (err) { toast.error(extractError(err)); }
    finally { setSubmitting(false); }
  };

  const handleDelete = async () => {
    if (!window.confirm('Delete this ticket permanently?')) return;
    try {
      await ticketAPI.delete(id);
      toast.success('Ticket deleted');
      navigate('/tickets/all');
    } catch (err) { toast.error(extractError(err)); }
  };

  if (loading) return (
    <Layout>
      <div className="flex items-center justify-center h-full text-slate-500">
        <Loader size={24} className="animate-spin mr-3" /> Loading ticket...
      </div>
    </Layout>
  );

  if (!ticket) return null;

  const isCritical = ticket.priority === 'CRITICAL';

  return (
    <Layout>
      <div className="p-8 animate-fade-in max-w-4xl">
        <button onClick={() => navigate(-1)}
                className="flex items-center gap-2 text-slate-400 hover:text-slate-200 text-sm mb-6 transition-colors">
          <ArrowLeft size={14} /> Back
        </button>

        {isCritical && (
          <div className="flex items-center gap-3 bg-red-500/10 border border-red-500/25 rounded-xl px-5 py-3 mb-6">
            <AlertCircle size={16} className="text-red-400 shrink-0" />
            <p className="text-sm text-red-300 font-medium">Critical Priority — requires immediate attention</p>
          </div>
        )}

        {/* Header */}
        <div className="card p-6 mb-6">
          <div className="flex items-start justify-between gap-4">
            <div className="flex-1">
              <div className="flex items-center gap-3 mb-2">
                <span className="text-xs font-mono text-slate-500">Ticket #{ticket.id}</span>
                <StatusBadge status={ticket.status} />
                <PriorityBadge priority={ticket.priority} />
              </div>
              <h1 className="text-xl font-semibold text-white">{ticket.title}</h1>
            </div>
            {isAdmin && (
              <button onClick={handleDelete} className="btn-danger shrink-0">
                <Trash2 size={14} /> Delete
              </button>
            )}
          </div>

          <p className="text-slate-300 text-sm leading-relaxed mt-4 whitespace-pre-wrap">
            {ticket.description}
          </p>

          {/* Meta grid */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-6 pt-5 border-t border-slate-800">
            {[
              { label: 'Department',   value: ticket.department },
              { label: 'Submitted by', value: ticket.createdByName },
              { label: 'Assigned to',  value: ticket.assignedToName ?? 'Unassigned' },
              { label: 'Created',      value: formatDate(ticket.createdAt) },
              { label: 'Last updated', value: formatDate(ticket.updatedAt) },
              { label: 'Resolved',     value: formatDate(ticket.resolvedAt) },
            ].map(({ label, value }) => (
              <div key={label}>
                <p className="text-xs text-slate-500 uppercase tracking-wider font-medium">{label}</p>
                <p className="text-sm text-slate-200 mt-1 font-mono">{value}</p>
              </div>
            ))}
          </div>

          {ticket.resolutionNotes && (
            <div className="mt-5 pt-5 border-t border-slate-800">
              <p className="text-xs text-slate-500 uppercase tracking-wider font-medium mb-2">Resolution Notes</p>
              <p className="text-sm text-slate-300 bg-slate-800/50 rounded-lg p-4 leading-relaxed">
                {ticket.resolutionNotes}
              </p>
            </div>
          )}
        </div>

        {/* Actions panel — technicians/admins only */}
        {isTechnician && ticket.status !== 'CLOSED' && (
          <div className="grid md:grid-cols-2 gap-4">

            {/* Assign */}
            {ticket.status === 'OPEN' && (
              <div className="card p-5">
                <h3 className="text-sm font-semibold text-white mb-4 flex items-center gap-2">
                  <UserCheck size={15} className="text-indigo-400" /> Assign Ticket
                </h3>
                <label className="label">Select Technician</label>
                <select className="input mb-3" value={assignTo} onChange={e => setAssignTo(e.target.value)}>
                  <option value="">Choose a technician...</option>
                  {technicians.map(t => (
                    <option key={t.id} value={t.id}>{t.name} ({t.role})</option>
                  ))}
                </select>
                <button onClick={handleAssign} disabled={!assignTo || submitting} className="btn-primary w-full justify-center">
                  {submitting ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : <UserCheck size={14} />}
                  Assign
                </button>
              </div>
            )}

            {/* Update Status */}
            {ticket.status !== 'OPEN' && (
              <div className="card p-5">
                <h3 className="text-sm font-semibold text-white mb-4 flex items-center gap-2">
                  <RefreshCw size={15} className="text-indigo-400" /> Update Status
                </h3>
                <label className="label">New Status</label>
                <select className="input mb-3" value={newStatus} onChange={e => setNewStatus(e.target.value)}>
                  <option value="">Select new status...</option>
                  {STATUSES.filter(s => s !== ticket.status).map(s => (
                    <option key={s} value={s}>{s.replace('_', ' ')}</option>
                  ))}
                </select>
                <label className="label">Resolution Notes</label>
                <textarea rows={3} className="input resize-none mb-3"
                          placeholder="Describe what was done..."
                          value={notes} onChange={e => setNotes(e.target.value)} />
                <button onClick={handleStatusUpdate} disabled={!newStatus || submitting} className="btn-primary w-full justify-center">
                  {submitting ? <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" /> : <RefreshCw size={14} />}
                  Update Status
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </Layout>
  );
}
