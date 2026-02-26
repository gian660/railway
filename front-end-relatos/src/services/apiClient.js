const normalizeBaseUrl = (value) => value.replace(/\/+$/, '')

const rawBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8762'
const API_BASE_URL = normalizeBaseUrl(rawBaseUrl)

const buildUrl = (path) => `${API_BASE_URL}${path.startsWith('/') ? '' : '/'}${path}`

export const apiFetch = (path, options) => fetch(buildUrl(path), options)

export const safeJson = async (response) => {
  try {
    return await response.json()
  } catch {
    return null
  }
}

export { API_BASE_URL }
