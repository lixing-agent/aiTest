import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

export function login(username, password) {
  return api.post('/login', { username, password })
}
