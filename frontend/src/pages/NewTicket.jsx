import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { createTicket, getCategories } from '../api'
import toast from 'react-hot-toast'

export default function NewTicket() {
  const [form, setForm] = useState({
    title: '',
    description: '',
    priority: 'MOYENNE',
    categoryId: '',
  })
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  useEffect(() => {
    getCategories().then(r => setCategories(r.data)).catch(() => {})
  }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      const payload = {
        ...form,
        categoryId: form.categoryId ? parseInt(form.categoryId) : null,
      }
      const { data } = await createTicket(payload)
      toast.success('Ticket créé avec succès ! L\'IA analyse votre demande...')
      navigate(`/tickets/${data.id}`)
    } catch (err) {
      const msg = err.response?.data?.message || 'Erreur lors de la création du ticket'
      toast.error(msg)
    } finally {
      setLoading(false)
    }
  }

  const PRIORITIES = [
    { value: 'FAIBLE', label: 'Faible', desc: 'Peut attendre, non urgent', color: 'text-gray-600' },
    { value: 'MOYENNE', label: 'Moyenne', desc: 'Impact modéré', color: 'text-blue-600' },
    { value: 'HAUTE', label: 'Haute', desc: 'Impact important', color: 'text-orange-600' },
    { value: 'URGENTE', label: 'Urgente', desc: 'Bloquant, besoin immédiat', color: 'text-red-600' },
  ]

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Nouveau Ticket</h1>
        <p className="text-sm text-gray-500 mt-1">
          Notre IA analysera votre demande et tentera de vous répondre automatiquement
        </p>
      </div>

      <form onSubmit={handleSubmit} className="card space-y-5">
        {/* Title */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Titre <span className="text-red-500">*</span>
          </label>
          <input
            type="text"
            value={form.title}
            onChange={e => setForm({ ...form, title: e.target.value })}
            className="input-field"
            placeholder="Résumez votre problème en une ligne"
            required
          />
        </div>

        {/* Description */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Description <span className="text-red-500">*</span>
          </label>
          <textarea
            value={form.description}
            onChange={e => setForm({ ...form, description: e.target.value })}
            className="input-field min-h-[120px] resize-y"
            placeholder="Décrivez votre problème en détail. Plus vous êtes précis, mieux nous pouvons vous aider."
            required
            rows={5}
          />
        </div>

        {/* Category */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Catégorie</label>
          <select
            value={form.categoryId}
            onChange={e => setForm({ ...form, categoryId: e.target.value })}
            className="input-field"
          >
            <option value="">Sélectionner une catégorie</option>
            {categories.map(cat => (
              <option key={cat.id} value={cat.id}>{cat.name}</option>
            ))}
          </select>
        </div>

        {/* Priority */}
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">
            Priorité <span className="text-red-500">*</span>
          </label>
          <div className="grid grid-cols-2 gap-2">
            {PRIORITIES.map(p => (
              <label
                key={p.value}
                className={`flex items-start gap-3 p-3 border-2 rounded-lg cursor-pointer transition-all ${
                  form.priority === p.value
                    ? 'border-primary-500 bg-primary-50'
                    : 'border-gray-200 hover:border-gray-300'
                }`}
              >
                <input
                  type="radio"
                  name="priority"
                  value={p.value}
                  checked={form.priority === p.value}
                  onChange={e => setForm({ ...form, priority: e.target.value })}
                  className="mt-0.5"
                />
                <div>
                  <p className={`text-sm font-semibold ${p.color}`}>{p.label}</p>
                  <p className="text-xs text-gray-400">{p.desc}</p>
                </div>
              </label>
            ))}
          </div>
        </div>

        {/* AI notice */}
        <div className="bg-purple-50 border border-purple-100 rounded-lg p-3 flex gap-2">
          <span className="text-lg">🤖</span>
          <p className="text-sm text-purple-700">
            Notre IA SmartSupport analysera automatiquement votre ticket et tentera de vous fournir
            une réponse immédiate basée sur notre base de connaissances.
          </p>
        </div>

        <div className="flex gap-3 pt-2">
          <button type="button" onClick={() => navigate('/tickets')} className="btn-secondary flex-1">
            Annuler
          </button>
          <button type="submit" disabled={loading} className="btn-primary flex-1">
            {loading ? 'Création en cours...' : 'Soumettre le ticket'}
          </button>
        </div>
      </form>
    </div>
  )
}
