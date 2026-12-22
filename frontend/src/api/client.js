import axios from 'axios'

// All requests go to /api/..., which Vite proxies to http://localhost:8080
const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

export default api
