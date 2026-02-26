import { useEffect, useState } from 'react'
import { Link, useParams, useNavigate } from 'react-router-dom'
import './DetailsBook.css'
import { apiFetch, safeJson } from '../../services/apiClient'

const DetailsBook = ({ addToCart = () => {} }) => {
    const { id } = useParams()
    const navigate = useNavigate()
    const [book, setBook] = useState(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')
    const [notFound, setNotFound] = useState(false)

    useEffect(() => {
        const controller = new AbortController()
        const fetchBook = async () => {
            try {
                setLoading(true)
                setError('')
                setNotFound(false)
                const response = await apiFetch(`/ms-books-catalogue/books/${id}`, {
                    signal: controller.signal,
                })
                if (response.status === 404) {
                    setNotFound(true)
                    return
                }
                if (!response.ok) {
                    throw new Error('No se pudo cargar el libro.')
                }
                const data = await safeJson(response)
                setBook({
                    ...data,
                    price: Number(data.price ?? 0),
                    image:
                        data.image ??
                        'https://images.pexels.com/photos/1030794/pexels-photo-1030794.jpeg?auto=compress&cs=tinysrgb&w=400',
                    description: data.description ?? 'Descripción no disponible.',
                })
            } catch (err) {
                if (err.name !== 'AbortError') {
                    setError('No se pudo cargar el libro.')
                }
            } finally {
                setLoading(false)
            }
        }
        fetchBook()
        return () => controller.abort()
    }, [id])

    if (loading) {
        return (
            <div className="container">
                <Link to="/catalog" className="back-link">← Volver al catálogo</Link>
                <div className="error-message">
                    <h2>Cargando libro...</h2>
                </div>
            </div>
        )
    }

    if (error) {
        return (
            <div className="container">
                <Link to="/catalog" className="back-link">← Volver al catálogo</Link>
                <div className="error-message">
                    <h2>{error}</h2>
                </div>
            </div>
        )
    }

    if (notFound || !book) {
        return (
            <div className="container">
                <Link to="/catalog" className="back-link">← Volver al catálogo</Link>
                <div className="error-message">
                    <h2>Libro no encontrado</h2>
                    <p>El libro que buscas no existe en nuestro catálogo.</p>
                </div>
            </div>
        )
    }

      const handleAddToCart = () => {addToCart(book)}
      const handleGoToCart = () => {navigate('/cart')}

    return (
        <div className="container">
            <Link to="/catalog" className="back-link">← Volver al catálogo</Link>
            <div className="product-card">
                <div className="product-image">
                    <img src={book.image} alt={book.title} />
                </div>

                <div className="product-info">
                    <span className="category-badge">{book.category}</span>
                    
                    <h1>{book.title}</h1>
                    <p className="author">{book.author}</p>

                    <div className="meta-data">
                        <div className="meta-item">
                            <span className="label">ISBN</span>
                            <span className="value">{book.isbn}</span>
                        </div>
                    </div>

                    <div className="description">
                        <h3>Descripción</h3>
                        <p>{book.description}</p>
                    </div>

                    <div className="price-section">
                        <span className="price-label">Precio</span>
                        <div className="price">${Number(book.price ?? 0).toFixed(2)} <span className="currency">USD</span></div>
                    </div>

                    <div className="actions">
                        <button className="btn btn-primary" onClick={handleAddToCart}>
                            <i className="icon-cart">🛒</i> Añadir al carrito
                        </button>
                        <button className="btn btn-secondary"onClick={handleGoToCart}>Ver carrito</button>
                    </div>
                </div>
            </div>
        </div>
    )
}

export default DetailsBook
