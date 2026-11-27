import { reactive } from 'vue'
import { getCurrentTeacher } from '@/api/auth'
import { getToken, clearAuth } from '@/utils/auth'

const PROFILE_KEY = 'teacher_profile'

function readProfile() {
  try {
    return JSON.parse(localStorage.getItem(PROFILE_KEY)) || null
  } catch (e) {
    return null
  }
}

const state = reactive({
  profile: readProfile(),
  ready: false,
  loading: false
})

async function init() {
  if (!getToken() || state.ready || state.loading) return

  state.loading = true
  try {
    const profile = await getCurrentTeacher()
    if (profile) setProfile(profile)
    state.ready = true
  } catch (e) {
    state.ready = false
  } finally {
    state.loading = false
  }
}

function setProfile(profile) {
  state.profile = profile
  localStorage.setItem(PROFILE_KEY, JSON.stringify(profile || null))
}

function logout() {
  state.profile = null
  state.ready = false
  state.loading = false
  localStorage.removeItem(PROFILE_KEY)
  clearAuth()
}

export function useTeacherStore() {
  return { state, init, setProfile, logout }
}
