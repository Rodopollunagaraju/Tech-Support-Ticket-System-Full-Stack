import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request automatically
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle 401 globally — redirect to login if token expired
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ── Auth ──────────────────────────────────────────────────────────
export const authAPI = {
  login:    (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
};

// ── Tickets ───────────────────────────────────────────────────────
export const ticketAPI = {
  create:       (data)                   => api.post('/tickets', data),
  getById:      (id)                     => api.get(`/tickets/${id}`),
  getMine:      (page = 0, size = 10)    => api.get(`/tickets/my?page=${page}&size=${size}`),
  getAll:       (params)                 => api.get('/tickets', { params }),
  getUnassigned:()                       => api.get('/tickets/unassigned'),
  assign:       (ticketId, technicianId) => api.put(`/tickets/${ticketId}/assign?technicianId=${technicianId}`),
  updateStatus: (ticketId, data)         => api.put(`/tickets/${ticketId}/status`, data),
  delete:       (id)                     => api.delete(`/tickets/${id}`),
};

// ── Admin ─────────────────────────────────────────────────────────
export const adminAPI = {
  getUsers:       ()   => api.get('/admin/users'),
  getTechnicians: ()   => api.get('/admin/technicians'),
  toggleUser:     (id) => api.put(`/admin/users/${id}/toggle`),
};

export default api;
