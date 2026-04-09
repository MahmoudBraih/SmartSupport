const PRIORITY_CONFIG = {
  FAIBLE:  { label: 'Faible',   className: 'bg-gray-100 text-gray-600' },
  MOYENNE: { label: 'Moyenne',  className: 'bg-blue-100 text-blue-700' },
  HAUTE:   { label: 'Haute',    className: 'bg-orange-100 text-orange-700' },
  URGENTE: { label: 'Urgente',  className: 'bg-red-100 text-red-700' },
}

export default function PriorityBadge({ priority }) {
  const config = PRIORITY_CONFIG[priority] || { label: priority, className: 'bg-gray-100 text-gray-600' }
  return (
    <span className={`badge ${config.className}`}>
      {config.label}
    </span>
  )
}
