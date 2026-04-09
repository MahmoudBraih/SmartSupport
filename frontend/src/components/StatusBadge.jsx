const STATUS_CONFIG = {
  OUVERT:   { label: 'Ouvert',    className: 'bg-green-100 text-green-800' },
  EN_COURS: { label: 'En cours',  className: 'bg-blue-100 text-blue-800' },
  RESOLU:   { label: 'Résolu',    className: 'bg-gray-100 text-gray-600' },
  FERME:    { label: 'Fermé',     className: 'bg-red-100 text-red-700' },
}

export default function StatusBadge({ status }) {
  const config = STATUS_CONFIG[status] || { label: status, className: 'bg-gray-100 text-gray-700' }
  return (
    <span className={`badge ${config.className}`}>
      {config.label}
    </span>
  )
}
