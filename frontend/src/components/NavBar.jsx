import { NavLink } from 'react-router-dom'

const links = [
  { to: '/', label: 'Dashboard' },
  { to: '/tickets', label: 'Tickets' },
  { to: '/tickets/new', label: 'New Ticket' },
  { to: '/users', label: 'Users' },
]

export default function NavBar() {
  return (
    <nav className="navbar navbar-expand navbar-dark bg-dark mb-4">
      <div className="container">
        <span className="navbar-brand">Mini Helpdesk</span>
        <ul className="navbar-nav me-auto">
          {links.map((l) => (
            <li className="nav-item" key={l.to}>
              <NavLink to={l.to} end className="nav-link">
                {l.label}
              </NavLink>
            </li>
          ))}
        </ul>
        {/* TODO: role/user selector (spec section 1: no real login, pick a sample user) */}
      </div>
    </nav>
  )
}
