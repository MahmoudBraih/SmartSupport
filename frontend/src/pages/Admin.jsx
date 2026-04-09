import { useState, useEffect } from 'react'
import { getUsers, getCategories, createCategory, deleteCategory, toggleUserStatus, deleteUser, askAI } from '../api'
import toast from 'react-hot-toast'
import { format } from 'date-fns'
import { fr } from 'date-fns/locale'

const ROLE_LABELS = { ADMIN: '⚙️ Admin', AGENT: '🎧 Agent', CLIENT: '👤 Client' }
const ROLE_COLORS = {
  ADMIN: 'bg-purple-100 text-purple-700',
  AGENT: 'bg-blue-100 text-blue-700',
  CLIENT: 'bg-gray-100 text-gray-600',
}

function AIChat() {
  const [messages, setMessages] = useState([
    { role: 'assistant', content: 'Bonjour ! Je suis SmartSupport AI. Comment puis-je vous aider ?' }
  ])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)

  const send = async () => {
    if (!input.trim()) return
    const question = input
    setInput('')
    setMessages(m => [...m, { role: 'user', content: question }])
    setLoading(true)
    try {
      const { data } = await askAI(question)
      setMessages(m => [...m, { role: 'assistant', content: data.answer }])
    } catch {
      setMessages(m => [...m, { role: 'assistant', content: 'Erreur lors de la génération de la réponse.' }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="card h-full flex flex-col">
      <h3 className="font-semibold text-gray-800 mb-4 flex items-center gap-2">
        <span>🤖</span> Chat IA - Test
      </h3>
      <div className="flex-1 overflow-y-auto space-y-3 mb-4 min-h-[200px] max-h-[300px]">
        {messages.map((m, i) => (
          <div key={i} className={`flex ${m.role === 'user' ? 'justify-end' : ''}`}>
            <div className={`max-w-[85%] rounded-xl px-4 py-2.5 text-sm ${
              m.role === 'user'
                ? 'bg-primary-600 text-white'
                : 'bg-gray-100 text-gray-800'
            }`}>
              {m.content}
            </div>
          </div>
        ))}
        {loading && (
          <div className="flex">
            <div className="bg-gray-100 rounded-xl px-4 py-2.5 text-sm text-gray-500">
              <span className="animate-pulse">L'IA réfléchit...</span>
            </div>
          </div>
        )}
      </div>
      <div className="flex gap-2">
        <input
          value={input}
          onChange={e => setInput(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && send()}
          placeholder="Posez une question à l'IA..."
          className="input-field flex-1 text-sm"
          disabled={loading}
        />
        <button onClick={send} disabled={loading || !input.trim()} className="btn-primary text-sm">
          Envoyer
        </button>
      </div>
    </div>
  )
}

export default function Admin() {
  const [activeTab, setActiveTab] = useState('users')
  const [users, setUsers] = useState([])
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(true)
  const [newCat, setNewCat] = useState({ name: '', description: '' })

  useEffect(() => {
    Promise.all([
      getUsers().then(r => setUsers(r.data)),
      getCategories().then(r => setCategories(r.data)),
    ]).catch(() => toast.error('Erreur lors du chargement'))
      .finally(() => setLoading(false))
  }, [])

  const handleToggleUser = async (id) => {
    try {
      const { data } = await toggleUserStatus(id)
      setUsers(u => u.map(usr => usr.id === id ? data : usr))
      toast.success('Statut mis à jour')
    } catch {
      toast.error('Erreur')
    }
  }

  const handleDeleteUser = async (id) => {
    if (!confirm('Supprimer cet utilisateur ?')) return
    try {
      await deleteUser(id)
      setUsers(u => u.filter(usr => usr.id !== id))
      toast.success('Utilisateur supprimé')
    } catch {
      toast.error('Erreur lors de la suppression')
    }
  }

  const handleCreateCategory = async (e) => {
    e.preventDefault()
    try {
      const { data } = await createCategory(newCat)
      setCategories(c => [...c, data])
      setNewCat({ name: '', description: '' })
      toast.success('Catégorie créée')
    } catch {
      toast.error('Erreur lors de la création')
    }
  }

  const handleDeleteCategory = async (id) => {
    if (!confirm('Supprimer cette catégorie ?')) return
    try {
      await deleteCategory(id)
      setCategories(c => c.filter(cat => cat.id !== id))
      toast.success('Catégorie supprimée')
    } catch {
      toast.error('Erreur lors de la suppression')
    }
  }

  const TABS = [
    { key: 'users', label: '👥 Utilisateurs' },
    { key: 'categories', label: '🏷️ Catégories' },
    { key: 'ai', label: '🤖 Test IA' },
    { key: 'api', label: '🔌 API n8n' },
  ]

  return (
    <div className="max-w-6xl mx-auto space-y-4">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Administration</h1>
        <p className="text-sm text-gray-500 mt-0.5">Gestion de la plateforme SmartSupport</p>
      </div>

      {/* Tabs */}
      <div className="flex gap-1 bg-gray-100 rounded-xl p-1 w-fit">
        {TABS.map(tab => (
          <button
            key={tab.key}
            onClick={() => setActiveTab(tab.key)}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${
              activeTab === tab.key
                ? 'bg-white shadow text-primary-700'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Users Tab */}
      {activeTab === 'users' && (
        <div className="card p-0 overflow-hidden">
          <div className="px-6 py-4 border-b border-gray-100">
            <h3 className="font-semibold text-gray-800">Utilisateurs ({users.length})</h3>
          </div>
          {loading ? (
            <div className="flex justify-center py-10">
              <div className="animate-spin w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full" />
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50">
                  <tr>
                    {['Nom', 'Email', 'Rôle', 'Statut', 'Créé le', 'Actions'].map(h => (
                      <th key={h} className="text-left text-xs font-semibold text-gray-500 uppercase tracking-wide px-6 py-3">
                        {h}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {users.map(u => (
                    <tr key={u.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 font-medium text-sm">{u.name}</td>
                      <td className="px-6 py-4 text-sm text-gray-600">{u.email}</td>
                      <td className="px-6 py-4">
                        <span className={`badge ${ROLE_COLORS[u.role]}`}>{ROLE_LABELS[u.role]}</span>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`badge ${u.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-600'}`}>
                          {u.active ? 'Actif' : 'Inactif'}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-xs text-gray-400">
                        {u.createdAt ? format(new Date(u.createdAt), 'dd MMM yyyy', { locale: fr }) : '—'}
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex gap-2">
                          <button
                            onClick={() => handleToggleUser(u.id)}
                            className="text-xs px-2.5 py-1 bg-gray-100 hover:bg-gray-200 rounded-md transition-colors"
                          >
                            {u.active ? 'Désactiver' : 'Activer'}
                          </button>
                          <button
                            onClick={() => handleDeleteUser(u.id)}
                            className="text-xs px-2.5 py-1 bg-red-50 text-red-600 hover:bg-red-100 rounded-md transition-colors"
                          >
                            Supprimer
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Categories Tab */}
      {activeTab === 'categories' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
          <div className="card">
            <h3 className="font-semibold text-gray-800 mb-4">Catégories existantes</h3>
            <div className="space-y-2">
              {categories.map(cat => (
                <div key={cat.id} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <div>
                    <p className="text-sm font-medium">{cat.name}</p>
                    {cat.description && <p className="text-xs text-gray-400">{cat.description}</p>}
                  </div>
                  <button
                    onClick={() => handleDeleteCategory(cat.id)}
                    className="text-xs text-red-500 hover:text-red-700 px-2 py-1 rounded transition-colors"
                  >
                    Supprimer
                  </button>
                </div>
              ))}
              {categories.length === 0 && (
                <p className="text-center text-gray-400 py-6">Aucune catégorie</p>
              )}
            </div>
          </div>

          <div className="card">
            <h3 className="font-semibold text-gray-800 mb-4">Nouvelle catégorie</h3>
            <form onSubmit={handleCreateCategory} className="space-y-3">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Nom *</label>
                <input
                  className="input-field"
                  value={newCat.name}
                  onChange={e => setNewCat({ ...newCat, name: e.target.value })}
                  placeholder="Nom de la catégorie"
                  required
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <input
                  className="input-field"
                  value={newCat.description}
                  onChange={e => setNewCat({ ...newCat, description: e.target.value })}
                  placeholder="Description optionnelle"
                />
              </div>
              <button type="submit" className="btn-primary w-full">Créer la catégorie</button>
            </form>
          </div>
        </div>
      )}

      {/* AI Test Tab */}
      {activeTab === 'ai' && (
        <div className="max-w-lg">
          <AIChat />
        </div>
      )}

      {/* API / n8n Tab */}
      {activeTab === 'api' && (
        <div className="card space-y-4">
          <h3 className="font-semibold text-gray-800">Documentation API pour n8n</h3>
          <p className="text-sm text-gray-500">
            Intégrez SmartSupport avec n8n via l'API REST.
            Utilisez le token JWT obtenu lors de la connexion.
          </p>

          <div className="space-y-4">
            {[
              {
                method: 'POST', path: '/api/ai/webhook/n8n', auth: false,
                title: 'Webhook IA (sans auth)',
                body: '{ "question": "Comment réinitialiser mon mot de passe ?" }',
                desc: 'Posez une question à l\'IA SmartSupport. Endpoint public pour n8n.'
              },
              {
                method: 'GET', path: '/api/tickets/all?status=OUVERT&page=0&size=20', auth: true,
                title: 'Lister les tickets',
                body: null,
                desc: 'Récupère tous les tickets. Filtrable par status, priority, keyword.'
              },
              {
                method: 'POST', path: '/api/tickets', auth: true,
                title: 'Créer un ticket',
                body: '{ "title": "...", "description": "...", "priority": "MOYENNE", "categoryId": 1 }',
                desc: 'Crée un nouveau ticket. L\'IA répondra automatiquement.'
              },
              {
                method: 'POST', path: '/api/ai/ask', auth: true,
                title: 'Poser une question à l\'IA',
                body: '{ "question": "..." }',
                desc: 'Interface directe avec l\'IA basée sur la base de connaissances.'
              },
              {
                method: 'GET', path: '/api/dashboard/stats', auth: true,
                title: 'Statistiques dashboard',
                body: null,
                desc: 'Récupère les statistiques globales de la plateforme.'
              },
            ].map((ep, i) => (
              <div key={i} className="bg-gray-50 rounded-xl p-4 border border-gray-200">
                <div className="flex items-center gap-2 mb-2">
                  <span className={`badge font-mono text-xs ${
                    ep.method === 'GET' ? 'bg-green-100 text-green-700' : 'bg-blue-100 text-blue-700'
                  }`}>{ep.method}</span>
                  <code className="text-sm font-mono text-gray-800">{ep.path}</code>
                  {ep.auth && <span className="badge bg-yellow-100 text-yellow-700">🔑 JWT</span>}
                </div>
                <p className="text-sm text-gray-600 mb-2">{ep.desc}</p>
                {ep.body && (
                  <pre className="bg-gray-900 text-green-400 text-xs rounded-lg p-3 overflow-x-auto">
                    {ep.body}
                  </pre>
                )}
              </div>
            ))}
          </div>

          <div className="bg-primary-50 border border-primary-100 rounded-xl p-4">
            <p className="text-sm font-semibold text-primary-800 mb-1">Authentification JWT</p>
            <p className="text-sm text-primary-700">
              Pour les endpoints protégés, ajoutez l'header:
            </p>
            <pre className="bg-primary-900 text-primary-200 text-xs rounded-lg p-3 mt-2">
              {`Authorization: Bearer <votre-token-jwt>

# Obtenir un token:
POST /api/auth/login
{ "email": "admin@smartsupport.com", "password": "Admin@123" }`}
            </pre>
          </div>
        </div>
      )}
    </div>
  )
}
