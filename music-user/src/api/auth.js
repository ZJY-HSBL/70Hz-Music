import { http } from './client'

function unwrap ({ data }) {
  if (data.code !== '200') throw new Error(data.msg || '操作失败，请稍后重试')
  return data.data
}

export async function currentSession () {
  const response = await http.get('/user/session')
  if (response.data.code === '105') return null
  return unwrap(response)
}

export function signIn (account, password) {
  return http.post('/user/login', { account, password }).then(unwrap)
}

export function sendCode (phone) {
  return http.post('/user/sendSMS/' + encodeURIComponent(phone)).then(unwrap)
}

export async function signInByPhone (userPhone, code) {
  await http.post('/user/validSMS', new URLSearchParams({ userPhone, code })).then(unwrap)
  await http.get('/user/loginPhone', { params: { userPhone } }).then(unwrap)
  return http.get('/user/session').then(unwrap)
}

export function signOut () {
  return http.get('/user/logout').then(unwrap)
}

export function checkAccount (account) {
  return http.get('/user/userByAccount', { params: { account } }).then(unwrap)
}

export function register (user) {
  return http.post('/user/register', user).then(unwrap)
}
