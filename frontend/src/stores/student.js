import { reactive } from 'vue'
import {
  getStudentProfile as readProfile,
  getStudentToken,
  setStudentProfile as persistProfile,
  clearStudentAuth
} from '@/utils/studentAuth'
import { getStudentProfile } from '@/api/studentAuth'
import { listCart } from '@/api/studentCart'
import { getPurchasedCourses } from '@/api/studentOrder'

const state = reactive({
  profile: readProfile(),
  cartCount: 0,
  ready: false,
  loading: false
})

async function refreshCart() {
  if (!state.profile) {
    state.cartCount = 0
    return
  }
  try {
    const [purchased, cart] = await Promise.all([
      getPurchasedCourses(state.profile.id),
      listCart(state.profile.id)
    ])
    const purchasedIds = new Set((purchased || []).map((item) => Number(item.couId)))
    state.cartCount = (cart || []).filter(
      (item) => !purchasedIds.has(Number(item.couId))
    ).length
  } catch (e) {
    state.cartCount = 0
  }
}

async function init() {
  if (state.ready || state.loading) return

  const token = getStudentToken()
  if (!token) return

  state.loading = true
  try {
    const profile = await getStudentProfile()
    if (profile) setProfile(profile)
    state.ready = true
  } catch (e) {
    state.ready = false
  } finally {
    state.loading = false
  }

  await refreshCart()
}

function setProfile(profile) {
  state.profile = profile
  persistProfile(profile)
}

function setCartCount(count) {
  state.cartCount = Math.max(0, Number(count) || 0)
}

function logout() {
  state.profile = null
  state.cartCount = 0
  state.ready = false
  state.loading = false
  clearStudentAuth()
}

export function useStudentStore() {
  return {
    state,
    init,
    refreshCart,
    setProfile,
    setCartCount,
    logout
  }
}
