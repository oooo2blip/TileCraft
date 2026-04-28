import axios from 'axios'

const api = axios.create({
  baseURL: '/api/auth',
  headers: {
    'Content-Type': 'application/json'
  }
})

export async function login(credentials) {
  const response = await api.post('/login', credentials)
  return response.data
}

export async function register(credentials) {
  const response = await api.post('/register', credentials)
  return response.data
}

export default {
  login,
  register
}
