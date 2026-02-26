import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { BookOpen, Mail, Lock, ShieldCheck, UserRound, ArrowRight } from 'lucide-react'
import { apiFetch, safeJson } from '../services/apiClient'

const Login = () => {
  const navigate = useNavigate()
  const [mode, setMode] = useState('login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fullName, setFullName] = useState('')
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (isSubmitting) return
    setError('')
    if (mode === 'register' && password.trim().length < 8) {
      setError('La contrasena debe tener al menos 8 caracteres.')
      return
    }
    try {
      setIsSubmitting(true)
      if (mode === 'register') {
        const response = await apiFetch('/ms-books-catalogue/auth/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            email: email.trim(),
            password,
            fullName: fullName.trim() || undefined,
          }),
        })
        if (!response.ok) {
          const payload = await safeJson(response)
          const message = payload?.message || 'No se pudo crear la cuenta.'
          throw new Error(message)
        }
      }

      const loginResponse = await apiFetch('/ms-books-catalogue/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email: email.trim(), password }),
      })
      if (!loginResponse.ok) {
        const payload = await safeJson(loginResponse)
        const message = payload?.message || 'Credenciales invalidas.'
        throw new Error(message)
      }
      const loginPayload = await safeJson(loginResponse)
      if (loginPayload?.userId) {
        localStorage.setItem('authUser', JSON.stringify(loginPayload))
      } else {
        localStorage.setItem('authUser', JSON.stringify({ email: email.trim() }))
      }
      navigate('/catalog')
    } catch (err) {
      setError(err.message || 'No se pudo completar la operacion.')
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleGuest = () => {
    navigate('/catalog')
  }

  return (
    <section className="login">
      <div className="login__card">
        <div className="login__aside">
          <div className="login__brand">
            <BookOpen size={28} />
            <div>
              <p className="login__logo-label">Relatos de papel</p>
              <p className="login__logo-subtitle">Historias que inspiran</p>
            </div>
          </div>
          <div className="login__benefits">
            <div className="login__benefit">
              <ShieldCheck size={20} />
              <div>
                <h4 className="login__benefit-title">Pagos seguros</h4>
                <p className="login__benefit-text">Proteccion en cada compra con nuestros partners.</p>
              </div>
            </div>
            <div className="login__benefit">
              <UserRound size={20} />
              <div>
                <h4 className="login__benefit-title">Listas personalizadas</h4>
                <p className="login__benefit-text">Recibe sugerencias hechas a tu medida.</p>
              </div>
            </div>
          </div>
        </div>

        <div className="login__form">
          <div className="login__form-header">
            <h2>{mode === 'register' ? 'Crea tu cuenta' : 'Inicia sesion'}</h2>
            <p>
              {mode === 'register'
                ? 'Registra tus datos para acceder a compras y recomendaciones.'
                : 'Accede a tus pedidos y continua explorando nuestro catalogo.'}
            </p>
          </div>

          <form className="login__fields" onSubmit={handleSubmit}>
            {mode === 'register' && (
              <label className="login__field">
                <span className="login__label">Nombre completo</span>
                <div className="login__input">
                  <UserRound size={18} />
                  <input
                    type="text"
                    name="fullName"
                    placeholder="Tu nombre"
                    value={fullName}
                    onChange={(event) => setFullName(event.target.value)}
                  />
                </div>
              </label>
            )}

            <label className="login__field">
              <span className="login__label">Correo electronico</span>
              <div className="login__input">
                <Mail size={18} />
                <input
                  type="email"
                  name="email"
                  placeholder="tu@email.com"
                  required
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                />
              </div>
            </label>

            <label className="login__field">
              <span className="login__label">Contrasena</span>
              <div className="login__input">
                <Lock size={18} />
                <input
                  type="password"
                  name="password"
                  placeholder="********"
                  required
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                />
              </div>
            </label>

            <div className="login__options">
              <label className="login__remember">
                <input type="checkbox" name="remember" />
                Recordarme
              </label>
              <a className="login__link" href="#">
                ¿Olvidaste tu contrasena?
              </a>
            </div>

            {error && <p className="login__error">{error}</p>}

            <button type="submit" className="login__submit" disabled={isSubmitting}>
              {isSubmitting ? 'Procesando...' : 'Continuar'} <ArrowRight size={18} />
            </button>
          </form>

          <button
            type="button"
            className="login__guest"
            onClick={() => setMode(mode === 'register' ? 'login' : 'register')}
          >
            {mode === 'register' ? 'Ya tengo cuenta' : 'Crear cuenta'}
          </button>

          <button type="button" className="login__guest" onClick={handleGuest}>
            Continuar sin cuenta
          </button>
        </div>
      </div>
    </section>
  )
}

export default Login
