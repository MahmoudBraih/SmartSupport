import { useState, useEffect, useRef } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import {
  getTicket, addMessage, requestAIResponse, askAI,
  updateTicketStatus, assignAgent, updatePriority, getAgents, deleteTicket
} from '../api'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/StatusBadge'
import PriorityBadge from '../components/PriorityBadge'
import toast from 'react-hot-toast'
import { format } from 'date-fns'
import { fr } from 'date-fns/locale'

const STATUSES = ['OUVERT', 'EN_COURS', 'RESOLU', 'FERME']
const PRIORITIES = ['FAIBLE', 'MOYENNE', 'HAUTE', 'URGENTE']

function MessageBubble({ msg, currentUser }) {
  const isOwn = msg.senderId === currentUser?.id
  const isAI = msg.aiResponse

  if (isAI) {
    return (
      <div className="flex gap-3 max-w-2xl">
        <div className="w-8 h-8 rounded-full bg-purple-100 flex items-center justify-center text-sm flex-shrink-0">
          🤖
        </div>
        <div className="flex-1">
          <div className="bg-purple-50 border border-purple-100 rounded-xl rounded-tl-none p-4">
            <div className="flex items-center gap-2 mb-2">
              <span className="text-xs font-semibold text-purple-700">SmartSupport AI</span>
              <span className="badge bg-purple-100 text-purple-600">IA</span>
            </div>
            <p className="text-sm text-gray-700 whitespace-pre-wrap">{msg.content}</p>
          </div>
          <p className="text-xs text-gray-400 mt-1 ml-1">
            {msg.createdAt ? format(new Date(msg.createdAt), 'dd MMM HH:mm', { locale: fr }) : ''}
          </p>
        </div>
      </div>
    )
  }

  return (
    <div className={`flex gap-3 max-w-2xl ${isOwn ? 'ml-auto flex-row-reverse' : ''}`}>
      <div className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-semibold flex-shrink-0 ${
        isOwn ? 'bg-primary-600 text-white' : 'bg-gray-200 text-gray-700'
      }`}>
        {msg.senderName?.charAt(0).toUpperCase() || '?'}
      </div>
      <div className="flex-1">
        <div className={`rounded-xl p-4 ${
          isOwn ? 'bg-primary-600 text-white rounded-tr-none' : 'bg-white border border-gray-200 rounded-tl-none'
        }`}>
          <div className="flex items-center gap-2 mb-1.5">
            <span className={`text-xs font-semibold ${isOwn ? 'text-primary-100' : 'text-gray-600'}`}>
              {msg.senderName}
            </span>
            <span className={`badge text-xs ${isOwn ? 'bg-primary-500 text-primary-100' : 'bg-gray-100 text-gray-500'}`}>
              {msg.senderRole}
            </span>
            {msg.internal && (
              <span className="badge bg-yellow-100 text-yellow-700">Interne</span>
            )}
          </div>
          <p className={`text-sm whitespace-pre-wrap ${isOwn ? 'text-white' : 'text-gray-700'}`}>
            {msg.content}
          </p>
        </div>
        <p className={`text-xs text-gray-400 mt-1 ${isOwn ? 'text-right' : 'ml-1'}`}>
          {msg.createdAt ? format(new Date(msg.createdAt), 'dd MMM HH:mm', { locale: fr }) : ''}
        </p>
      </div>
    </div>
  )
}

export default function TicketDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user, isAgentOrAdmin, isAdmin } = useAuth()

  const [ticket, setTicket] = useState(null)
  const [agents, setAgents] = useState([])
  const [loading, setLoading] = useState(true)
  const [newMessage, setNewMessage] = useState('')
  const [sendingMsg, setSendingMsg] = useState(false)
  const [aiLoading, setAiLoading] = useState(false)
  const [isInternal, setIsInternal] = useState(false)
  const [clientAiResponse, setClientAiResponse] = useState(null)
  const [clientAiLoading, setClientAiLoading] = useState(false)
  const [agentSuggestion, setAgentSuggestion] = useState(null)
  const [agentSuggestionLoading, setAgentSuggestionLoading] = useState(false)
  const messagesEndRef = useRef(null)

  const fetchTicket = async () => {
    try {
      const { data } = await getTicket(id)
      setTicket(data)
    } catch (err) {
      if (err.response?.status === 404) {
        toast.error('Ticket non trouvé')
        navigate('/tickets')
      } else {
        toast.error('Erreur lors du chargement du ticket')
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchTicket()
    if (isAgentOrAdmin()) {
      getAgents().then(r => setAgents(r.data)).catch(() => {})
    }
  }, [id])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [ticket?.messages])

  const handleSendMessage = async (e) => {
    e.preventDefault()
    if (!newMessage.trim()) return
    setSendingMsg(true)
    try {
      await addMessage(id, { content: newMessage, internal: isInternal })
      setNewMessage('')
      setIsInternal(false)
      await fetchTicket()
    } catch {
      toast.error('Erreur lors de l\'envoi du message')
    } finally {
      setSendingMsg(false)
    }
  }

  const handleAIResponse = async () => {
    setAiLoading(true)
    try {
      await requestAIResponse(id)
      await fetchTicket()
      toast.success('Réponse IA générée !')
    } catch {
      toast.error('Erreur lors de la génération de la réponse IA')
    } finally {
      setAiLoading(false)
    }
  }

  const handleClientAskAI = async () => {
    setClientAiLoading(true)
    setClientAiResponse(null)
    try {
      const { data } = await askAI(ticket.title + '\n' + ticket.description)
      setClientAiResponse(data.answer)
      messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' })
    } catch {
      toast.error('Erreur lors de la consultation de l\'IA')
    } finally {
      setClientAiLoading(false)
    }
  }

  const handleAgentSuggestion = async () => {
    setAgentSuggestionLoading(true)
    setAgentSuggestion(null)
    try {
      const { data } = await askAI(ticket.title + '\n' + ticket.description)
      setAgentSuggestion(data.answer)
    } catch {
      toast.error('Erreur lors de la génération de la suggestion IA')
    } finally {
      setAgentSuggestionLoading(false)
    }
  }

  const handleStatusChange = async (status) => {
    try {
      await updateTicketStatus(id, status)
      await fetchTicket()
      toast.success(`Statut mis à jour: ${status}`)
    } catch {
      toast.error('Erreur lors de la mise à jour du statut')
    }
  }

  const handleAssignAgent = async (agentId) => {
    if (!agentId) return
    try {
      await assignAgent(id, agentId)
      await fetchTicket()
      toast.success('Agent assigné avec succès')
    } catch {
      toast.error('Erreur lors de l\'assignation')
    }
  }

  const handlePriorityChange = async (priority) => {
    try {
      await updatePriority(id, priority)
      await fetchTicket()
      toast.success('Priorité mise à jour')
    } catch {
      toast.error('Erreur lors de la mise à jour')
    }
  }

  const handleDelete = async () => {
    if (!confirm('Supprimer ce ticket définitivement ?')) return
    try {
      await deleteTicket(id)
      toast.success('Ticket supprimé')
      navigate('/tickets')
    } catch {
      toast.error('Erreur lors de la suppression')
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin w-10 h-10 border-4 border-primary-600 border-t-transparent rounded-full" />
      </div>
    )
  }

  if (!ticket) return null

  const isClosed = ['RESOLU', 'FERME'].includes(ticket.status)

  return (
    <div className="max-w-5xl mx-auto space-y-4">
      {/* Header */}
      <div className="flex items-start justify-between gap-4">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/tickets')}
            className="p-2 rounded-lg hover:bg-gray-100 text-gray-500 transition-colors"
          >
            ←
          </button>
          <div>
            <div className="flex items-center gap-2 flex-wrap">
              <h1 className="text-xl font-bold text-gray-900">{ticket.title}</h1>
              <span className="text-sm text-gray-400 font-mono">#{ticket.id}</span>
              {ticket.aiHandled && <span className="badge bg-purple-100 text-purple-700">🤖 IA</span>}
            </div>
            <div className="flex items-center gap-2 mt-1 flex-wrap">
              <StatusBadge status={ticket.status} />
              <PriorityBadge priority={ticket.priority} />
              {ticket.categoryName && (
                <span className="badge bg-gray-100 text-gray-600">{ticket.categoryName}</span>
              )}
            </div>
          </div>
        </div>
        {isAdmin() && (
          <button onClick={handleDelete} className="btn-danger text-sm">Supprimer</button>
        )}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        {/* Main content */}
        <div className="lg:col-span-2 space-y-4">
          {/* Description */}
          <div className="card">
            <h3 className="font-semibold text-gray-800 mb-3">Description</h3>
            <p className="text-gray-600 text-sm whitespace-pre-wrap">{ticket.description}</p>
          </div>

          {/* Messages */}
          <div className="card">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-semibold text-gray-800">
                Conversation ({ticket.messages?.length || 0})
              </h3>
              <div className="flex items-center gap-2">
                {!isAgentOrAdmin() && !isClosed && (
                  <button
                    onClick={handleClientAskAI}
                    disabled={clientAiLoading}
                    className="flex items-center gap-1.5 text-sm bg-purple-100 text-purple-700 hover:bg-purple-200 px-3 py-1.5 rounded-lg transition-colors disabled:opacity-50"
                  >
                    {clientAiLoading ? '⏳' : '🤖'} {clientAiLoading ? 'Consultation...' : 'Demander à l\'IA'}
                  </button>
                )}
                {isAgentOrAdmin() && !isClosed && (
                  <button
                    onClick={handleAIResponse}
                    disabled={aiLoading}
                    className="flex items-center gap-1.5 text-sm bg-purple-100 text-purple-700 hover:bg-purple-200 px-3 py-1.5 rounded-lg transition-colors disabled:opacity-50"
                  >
                    {aiLoading ? '⏳' : '🤖'} {aiLoading ? 'Génération...' : 'Réponse IA'}
                  </button>
                )}
              </div>
            </div>

            <div className="space-y-4 max-h-[400px] overflow-y-auto pr-2 mb-4">
              {ticket.messages?.length === 0 && !clientAiResponse ? (
                <p className="text-center text-gray-400 text-sm py-8">Aucun message pour le moment</p>
              ) : (
                <>
                  {ticket.messages.map(msg => (
                    <MessageBubble key={msg.id} msg={msg} currentUser={user} />
                  ))}
                  {clientAiResponse && (
                    <div className="flex gap-3 max-w-2xl">
                      <div className="w-8 h-8 rounded-full bg-purple-100 flex items-center justify-center text-sm flex-shrink-0">
                        🤖
                      </div>
                      <div className="flex-1">
                        <div className="bg-purple-50 border border-purple-100 rounded-xl rounded-tl-none p-4">
                          <div className="flex items-center gap-2 mb-2">
                            <span className="text-xs font-semibold text-purple-700">SmartSupport AI</span>
                            <span className="badge bg-purple-100 text-purple-600">IA</span>
                          </div>
                          <p className="text-sm text-gray-700 whitespace-pre-wrap">{clientAiResponse}</p>
                        </div>
                        <button
                          onClick={() => setClientAiResponse(null)}
                          className="text-xs text-gray-400 hover:text-gray-600 mt-1 ml-1"
                        >
                          Masquer
                        </button>
                      </div>
                    </div>
                  )}
                </>
              )}
              <div ref={messagesEndRef} />
            </div>

            {/* Agent AI suggestion */}
            {isAgentOrAdmin() && !isClosed && (
              <div className="border-t border-gray-100 pt-4 mb-2">
                <button
                  onClick={handleAgentSuggestion}
                  disabled={agentSuggestionLoading}
                  className="flex items-center gap-1.5 text-sm text-yellow-700 hover:text-yellow-900 disabled:opacity-50"
                >
                  {agentSuggestionLoading ? '⏳ Génération...' : '💡 Suggestion IA'}
                </button>
                {agentSuggestion && (
                  <div className="mt-3 bg-yellow-50 border border-yellow-200 rounded-lg p-4">
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-xs font-semibold text-yellow-700 uppercase tracking-wide">Suggestion IA</span>
                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => setNewMessage(agentSuggestion)}
                          className="text-xs bg-yellow-100 hover:bg-yellow-200 text-yellow-800 px-2 py-1 rounded transition-colors"
                        >
                          Copier dans ma réponse
                        </button>
                        <button
                          onClick={() => setAgentSuggestion(null)}
                          className="text-xs text-gray-400 hover:text-gray-600"
                        >
                          ✕
                        </button>
                      </div>
                    </div>
                    <p className="text-sm text-gray-700 whitespace-pre-wrap">{agentSuggestion}</p>
                  </div>
                )}
              </div>
            )}

            {/* Message input */}
            {!isClosed ? (
              <form onSubmit={handleSendMessage} className="border-t border-gray-100 pt-4">
                <div className="flex gap-2 mb-2">
                  <textarea
                    value={newMessage}
                    onChange={e => setNewMessage(e.target.value)}
                    placeholder="Écrire un message..."
                    className="input-field resize-none flex-1"
                    rows={3}
                    onKeyDown={e => {
                      if (e.key === 'Enter' && !e.shiftKey) {
                        e.preventDefault()
                        handleSendMessage(e)
                      }
                    }}
                  />
                </div>
                <div className="flex items-center justify-between">
                  {isAgentOrAdmin() && (
                    <label className="flex items-center gap-2 text-sm text-gray-600 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={isInternal}
                        onChange={e => setIsInternal(e.target.checked)}
                        className="rounded"
                      />
                      Note interne (visible agents seulement)
                    </label>
                  )}
                  <div />
                  <button
                    type="submit"
                    disabled={sendingMsg || !newMessage.trim()}
                    className="btn-primary text-sm disabled:opacity-50"
                  >
                    {sendingMsg ? 'Envoi...' : 'Envoyer →'}
                  </button>
                </div>
              </form>
            ) : (
              <div className="border-t border-gray-100 pt-4 text-center text-sm text-gray-400">
                Ce ticket est {ticket.status === 'RESOLU' ? 'résolu' : 'fermé'}
              </div>
            )}
          </div>
        </div>

        {/* Sidebar info */}
        <div className="space-y-4">
          {/* Ticket info */}
          <div className="card">
            <h3 className="font-semibold text-gray-800 mb-4">Informations</h3>
            <div className="space-y-3 text-sm">
              <div>
                <p className="text-gray-500 text-xs uppercase tracking-wide mb-1">Client</p>
                <p className="font-medium">{ticket.clientName}</p>
                <p className="text-gray-400 text-xs">{ticket.clientEmail}</p>
              </div>
              <div>
                <p className="text-gray-500 text-xs uppercase tracking-wide mb-1">Créé le</p>
                <p>{ticket.createdAt ? format(new Date(ticket.createdAt), 'dd MMM yyyy à HH:mm', { locale: fr }) : '—'}</p>
              </div>
              {ticket.resolvedAt && (
                <div>
                  <p className="text-gray-500 text-xs uppercase tracking-wide mb-1">Résolu le</p>
                  <p>{format(new Date(ticket.resolvedAt), 'dd MMM yyyy à HH:mm', { locale: fr })}</p>
                </div>
              )}
              <div>
                <p className="text-gray-500 text-xs uppercase tracking-wide mb-1">Agent assigné</p>
                <p>{ticket.assignedAgentName || 'Non assigné'}</p>
              </div>
            </div>
          </div>

          {/* Actions - Agent/Admin only */}
          {isAgentOrAdmin() && (
            <div className="card">
              <h3 className="font-semibold text-gray-800 mb-4">Actions</h3>
              <div className="space-y-3">
                <div>
                  <label className="block text-xs text-gray-500 uppercase tracking-wide mb-1">Statut</label>
                  <select
                    value={ticket.status}
                    onChange={e => handleStatusChange(e.target.value)}
                    className="input-field text-sm"
                  >
                    {STATUSES.map(s => (
                      <option key={s} value={s}>{s.replace('_', ' ')}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs text-gray-500 uppercase tracking-wide mb-1">Priorité</label>
                  <select
                    value={ticket.priority}
                    onChange={e => handlePriorityChange(e.target.value)}
                    className="input-field text-sm"
                  >
                    {PRIORITIES.map(p => (
                      <option key={p} value={p}>{p}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs text-gray-500 uppercase tracking-wide mb-1">Assigner à</label>
                  <select
                    value={ticket.assignedAgentId || ''}
                    onChange={e => handleAssignAgent(e.target.value)}
                    className="input-field text-sm"
                  >
                    <option value="">Non assigné</option>
                    {agents.map(agent => (
                      <option key={agent.id} value={agent.id}>{agent.name}</option>
                    ))}
                  </select>
                </div>
              </div>
            </div>
          )}

          {/* Client can close their ticket */}
          {!isAgentOrAdmin() && !isClosed && (
            <button
              onClick={() => handleStatusChange('FERME')}
              className="btn-secondary w-full text-sm"
            >
              Fermer ce ticket
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
