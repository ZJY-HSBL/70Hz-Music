import axios from 'axios'

export const API_BASE = (import.meta.env.VITE_API_URL || 'http://127.0.0.1:8081').replace(/\/+$/, '')
const client = axios.create({ baseURL: API_BASE, timeout: 15000, withCredentials: true })

export function get(url, params = {}) {
  return client.get(url, { params }).then(response => response.data)
}

export function post(url, data = {}) {
  return client.post(url, data).then(response => response.data)
}

export function unwrap(result) {
  if (String(result.code) !== '1') throw new Error(result.message || result.msg || '操作失败')
  return result.data
}

export function pageData(result) {
  const { records, total } = unwrap(result)
  return { rows: records, total }
}

export const mediaUrl = path => path ? API_BASE + '/' + path.replace(/^\/+/, '') : ''
