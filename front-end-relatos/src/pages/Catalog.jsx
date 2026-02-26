import { useEffect, useMemo, useState } from 'react'
import { Star } from 'lucide-react'
import BookCard from '../components/BookCard/BookCard'
import { apiFetch, safeJson } from '../services/apiClient'

const Catalog = ({ searchQuery = '', filters, addToCart }) => {
  const [books, setBooks] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [currentPage, setCurrentPage] = useState(1)
  const pageSize = 10
  const normalizedQuery = (filters?.title ?? searchQuery).trim()

  const buildQuery = () => {
    const params = new URLSearchParams()
    if (filters?.title) params.set('title', filters.title)
    if (filters?.author) params.set('author', filters.author)
    if (filters?.category) params.set('category', filters.category)
    const query = params.toString()
    return query ? `?${query}` : ''
  }

  useEffect(() => {
    const controller = new AbortController()
    const fetchBooks = async () => {
      try {
        setLoading(true)
        setError('')
        const query = buildQuery()
        const response = await apiFetch(`/ms-books-search/books${query}`, {
          signal: controller.signal,
        })
        if (!response.ok) {
          throw new Error('No se pudo cargar el catálogo.')
        }
        const data = await safeJson(response)
        const rawBooks = Array.isArray(data) ? data : (data?.books ?? [])
        let filtered = rawBooks.map((book) => ({
          ...book,
          price: Number(book.price ?? 0),
          image:
            book.image ??
            'https://images.pexels.com/photos/1030794/pexels-photo-1030794.jpeg?auto=compress&cs=tinysrgb&w=400',
          description: book.description ?? 'Descripción no disponible.',
        }))

        if (filters?.minPrice) {
          filtered = filtered.filter((b) => b.price >= Number(filters.minPrice))
        }

        if (filters?.maxPrice) {
          filtered = filtered.filter((b) => b.price <= Number(filters.maxPrice))
        }

        if (filters?.minRating) {
          filtered = filtered.filter((b) => (b.rating ?? 0) >= Number(filters.minRating))
        }

        setBooks(filtered)
      } catch (err) {
        if (err.name !== 'AbortError') {
          setError('No se pudo cargar el catálogo.')
        }
      } finally {
        setLoading(false)
      }
    }
    fetchBooks()
    return () => controller.abort()
  }, [normalizedQuery, filters])

  useEffect(() => {
    setCurrentPage(1)
  }, [normalizedQuery])

  useEffect(() => {
    const nextTotalPages = Math.ceil(books.length / pageSize)
    if (nextTotalPages > 0 && currentPage > nextTotalPages) {
      setCurrentPage(nextTotalPages)
    }
  }, [books.length, currentPage, pageSize])

  const recommended = useMemo(() => {
    const sorted = [...books].sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0))
    return sorted.slice(0, 4)
  }, [books])
  const heading = normalizedQuery ? `Resultados para "${filters?.title ?? searchQuery}"` : 'Todos los libros'
  const totalPages = Math.ceil(books.length / pageSize)
  const safePage = totalPages === 0 ? 1 : Math.min(currentPage, totalPages)
  const startIndex = (safePage - 1) * pageSize
  const visibleBooks = books.slice(startIndex, startIndex + pageSize)

  return (
    <section className="catalog">
      {!normalizedQuery && (
        <section className="catalog__section catalog__section--highlight">
          <div className="catalog__section-header">
            <h2 className="catalog__title">
              <Star className="catalog__star" fill="currentColor" />
              Recomendados para ti
            </h2>
          </div>

          <div className="catalog__grid">
            {recommended.map((book) => (
              <BookCard key={book.id} book={book} addToCart={addToCart} />
            ))}
          </div>
        </section>
      )}

      <section className="catalog__section">
        <div className="catalog__section-header">
          <div>
            <h2 className="catalog__title">{heading}</h2>
            <p className="catalog__subtitle">
              {books.length} resultado{books.length === 1 ? '' : 's'}
            </p>
          </div>
        </div>

        {loading ? (
          <div className="catalog__empty">
            <p>Cargando catálogo...</p>
          </div>
        ) : error ? (
          <div className="catalog__empty">
            <p>{error}</p>
          </div>
        ) : books.length === 0 ? (
          <div className="catalog__empty">
            <p>No encontramos libros que coincidan con tu busqueda.</p>
            <p>Prueba con otro titulo, autor o ISBN.</p>
          </div>
        ) : (
          <>
            <div className="catalog__grid">
              {visibleBooks.map((book) => (
                <BookCard key={book.id} book={book} addToCart={addToCart} />
              ))}
            </div>

            {books.length > pageSize && (
              <div className="catalog__pagination">
                <button
                  className="catalog__pagination-button"
                  type="button"
                  onClick={() => setCurrentPage((prev) => Math.max(1, prev - 1))}
                  disabled={safePage === 1}
                >
                  Anterior
                </button>
                <span className="catalog__pagination-info">
                  Página {safePage} de {totalPages}
                </span>
                <button
                  className="catalog__pagination-button"
                  type="button"
                  onClick={() => setCurrentPage((prev) => Math.min(totalPages, prev + 1))}
                  disabled={safePage === totalPages}
                >
                  Siguiente
                </button>
              </div>
            )}
          </>
        )}
      </section>
    </section>
  )
}

export default Catalog
