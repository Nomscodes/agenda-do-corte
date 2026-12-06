import { useEffect, useRef, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Menu, X } from 'lucide-react'
import { useCliente } from '../../context/ClienteContext'
import Frame from './Frame'
import ClienteNotificationBell from './ClienteNotificationBell'

const ITENS = [
  { to: '/buscar', label: 'Buscar salões' },
  { to: '/meus-agendamentos', label: 'Meus agendamentos' },
  { to: '/meus-dados', label: 'Meus dados' },
]

/** Area logada do cliente: sidebar no mesmo padrao do painel do responsavel. */
export default function ClienteLayout() {
  const { sair, usuario } = useCliente()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const [menuAberto, setMenuAberto] = useState(false)

  useEffect(() => { setMenuAberto(false) }, [pathname])

  // gaveta no celular: foco vai para o botao de fechar e Esc fecha
  const fecharRef = useRef(null)
  useEffect(() => {
    if (!menuAberto) return undefined
    fecharRef.current?.focus()
    const onKey = (e) => { if (e.key === 'Escape') setMenuAberto(false) }
    document.addEventListener('keydown', onKey)
    return () => document.removeEventListener('keydown', onKey)
  }, [menuAberto])

  return (
    <Frame>
      <div className="admin-layout">
        <div className={`side-backdrop${menuAberto ? ' open' : ''}`} onClick={() => setMenuAberto(false)} />
        <aside className={`sidebar${menuAberto ? ' open' : ''}`} aria-label="Menu da conta">
          <button type="button" className="side-close" ref={fecharRef} onClick={() => setMenuAberto(false)} aria-label="Fechar menu"><X size={20} aria-hidden="true" /></button>
          <div className="side-logo">{usuario?.nome || 'Minha conta'}</div>
          <nav className="side-nav" aria-label="Principal">
            {ITENS.map(({ to, label }) => (
              <NavLink key={to} to={to} className="side-item">{label}</NavLink>
            ))}
            <button type="button" className="side-item" onClick={async () => { await sair(); navigate('/acesso') }}>Sair</button>
          </nav>
        </aside>

        <div className="admin-main">
          <header className="topbar-admin">
            <div className="topbar-brand">
              <button type="button" className="menu-btn admin" onClick={() => setMenuAberto(true)} aria-label="Abrir menu"><Menu size={22} aria-hidden="true" /></button>
              <span>Agenda do Corte</span>
            </div>
            <div className="topbar-right">
              <ClienteNotificationBell />
            </div>
          </header>
          <main className="panel" id="conteudo"><Outlet /></main>
        </div>
      </div>
    </Frame>
  )
}
