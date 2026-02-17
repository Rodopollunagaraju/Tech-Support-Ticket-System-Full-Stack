import { formatDistanceToNow, format } from 'date-fns';

export const STATUS_CONFIG = {
  OPEN:        { label: 'Open',        dot: 'bg-blue-400',    badge: 'badge-open' },
  IN_PROGRESS: { label: 'In Progress', dot: 'bg-amber-400',   badge: 'badge-in_progress' },
  RESOLVED:    { label: 'Resolved',    dot: 'bg-emerald-400', badge: 'badge-resolved' },
  CLOSED:      { label: 'Closed',      dot: 'bg-slate-400',   badge: 'badge-closed' },
};

export const PRIORITY_CONFIG = {
  LOW:      { label: 'LOW',      cls: 'priority-low',      bar: 'bg-slate-500' },
  MEDIUM:   { label: 'MED',      cls: 'priority-medium',   bar: 'bg-sky-500' },
  HIGH:     { label: 'HIGH',     cls: 'priority-high',     bar: 'bg-orange-500' },
  CRITICAL: { label: 'CRIT',    cls: 'priority-critical',  bar: 'bg-red-500' },
};

export const DEPARTMENTS = ['IT', 'HR', 'FINANCE', 'FACILITIES', 'SECURITY'];
export const PRIORITIES  = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
export const STATUSES    = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

export function StatusBadge({ status }) {
  const cfg = STATUS_CONFIG[status] || STATUS_CONFIG.OPEN;
  return (
    <span className={cfg.badge}>
      <span className={`w-1.5 h-1.5 rounded-full ${cfg.dot} inline-block`} />
      {cfg.label}
    </span>
  );
}

export function PriorityBadge({ priority }) {
  const cfg = PRIORITY_CONFIG[priority] || PRIORITY_CONFIG.LOW;
  return <span className={cfg.cls}>{cfg.label}</span>;
}

export function timeAgo(dateStr) {
  if (!dateStr) return '—';
  try { return formatDistanceToNow(new Date(dateStr), { addSuffix: true }); }
  catch { return dateStr; }
}

export function formatDate(dateStr) {
  if (!dateStr) return '—';
  try { return format(new Date(dateStr), 'MMM d, yyyy HH:mm'); }
  catch { return dateStr; }
}

export function extractError(err) {
  return err?.response?.data?.error
      || err?.response?.data?.message
      || err?.message
      || 'Something went wrong';
}
