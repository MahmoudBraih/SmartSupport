import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Tickets from './pages/Tickets'
import TicketDetail from './pages/TicketDetail'
import NewTicket from './pages/NewTicket'
import KnowledgeBase from './pages/KnowledgeBase'
import Admin from './pages/Admin'

function RootRedirect() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (user.role === 'CLIENT') return <Navigate to="/tickets" replace />
  return <Navigate to="/dashboard" replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route path="/" element={<RootRedirect />} />

      <Route path="/dashboard" element={
        <ProtectedRoute roles={['AGENT', 'ADMIN']}>
          <Layout><Dashboard /></Layout>
        </ProtectedRoute>
      } />

      <Route path="/tickets" element={
        <ProtectedRoute>
          <Layout><Tickets /></Layout>
        </ProtectedRoute>
      } />

      <Route path="/tickets/new" element={
        <ProtectedRoute roles={['CLIENT']}>
          <Layout><NewTicket /></Layout>
        </ProtectedRoute>
      } />

      <Route path="/tickets/:id" element={
        <ProtectedRoute>
          <Layout><TicketDetail /></Layout>
        </ProtectedRoute>
      } />

      <Route path="/knowledge-base" element={
        <ProtectedRoute>
          <Layout><KnowledgeBase /></Layout>
        </ProtectedRoute>
      } />

      <Route path="/admin" element={
        <ProtectedRoute roles={['ADMIN']}>
          <Layout><Admin /></Layout>
        </ProtectedRoute>
      } />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
