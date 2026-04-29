import axios from 'axios'

const api = axios.create({
  baseURL: '/api/grid',
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export async function getGrid() {
  const response = await api.get('')
  return response.data
}

export async function placeCell(x, y, type) {
  const response = await api.post('/place', { x, y, type })
  return response.data
}

export async function clearCell(x, y) {
  const response = await api.delete(`/clear/${x}/${y}`)
  return response.data
}

export async function advanceTurn() {
  const response = await api.post('/advance-turn')
  return response.data
}

export async function getTurnPreview() {
  const response = await api.get('/preview')
  return response.data
}

export async function resetGame() {
  const response = await api.post('/reset')
  return response.data
}

export default {
  getGrid,
  placeCell,
  clearCell,
  advanceTurn,
  getTurnPreview,
  resetGame
}
