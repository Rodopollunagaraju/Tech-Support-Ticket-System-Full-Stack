import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ticketAPI } from '../services/api';
import { PRIORITIES, DEPARTMENTS, extractError } from '../utils/helpers';
import toast from 'react-hot-toast';
import { Send, ArrowLeft, AlertTriangle } from 'lucide-react';
import Layout from '../components/layout/Layout';

export default function NewTicketPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: '', description: '', priority: 'MEDIUM', department: 'IT'
  });
  const [loading, setLoading] = useState(false);

  const handle = (e) => setForm(p => ({ ...p, [e.target.name]: e.target.value }));

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await ticketAPI.create(form);
      toast.success('Ticket submitted successfully!');
      navigate(`/tickets/${res.data.data.id}`);
    } catch (err) {
      toast.error(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  const priorityColors = {
    LOW: 'border-slate-600',
    MEDIUM: 'border-sky-500',
    HIGH: 'border-orange-500',
    CRITICAL: 'border-red-500',
  };

  return (
    <Layout>
      <div className="p-8 max-w-2xl animate-fade-in">
        <button onClick={() => navigate(-1)}
                className="flex items-center gap-2 text-slate-400 hover:text-slate-200 text-sm mb-6 transition-colors">
          <ArrowLeft size={14} /> Back
        </button>

        <h1 className="text-2xl font-semibold text-white mb-2">Submit a Ticket</h1>
        <p className="text-slate-400 text-sm mb-8">Describe your issue and our team will get back to you.</p>

        <form onSubmit={submit} className="space-y-5">
          <div className="card p-6 space-y-5">
            <div>
              <label className="label">Title <span className="text-red-400">*</span></label>
              <input name="title" className="input" placeholder="Brief summary of the issue"
                     value={form.title} onChange={handle} required maxLength={200} />
              <p className="text-xs text-slate-600 mt-1">{form.title.length}/200</p>
            </div>

            <div>
              <label className="label">Description <span className="text-red-400">*</span></label>
              <textarea name="description" rows={5} className="input resize-none"
                        placeholder="Describe the issue in detail. Include error messages, steps to reproduce, and what you've already tried."
                        value={form.description} onChange={handle} required />
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="label">Department</label>
                <select name="department" className="input" value={form.department} onChange={handle}>
                  {DEPARTMENTS.map(d => <option key={d} value={d}>{d}</option>)}
                </select>
              </div>

              <div>
                <label className="label">Priority</label>
                <select name="priority" className={`input border-l-4 ${priorityColors[form.priority]}`}
                        value={form.priority} onChange={handle}>
                  {PRIORITIES.map(p => <option key={p} value={p}>{p}</option>)}
                </select>
              </div>
            </div>

            {form.priority === 'CRITICAL' && (
              <div className="flex items-start gap-3 bg-red-500/10 border border-red-500/25 rounded-lg p-4">
                <AlertTriangle size={16} className="text-red-400 mt-0.5 shrink-0" />
                <div>
                  <p className="text-sm font-medium text-red-300">Critical Priority</p>
                  <p className="text-xs text-red-400/70 mt-0.5">
                    All admin staff will be alerted immediately via email.
                    Use this only for system-wide outages or severe security issues.
                  </p>
                </div>
              </div>
            )}
          </div>

          <div className="flex items-center gap-3">
            <button type="submit" disabled={loading} className="btn-primary">
              {loading ? (
                <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              ) : <Send size={15} />}
              {loading ? 'Submitting...' : 'Submit Ticket'}
            </button>
            <button type="button" onClick={() => navigate(-1)} className="btn-secondary">
              Cancel
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}
