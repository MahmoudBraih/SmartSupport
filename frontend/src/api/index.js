import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
})

// Attach JWT token to every request
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Handle 401 globally
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// ── Auth ──────────────────────────────────────────────
export const login = (data) => api.post('/auth/login', data)
export const register = (data) => api.post('/auth/register', data)

// ── Tickets ───────────────────────────────────────────
export const getTickets = (params) => api.get('/tickets', { params })
export const getAllTickets = (params) => api.get('/tickets/all', { params })
export const getTicket = (id) => api.get(`/tickets/${id}`)
export const createTicket = (data) => api.post('/tickets', data)
export const updateTicketStatus = (id, status) => api.patch(`/tickets/${id}/status`, null, { params: { status } })
export const assignAgent = (id, agentId) => api.patch(`/tickets/${id}/assign`, null, { params: { agentId } })
export const updatePriority = (id, priority) => api.patch(`/tickets/${id}/priority`, null, { params: { priority } })
export const deleteTicket = (id) => api.delete(`/tickets/${id}`)

// ── Messages ──────────────────────────────────────────
export const getMessages = (ticketId) => api.get(`/tickets/${ticketId}/messages`)
export const addMessage = (ticketId, data) => api.post(`/tickets/${ticketId}/messages`, data)
export const requestAIResponse = (ticketId) => api.post(`/tickets/${ticketId}/ai-response`)

// ── Categories ────────────────────────────────────────
export const getCategories = () => api.get('/categories')
export const createCategory = (data) => api.post('/categories', data)
export const updateCategory = (id, data) => api.put(`/categories/${id}`, data)
export const deleteCategory = (id) => api.delete(`/categories/${id}`)

// ── Knowledge Base ────────────────────────────────────
export const getKnowledgeBase = () => api.get('/knowledge-base')
export const getAllKB = () => api.get('/knowledge-base/all')
export const searchKB = (query) => api.get('/knowledge-base/search', { params: { query } })
export const createKB = (data) => api.post('/knowledge-base', data)
export const updateKB = (id, data) => api.put(`/knowledge-base/${id}`, data)
export const deleteKB = (id) => api.delete(`/knowledge-base/${id}`)

// ── Users ─────────────────────────────────────────────
export const getUsers = () => api.get('/users')
export const getAgents = () => api.get('/users/agents')
export const getClients = () => api.get('/users/clients')
export const toggleUserStatus = (id) => api.patch(`/users/${id}/toggle-status`)
export const deleteUser = (id) => api.delete(`/users/${id}`)

// ── Dashboard ─────────────────────────────────────────
export const getDashboardStats = () => api.get('/dashboard/stats')

// ── AI ────────────────────────────────────────────────
export const askAI = (question) => api.post('/ai/ask', { question })
export const classifyTicket = (title, description) => api.post('/ai/classify', { title, description })

export default api
