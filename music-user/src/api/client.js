import axios from 'axios'

const baseURL = (import.meta.env.VITE_API_URL || 'http://127.0.0.1:8081').replace(/\/+$/, '')

export const http = axios.create({ baseURL, withCredentials: true, timeout: 15000 })
export const getUrl = path => path ? baseURL + '/' + path.replace(/^\/+/, '') : null
export const download = url => http.get(url, { responseType: 'blob', timeout: 120000 })
