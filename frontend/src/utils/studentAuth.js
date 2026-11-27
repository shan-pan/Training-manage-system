const TOKEN_KEY = 'student_token'
const PROFILE_KEY = 'student_profile'

export function getStudentToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setStudentToken(token) {
  localStorage.setItem(TOKEN_KEY, token || '')
}

export function getStudentProfile() {
  try {
    return JSON.parse(localStorage.getItem(PROFILE_KEY)) || null
  } catch (e) {
    return null
  }
}

export function setStudentProfile(profile) {
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile || null))
}

export function clearStudentAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(PROFILE_KEY)
}

export function isStudentLoggedIn() {
  return Boolean(getStudentToken())
}
