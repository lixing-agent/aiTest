import axios from 'axios'

const api = axios.create({ baseURL: '/api/category-config', timeout: 5000 })

export function getConfigList() { return api.get('/list') }
export function getConfigByCode(code) { return api.get(`/${code}`) }
export function saveConfig(data) { return api.post('/save', data) }
export function getSelectOptions() { return api.get('/select-options') }
