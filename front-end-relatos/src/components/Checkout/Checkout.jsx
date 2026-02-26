import './Checkout.css'
import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { apiFetch, safeJson } from '../../services/apiClient'

const Checkout = ({ cart, clearCart }) => {
  const navigate = useNavigate()
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [error, setError] = useState('')
  const loginRedirectedRef = useRef(false)

  const total = cart.reduce((acc, item) => acc + (item.price * (item.quantity || 1)), 0)

  const handlePayment = async () => {
    if (isSubmitting) return
    setError('')
    const items = cart
      .filter((item) => item?.isbn)
      .map((item) => ({
        isbn: item.isbn,
        quantity: item.quantity || 1,
      }))
    if (items.length === 0) {
      setError('No hay items válidos para comprar.')
      return
    }
    try {
      setIsSubmitting(true)
      const response = await apiFetch('/ms-books-payments/purchases', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ items }),
      })
      if (!response.ok) {
        const payload = await safeJson(response)
        const message = payload?.message || 'No se pudo confirmar el pago.'
        throw new Error(message)
      }
      alert('✅ El pedido se ha realizado correctamente')
      clearCart()
      navigate('/catalog')
    } catch (err) {
      setError(err.message || 'No se pudo confirmar el pago.')
    } finally {
      setIsSubmitting(false)
    }
  }

  useEffect(() => {
    const authUser = localStorage.getItem('authUser')
    if (!authUser) {
      if (loginRedirectedRef.current) return
      loginRedirectedRef.current = true
      alert('Debes iniciar sesion para finalizar el pago.')
      navigate('/login')
      return
    }
    if (cart.length === 0) {
      navigate('/catalog')
    }
  }, [cart, navigate])

  return (
    <section className="checkout">
      <h1>Checkout</h1>

      <ul>
        {cart.map((item, index) => (
          <li key={index}>
            {item.title} - Cant: {item.quantity || 1} — $ {(item.price * (item.quantity || 1)).toFixed(2)}
          </li>
        ))}
      </ul>

      <h3>Total: $ {total.toFixed(2)}</h3>

      {error && <p className="checkout__error">{error}</p>}

      <button onClick={handlePayment} disabled={isSubmitting}>
        {isSubmitting ? 'Procesando...' : 'Confirmar Pago'}
      </button>
    </section>
  )
}

export default Checkout
