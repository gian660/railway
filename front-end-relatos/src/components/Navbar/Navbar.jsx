import { useEffect, useRef, useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { BookOpen, ShoppingCart, Search, UserCircle, LogOut } from 'lucide-react'
import { apiFetch, safeJson } from '../../services/apiClient'
import './Navbar.css'

const Navbar = ({ searchQuery, setSearchQuery, filters, setFilters, cartCount = 0, onCartClick }) => {
  const navigate = useNavigate()
  const [isMenuOpen, setIsMenuOpen] = useState(false)
  const menuRef = useRef(null)
  const [categories, setCategories] = useState([])
  const isLoggedIn = Boolean(localStorage.getItem('authUser'))

  const handleSearchChange = (event) => {
    const value = event.target.value
    if (setSearchQuery) {
      setSearchQuery(value)
    }
    if (setFilters) {
      setFilters((prev) => ({ ...prev, title: value }))
    }
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    navigate('/catalog')
  }

  const handleToggleMenu = () => {
    setIsMenuOpen((prev) => !prev)
  }

  const handleLogout = () => {
    localStorage.removeItem('authUser')
    setIsMenuOpen(false)
    navigate('/login')
  }

  const handleLogin = () => {
    setIsMenuOpen(false)
    navigate('/login')
  }

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (menuRef.current && !menuRef.current.contains(event.target)) {
        setIsMenuOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  useEffect(() => {
    let ignore = false
    const fetchCategories = async () => {
      try {
        const response = await apiFetch('/ms-books-search/books?aggregate=true')
        if (!response.ok) return
        const data = await safeJson(response)
        const aggs = data?.aggs ?? []
        if (!ignore && Array.isArray(aggs)) {
          const categoryKeys = aggs.map((bucket) => bucket?.key).filter(Boolean)
          setCategories([...new Set(categoryKeys)])
        }
      } catch {
        if (!ignore) {
          setCategories([])
        }
      }
    }
    fetchCategories()
    return () => {
      ignore = true
    }
  }, [])

  const handleClearFilters = () => {
    if (!setFilters) return
    setFilters((prev) => ({
      ...prev,
      author: '',
      category: '',
      minPrice: '',
      maxPrice: '',
      minRating: '',
      maxRating: '',
    }))
  }

  return (
    <header className="navbar">
      <div className="navbar__inner">
        <Link to="/" className="navbar__brand">
          <BookOpen className="navbar__brand-icon" size={28} />
          <div className="navbar__brand-text">
            <span className="navbar__brand-name">Relatos de papel</span>
            <small className="navbar__brand-subtitle">Tienda de libros</small>
          </div>
        </Link>

        <div className="navbar__search">
          <form className="navbar__search-form" onSubmit={handleSubmit}>
            <div className="navbar__search-wrapper">
              <Search size={18} className="navbar__search-icon" />
              <input
                type="search"
                name="search"
                placeholder="Buscar libros..."
                className="navbar__search-input"
                value={searchQuery}
                onChange={handleSearchChange}
              />
            </div>
          </form>
          <details className="navbar__filters">
            <summary className="navbar__filters-summary">Filtros</summary>
            <div className="navbar__filters-body">
              <label className="navbar__filter">
                Autor
                <input
                  type="text"
                  value={filters?.author ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, author: event.target.value }))}
                  placeholder="Buscar por autor"
                />
              </label>
              <label className="navbar__filter">
                Categoria
                <select
                  value={filters?.category ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, category: event.target.value }))}
                >
                  <option value="">Todas</option>
                  {categories.map((category) => (
                    <option key={category} value={category}>
                      {category}
                    </option>
                  ))}
                </select>
              </label>
              <label className="navbar__filter">
                Precio minimo
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  value={filters?.minPrice ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, minPrice: event.target.value }))}
                />
              </label>
              <label className="navbar__filter">
                Precio maximo
                <input
                  type="number"
                  min="0"
                  step="0.01"
                  value={filters?.maxPrice ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, maxPrice: event.target.value }))}
                />
              </label>
              <label className="navbar__filter">
                Rating minimo
                <input
                  type="number"
                  min="1"
                  max="5"
                  value={filters?.minRating ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, minRating: event.target.value }))}
                />
              </label>
              <label className="navbar__filter">
                Rating maximo
                <input
                  type="number"
                  min="1"
                  max="5"
                  value={filters?.maxRating ?? ''}
                  onChange={(event) => setFilters((prev) => ({ ...prev, maxRating: event.target.value }))}
                />
              </label>
              <button type="button" className="navbar__filters-clear" onClick={handleClearFilters}>
                Limpiar filtros
              </button>
            </div>
          </details>
        </div>

        <nav className="navbar__links">
          <Link to="/catalog" className="navbar__link">
            Libros
          </Link>
          <Link to="/helpCenter" className="navbar__link">
           Ayuda
          </Link>
          <div className="navbar__link navbar__link--cart" onClick={onCartClick} style={{cursor: 'pointer'}}>
            <ShoppingCart size={20} />
            {cartCount > 0 && <span className="navbar__badge">{cartCount}</span>}
          </div>
          <div className="navbar__user" ref={menuRef}>
            <button type="button" className="navbar__user-button" onClick={handleToggleMenu}>
              <UserCircle size={22} />
            </button>
            {isMenuOpen && (
              <div className="navbar__user-menu">
                {isLoggedIn ? (
                  <button type="button" className="navbar__user-item" onClick={handleLogout}>
                    <LogOut size={16} /> Cerrar sesion
                  </button>
                ) : (
                  <button type="button" className="navbar__user-item" onClick={handleLogin}>
                    <UserCircle size={16} /> Iniciar sesion
                  </button>
                )}
              </div>
            )}
          </div>
          
        </nav>
      </div>
    </header>
  )
}

export default Navbar
