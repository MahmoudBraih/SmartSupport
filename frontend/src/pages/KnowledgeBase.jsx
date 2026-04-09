import { useState, useEffect } from 'react'
import { getKnowledgeBase, getAllKB, createKB, updateKB, deleteKB, searchKB } from '../api'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'

function KBModal({ item, onClose, onSaved }) {
  const [form, setForm] = useState(
    item || { title: '', content: '', category: '', tags: '', active: true }
  )
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      if (item?.id) {
        await updateKB(item.id, form)
        toast.success('Article mis à jour')
      } else {
        await createKB(form)
        toast.success('Article créé')
      }
      onSaved()
    } catch {
      toast.error('Erreur lors de l\'enregistrement')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg max-h-[90vh] overflow-y-auto">
        <div className="p-6 border-b border-gray-100">
          <h2 className="text-lg font-semibold">
            {item?.id ? 'Modifier l\'article' : 'Nouvel article'}
          </h2>
        </div>
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Titre *</label>
            <input
              className="input-field"
              value={form.title}
              onChange={e => setForm({ ...form, title: e.target.value })}
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Contenu *</label>
            <textarea
              className="input-field min-h-[120px] resize-y"
              value={form.content}
              onChange={e => setForm({ ...form, content: e.target.value })}
              rows={6}
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Catégorie</label>
            <input
              className="input-field"
              value={form.category}
              onChange={e => setForm({ ...form, category: e.target.value })}
              placeholder="ex: Technique, Facturation..."
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Tags <span className="text-gray-400">(séparés par des virgules)</span>
            </label>
            <input
              className="input-field"
              value={form.tags}
              onChange={e => setForm({ ...form, tags: e.target.value })}
              placeholder="mot-de-passe, connexion, authentification"
            />
          </div>
          <label className="flex items-center gap-2 text-sm cursor-pointer">
            <input
              type="checkbox"
              checked={form.active}
              onChange={e => setForm({ ...form, active: e.target.checked })}
            />
            Article actif (visible par les utilisateurs et utilisé par l'IA)
          </label>
          <div className="flex gap-3 pt-2">
            <button type="button" onClick={onClose} className="btn-secondary flex-1">Annuler</button>
            <button type="submit" disabled={loading} className="btn-primary flex-1">
              {loading ? 'Enregistrement...' : 'Enregistrer'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function KnowledgeBase() {
  const [articles, setArticles] = useState([])
  const [loading, setLoading] = useState(true)
  const [searchQuery, setSearchQuery] = useState('')
  const [selectedArticle, setSelectedArticle] = useState(null)
  const [showModal, setShowModal] = useState(false)
  const [editItem, setEditItem] = useState(null)
  const { isAgentOrAdmin } = useAuth()

  const fetchArticles = async () => {
    setLoading(true)
    try {
      const fn = isAgentOrAdmin() ? getAllKB : getKnowledgeBase
      const { data } = await fn()
      setArticles(data)
    } catch {
      toast.error('Erreur lors du chargement')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchArticles() }, [])

  const handleSearch = async () => {
    if (!searchQuery.trim()) {
      fetchArticles()
      return
    }
    setLoading(true)
    try {
      const { data } = await searchKB(searchQuery)
      setArticles(data)
    } catch {
      toast.error('Erreur lors de la recherche')
    } finally {
      setLoading(false)
    }
  }

  const handleDelete = async (id) => {
    if (!confirm('Supprimer cet article ?')) return
    try {
      await deleteKB(id)
      toast.success('Article supprimé')
      if (selectedArticle?.id === id) setSelectedArticle(null)
      fetchArticles()
    } catch {
      toast.error('Erreur lors de la suppression')
    }
  }

  const openCreate = () => { setEditItem(null); setShowModal(true) }
  const openEdit = (item) => { setEditItem(item); setShowModal(true) }
  const closeModal = () => { setShowModal(false); setEditItem(null) }
  const onSaved = () => { closeModal(); fetchArticles() }

  return (
    <div className="max-w-6xl mx-auto space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Base de Connaissances</h1>
          <p className="text-sm text-gray-500 mt-0.5">
            Articles utilisés par l'IA pour répondre aux tickets
          </p>
        </div>
        {isAgentOrAdmin() && (
          <button onClick={openCreate} className="btn-primary">+ Nouvel article</button>
        )}
      </div>

      {/* Search */}
      <div className="card py-4">
        <div className="flex gap-2">
          <input
            type="text"
            value={searchQuery}
            onChange={e => setSearchQuery(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && handleSearch()}
            placeholder="Rechercher dans la base de connaissances..."
            className="input-field flex-1"
          />
          <button onClick={handleSearch} className="btn-primary">Rechercher</button>
          {searchQuery && (
            <button onClick={() => { setSearchQuery(''); fetchArticles() }} className="btn-secondary">
              Effacer
            </button>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        {/* Articles list */}
        <div className="lg:col-span-1 space-y-2">
          {loading ? (
            <div className="flex justify-center py-8">
              <div className="animate-spin w-8 h-8 border-4 border-primary-600 border-t-transparent rounded-full" />
            </div>
          ) : articles.length === 0 ? (
            <div className="card text-center py-10 text-gray-500">
              <span className="text-4xl block mb-2">📚</span>
              <p>Aucun article trouvé</p>
            </div>
          ) : (
            articles.map(article => (
              <div
                key={article.id}
                onClick={() => setSelectedArticle(article)}
                className={`card cursor-pointer transition-all hover:border-primary-300 p-4 ${
                  selectedArticle?.id === article.id ? 'border-primary-500 bg-primary-50' : ''
                }`}
              >
                <div className="flex items-start justify-between gap-2">
                  <div className="flex-1 min-w-0">
                    <p className="font-medium text-sm text-gray-900 line-clamp-2">{article.title}</p>
                    {article.category && (
                      <span className="badge bg-gray-100 text-gray-600 mt-1">{article.category}</span>
                    )}
                  </div>
                  {!article.active && (
                    <span className="badge bg-gray-100 text-gray-400 flex-shrink-0">Inactif</span>
                  )}
                </div>
              </div>
            ))
          )}
        </div>

        {/* Article detail */}
        <div className="lg:col-span-2">
          {selectedArticle ? (
            <div className="card">
              <div className="flex items-start justify-between gap-4 mb-4">
                <div>
                  <h2 className="text-lg font-semibold text-gray-900">{selectedArticle.title}</h2>
                  <div className="flex gap-2 mt-1 flex-wrap">
                    {selectedArticle.category && (
                      <span className="badge bg-blue-100 text-blue-700">{selectedArticle.category}</span>
                    )}
                    {!selectedArticle.active && (
                      <span className="badge bg-gray-100 text-gray-500">Inactif</span>
                    )}
                  </div>
                </div>
                {isAgentOrAdmin() && (
                  <div className="flex gap-2 flex-shrink-0">
                    <button
                      onClick={() => openEdit(selectedArticle)}
                      className="btn-secondary text-sm"
                    >
                      Modifier
                    </button>
                    <button
                      onClick={() => handleDelete(selectedArticle.id)}
                      className="btn-danger text-sm"
                    >
                      Supprimer
                    </button>
                  </div>
                )}
              </div>

              <div className="prose prose-sm max-w-none">
                <p className="text-gray-700 whitespace-pre-wrap leading-relaxed">
                  {selectedArticle.content}
                </p>
              </div>

              {selectedArticle.tags && (
                <div className="mt-4 pt-4 border-t border-gray-100">
                  <p className="text-xs text-gray-500 uppercase tracking-wide mb-2">Tags</p>
                  <div className="flex gap-1.5 flex-wrap">
                    {selectedArticle.tags.split(',').map(tag => (
                      <span key={tag} className="badge bg-gray-100 text-gray-600">
                        {tag.trim()}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ) : (
            <div className="card h-64 flex items-center justify-center text-center text-gray-400">
              <div>
                <span className="text-5xl block mb-3">📖</span>
                <p>Sélectionnez un article pour le lire</p>
              </div>
            </div>
          )}
        </div>
      </div>

      {showModal && (
        <KBModal item={editItem} onClose={closeModal} onSaved={onSaved} />
      )}
    </div>
  )
}
