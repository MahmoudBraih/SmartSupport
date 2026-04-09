import { NavLink } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const navItems = [
  { to: '/dashboard', label: 'Dashboard', icon: '📊', roles: ['AGENT', 'ADMIN'] },
  { to: '/tickets', label: 'Tickets', icon: '🎫', roles: ['CLIENT', 'AGENT', 'ADMIN'] },
  { to: '/tickets/new', label: 'Nouveau Ticket', icon: '➕', roles: ['CLIENT'] },
  { to: '/knowledge-base', label: 'Base de Connaissances', icon: '📚', roles: ['CLIENT', 'AGENT', 'ADMIN'] },
  { to: '/admin', label: 'Administration', icon: '⚙️', roles: ['ADMIN'] },
]

export default function Sidebar({ open, onClose }) {
  const { user } = useAuth()

  const filteredItems = navItems.filter(item => item.roles.includes(user?.role))

  return (
    <>
      {/* Overlay on mobile */}
      {open && (
        <div
          className="fixed inset-0 bg-black/40 z-20 lg:hidden"
          onClick={onClose}
        />
      )}

      <aside className={`
        fixed top-0 left-0 h-full w-64 bg-gray-900 text-white z-30
        transform transition-transform duration-300 ease-in-out
        ${open ? 'translate-x-0' : '-translate-x-full'}
        lg:translate-x-0 lg:static lg:z-auto
      `}>
        {/* Logo */}
        <div className="flex items-center gap-3 px-6 py-5 border-b border-gray-700">
          <div className="w-9 h-9 bg-primary-600 rounded-lg flex items-center justify-center text-lg">
            🛡️
          </div>
          <div>
            <h1 className="font-bold text-lg leading-tight">SmartSupport</h1>
            <p className="text-xs text-gray-400">Plateforme IA</p>
          </div>
        </div>

        {/* User info */}
        <div className="px-4 py-4 border-b border-gray-700">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 bg-primary-700 rounded-full flex items-center justify-center font-semibold text-sm">
              {user?.name?.charAt(0).toUpperCase()}
            </div>
            <div className="min-w-0">
              <p className="text-sm font-medium truncate">{user?.name}</p>
              <p className="text-xs text-gray-400">{user?.role}</p>
            </div>
          </div>
        </div>

        {/* Navigation */}
        <nav className="px-3 py-4 space-y-1">
          {filteredItems.map(item => (
            <NavLink
              key={item.to}
              to={item.to}
              onClick={onClose}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                  isActive
                    ? 'bg-primary-600 text-white'
                    : 'text-gray-300 hover:bg-gray-800 hover:text-white'
                }`
              }
            >
              <span className="text-base">{item.icon}</span>
              {item.label}
            </NavLink>
          ))}
        </nav>
      </aside>
    </>
  )
}
