import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { getTickets, getAllTickets } from '../api'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/StatusBadge'
import PriorityBadge from '../components/PriorityBadge'
import toast from 'react-hot-toast'
import { format } from 'date-fns'
import { fr } from 'date-fns/locale'

const STATUSES = ['', 'OUVERT', 'EN_COURS', 'RESOLU', 'FERME']
const PRIORITIES = ['', 'FAIBLE', 'MOYENNE', 'HAUTE', 'URGENTE']

export default function Tickets() {
  const [tickets, setTickets] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [filters, setFilters] = useState({ status: '', priority: '', keyword: '' })
  const { user, isClient, isAgentOrAdmin } = useAuth()
  const navigate = useNavigate()

  const fetchTickets = useCallback(async () => {
    setLoading(true)
    try {
      const params = {
        page,
        size: 10,
        ...(filters.status && { status: filters.status }),
        ...(filters.priority && { priority: filters.priority }),
        ...(filters.keyword && { keyword: filters.keyword }),
      }
      const fn = isAgentOrAdmin() ? getAllTickets : getTickets
      const { data } = await fn(params)
      setTickets(data.content)
      setTotalPages(data.totalPages)
    } catch (err) {
      toast.error('Erreur lors du chargement des tickets')
    } finally {
      setLoading(false)
    }
  }, [page, filters, isAgentOrAdmin])

  useEffect(() => { fetchTickets() }, [fetchTickets])

  const handleFilterChange = (key, value) => {
    setFilters(f => ({ ...f, [key]: value }))
    setPage(0)
  }

  return (
    <div className="max-w-7xl mx-auto space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Tickets</h1>
          <p className="text-sm text-gray-500 mt-0.5">
            {isClient() ? 'Vos demandes de support' : 'Tous les tickets de support'}
          </p>
        </div>
        {isClient() && (
          <button onClick={() => navigate('/tickets/new')} className="btn-primary">
            + Nouveau ticket
          </button>
        )}
      </div>

      {/* Filters */}
      <div className="card py-4">
        <div className="flex flex-wrap gap-3">
          <input
            type="text"
            placeholder="Rechercher..."
            value={filters.keyword}
            onChange={e => handleFilterChange('keyword', e.target.value)}
            className="input-field w-48"
          />
          <select
            value={filters.status}
            onChange={e => handleFilterChange('status', e.target.value)}
            className="input-field w-40"
          >
            <option value="">Tous les statuts</option>
            {STATUSES.filter(Boolean).map(s => (
              <option key={s} value={s}>{s.replace('_', ' ')}</option>
            ))}
          </select>
          {isAgentOrAdmin() && (
            <select
              value={filters.priority}
              onChange={e => handleFilterChange('priority', e.target.value)}
              className="input-field w-40"
            >
              <option value="">Toutes priorités</option>
              {PRIORITIES.filter(Boolean).map(p => (
                <option key={p} value={p}>{p}</option>
              ))}
            </select>
          )}
          <button
            onClick={() => { setFilters({ status: '', priority: '', keyword: '' }); setPage(0) }}
            className="btn-secondary text-sm"
          >
            Réinitialiser
          </button>
        </div>
      </div>

      {/* Table */}
      <div className="card p-0 overflow-hidden">
        {loading ? (
          <div className="flex items-center justify-center h-40">
            <div className="animate-spin w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full" />
          </div>
        ) : tickets.length === 0 ? (
          <div className="text-center py-16 text-gray-500">
            <span className="text-5xl block mb-3">📭</span>
            <p className="font-medium">Aucun ticket trouvé</p>
            {isClient() && (
              <button onClick={() => navigate('/tickets/new')} className="btn-primary mt-4">
                Créer votre premier ticket
              </button>
            )}
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50 border-b border-gray-200">
                  <tr>
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">#</th>
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Titre</th>
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Statut</th>
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Priorité</th>
                    {isAgentOrAdmin() && (
                      <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Client</th>
                    )}
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Catégorie</th>
                    <th className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">Date</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {tickets.map(ticket => (
                    <tr
                      key={ticket.id}
                      onClick={() => navigate(`/tickets/${ticket.id}`)}
                      className="hover:bg-gray-50 cursor-pointer transition-colors"
                    >
                      <td className="px-6 py-4 text-sm text-gray-500 font-mono">#{ticket.id}</td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-medium text-gray-900 line-clamp-1">{ticket.title}</span>
                          {ticket.aiHandled && (
                            <span className="badge bg-purple-100 text-purple-700">🤖 IA</span>
                          )}
                        </div>
                        <p className="text-xs text-gray-400 line-clamp-1 mt-0.5">{ticket.description}</p>
                      </td>
                      <td className="px-6 py-4"><StatusBadge status={ticket.status} /></td>
                      <td className="px-6 py-4"><PriorityBadge priority={ticket.priority} /></td>
                      {isAgentOrAdmin() && (
                        <td className="px-6 py-4 text-sm text-gray-600">{ticket.clientName}</td>
                      )}
                      <td className="px-6 py-4 text-sm text-gray-500">{ticket.categoryName || '—'}</td>
                      <td className="px-6 py-4 text-xs text-gray-400">
                        {ticket.createdAt ? format(new Date(ticket.createdAt), 'dd MMM yyyy', { locale: fr }) : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex items-center justify-between px-6 py-4 border-t border-gray-100">
                <button
                  onClick={() => setPage(p => p - 1)}
                  disabled={page === 0}
                  className="btn-secondary text-sm disabled:opacity-40"
                >
                  ← Précédent
                </button>
                <span className="text-sm text-gray-600">Page {page + 1} / {totalPages}</span>
                <button
                  onClick={() => setPage(p => p + 1)}
                  disabled={page >= totalPages - 1}
                  className="btn-secondary text-sm disabled:opacity-40"
                >
                  Suivant →
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
}
