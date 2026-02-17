import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  LayoutDashboard, Ticket, Plus, List, Users,
  LogOut, ChevronRight, Wrench, AlertCircle
} from 'lucide-react';

const NavItem = ({ to, icon: Icon, label, end = false }) => (
  <NavLink to={to} end={end}
    className={({ isActive }) =>
      `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm transition-all duration-150 group
       ${isActive
         ? 'bg-indigo-600/20 text-indigo-300 border border-indigo-500/25'
         : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/60'}`
    }>
    <Icon size={16} className="shrink-0" />
    <span className="font-medium">{label}</span>
    <ChevronRight size={12} className="ml-auto opacity-0 group-hover:opacity-50 transition-opacity" />
  </NavLink>
);

export default function Layout({ children }) {
  const { user, logout, isAdmin, isTechnician } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => { logout(); navigate('/login'); };

  return (
    <div className="flex h-screen bg-slate-950 overflow-hidden">
      {/* Sidebar */}
      <aside className="w-60 shrink-0 flex flex-col bg-slate-900/50 border-r border-slate-800">
        {/* Logo */}
        <div className="p-5 border-b border-slate-800">
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-lg bg-indigo-600/30 border border-indigo-500/40 flex items-center justify-center">
              <Ticket size={16} className="text-indigo-400" />
            </div>
            <div>
              <p className="text-sm font-semibold text-white leading-tight">SupportDesk</p>
              <p className="text-xs text-slate-500">IT Ticket System</p>
            </div>
          </div>
        </div>

        {/* Navigation */}
        <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
          <NavItem to="/dashboard" icon={LayoutDashboard} label="Dashboard" end />
          <NavItem to="/tickets/new" icon={Plus} label="New Ticket" />
          <NavItem to="/tickets/mine" icon={Ticket} label="My Tickets" />

          {isTechnician && (
            <>
              <div className="pt-2 pb-1">
                <p className="px-3 text-[10px] text-slate-600 uppercase tracking-widest font-medium">Technician</p>
              </div>
              <NavItem to="/tickets/all" icon={List} label="All Tickets" />
              <NavItem to="/tickets/unassigned" icon={AlertCircle} label="Unassigned" />
            </>
          )}

          {isAdmin && (
            <>
              <div className="pt-2 pb-1">
                <p className="px-3 text-[10px] text-slate-600 uppercase tracking-widest font-medium">Admin</p>
              </div>
              <NavItem to="/admin/users" icon={Users} label="Users" />
            </>
          )}
        </nav>

        {/* User footer */}
        <div className="p-3 border-t border-slate-800">
          <div className="flex items-center gap-3 px-3 py-2 rounded-lg bg-slate-800/50 mb-2">
            <div className="w-7 h-7 rounded-full bg-indigo-600/40 flex items-center justify-center shrink-0">
              <span className="text-xs font-semibold text-indigo-300">
                {user?.name?.charAt(0)?.toUpperCase()}
              </span>
            </div>
            <div className="min-w-0">
              <p className="text-xs font-medium text-slate-200 truncate">{user?.name}</p>
              <p className="text-[10px] text-slate-500 font-mono">{user?.role}</p>
            </div>
          </div>
          <button onClick={handleLogout}
                  className="flex items-center gap-2 w-full px-3 py-2 text-sm text-slate-400
                             hover:text-red-400 hover:bg-red-500/10 rounded-lg transition-all">
            <LogOut size={14} />
            <span>Sign out</span>
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main className="flex-1 overflow-y-auto">
        {children}
      </main>
    </div>
  );
}
