import { useState, useEffect } from 'react'
import { getDashboardStats } from '../api'
import {
  Chart as ChartJS,
  ArcElement,
  CategoryScale,
  LinearScale,
  BarElement,
  LineElement,
  PointElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js'
import { Doughnut, Bar, Line } from 'react-chartjs-2'
import toast from 'react-hot-toast'

ChartJS.register(
  ArcElement, CategoryScale, LinearScale, BarElement,
  LineElement, PointElement, Title, Tooltip, Legend, Filler
)

function StatCard({ label, value, icon, color, sub }) {
  return (
    <div className="card flex items-start gap-4">
      <div className={`w-12 h-12 rounded-xl flex items-center justify-center text-2xl ${color}`}>
        {icon}
      </div>
      <div>
        <p className="text-2xl font-bold text-gray-900">{value}</p>
        <p className="text-sm font-medium text-gray-600">{label}</p>
        {sub && <p className="text-xs text-gray-400 mt-0.5">{sub}</p>}
      </div>
    </div>
  )
}

export default function Dashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getDashboardStats()
      .then(r => setStats(r.data))
      .catch(() => toast.error('Erreur lors du chargement des statistiques'))
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin w-10 h-10 border-4 border-primary-600 border-t-transparent rounded-full" />
      </div>
    )
  }

  if (!stats) return null

  const donutData = {
    labels: ['Ouvert', 'En cours', 'Résolu', 'Fermé'],
    datasets: [{
      data: [stats.openTickets, stats.inProgressTickets, stats.resolvedTickets, stats.closedTickets],
      backgroundColor: ['#3b82f6', '#f59e0b', '#10b981', '#6b7280'],
      borderWidth: 0,
    }]
  }

  const priorityData = {
    labels: ['Urgente', 'Haute', 'Moyenne', 'Faible'],
    datasets: [{
      label: 'Tickets',
      data: [stats.urgentTickets, stats.highTickets, stats.mediumTickets, stats.lowTickets],
      backgroundColor: ['#ef4444', '#f97316', '#3b82f6', '#9ca3af'],
      borderRadius: 6,
    }]
  }

  const lineData = {
    labels: stats.ticketsPerDay.map(d => d.date),
    datasets: [{
      label: 'Tickets créés',
      data: stats.ticketsPerDay.map(d => d.count),
      borderColor: '#3b82f6',
      backgroundColor: 'rgba(59,130,246,0.1)',
      fill: true,
      tension: 0.4,
      pointBackgroundColor: '#3b82f6',
    }]
  }

  const chartOptions = { responsive: true, plugins: { legend: { position: 'bottom' } } }

  return (
    <div className="space-y-6 max-w-7xl mx-auto">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-gray-500 text-sm mt-1">Vue d'ensemble de votre support</p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Tickets" value={stats.totalTickets} icon="🎫" color="bg-blue-50" />
        <StatCard label="Ouverts" value={stats.openTickets} icon="🔓" color="bg-blue-50"
          sub={`+${stats.ticketsLast7Days} cette semaine`} />
        <StatCard label="En cours" value={stats.inProgressTickets} icon="⚡" color="bg-yellow-50" />
        <StatCard label="Résolus" value={stats.resolvedTickets} icon="✅" color="bg-green-50" />
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Urgents" value={stats.urgentTickets} icon="🚨" color="bg-red-50" />
        <StatCard label="Agents" value={stats.totalAgents} icon="👤" color="bg-purple-50" />
        <StatCard label="Clients" value={stats.totalClients} icon="👥" color="bg-indigo-50" />
        <StatCard label="Réponses IA" value={stats.aiMessages} icon="🤖" color="bg-emerald-50" />
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="card">
          <h3 className="font-semibold text-gray-800 mb-4">Tickets par statut</h3>
          <Doughnut data={donutData} options={chartOptions} />
        </div>

        <div className="card">
          <h3 className="font-semibold text-gray-800 mb-4">Tickets par priorité</h3>
          <Bar data={priorityData} options={{ ...chartOptions, plugins: { legend: { display: false } } }} />
        </div>

        <div className="card lg:col-span-1">
          <h3 className="font-semibold text-gray-800 mb-4">Tendance (7 jours)</h3>
          <Line data={lineData} options={{ ...chartOptions, plugins: { legend: { display: false } } }} />
        </div>
      </div>
    </div>
  )
}
