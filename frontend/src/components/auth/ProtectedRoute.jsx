import { Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

/**
 * Wraps routes that require authentication.
 * Optionally requires a specific role (admin / technician).
 */
export default function ProtectedRoute({ children, requireAdmin = false, requireTechnician = false }) {
  const { user, isAdmin, isTechnician } = useAuth();

  if (!user) return <Navigate to="/login" replace />;
  if (requireAdmin && !isAdmin) return <Navigate to="/dashboard" replace />;
  if (requireTechnician && !isTechnician) return <Navigate to="/dashboard" replace />;

  return children;
}
