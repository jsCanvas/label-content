import Vue from 'vue'
import Vuex from 'vuex'
import { creatorApi, userApi } from '@/api'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    creator: JSON.parse(localStorage.getItem('creator') || 'null'),
    authReady: false
  },
  getters: {
    isLoggedIn: state => !!state.user,
    isCreator: state => state.user && state.user.role >= 1,
    isAdmin: state => state.user && state.user.role === 2,
    userId: state => state.user ? state.user.id : null,
    creatorId: state => state.creator ? state.creator.id : null
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
      }
    },
    SET_CREATOR(state, creator) {
      state.creator = creator
      if (creator) {
        localStorage.setItem('creator', JSON.stringify(creator))
      } else {
        localStorage.removeItem('creator')
      }
    },
    SET_AUTH_READY(state, ready) {
      state.authReady = ready
    },
    UPDATE_BALANCE(state, amount) {
      if (state.user) {
        state.user.balance = parseFloat(state.user.balance) + parseFloat(amount)
        localStorage.setItem('user', JSON.stringify(state.user))
      }
    }
  },
  actions: {
    async login({ dispatch, commit }, user) {
      await dispatch('hydrateUser', user)
      commit('SET_AUTH_READY', true)
    },
    async hydrateUser({ commit, dispatch }, user) {
      commit('SET_USER', user)
      if (user && user.role === 1) {
        await dispatch('fetchCreatorProfile', user.id)
      } else {
        commit('SET_CREATOR', null)
      }
    },
    async fetchCreatorProfile({ commit }, userId) {
      try {
        const res = await creatorApi.getByUserId(userId)
        commit('SET_CREATOR', res.data || null)
      } catch (error) {
        commit('SET_CREATOR', null)
        if (error.response?.status && error.response.status !== 404) {
          console.error('获取创作者信息失败:', error)
        }
      }
    },
    async restoreSession({ state, commit, dispatch }) {
      if (state.authReady) {
        return state.user
      }
      try {
        const res = await userApi.me()
        await dispatch('hydrateUser', res.data)
        return res.data
      } catch (error) {
        commit('SET_USER', null)
        commit('SET_CREATOR', null)
        return null
      } finally {
        commit('SET_AUTH_READY', true)
      }
    },
    async logout({ commit }, options = {}) {
      const { remote = true } = options
      if (remote) {
        try {
          await userApi.logout()
        } catch (error) {
          console.error('退出登录失败:', error)
        }
      }
      commit('SET_USER', null)
      commit('SET_CREATOR', null)
      commit('SET_AUTH_READY', true)
    },
    setCreator({ commit }, creator) {
      commit('SET_CREATOR', creator)
    },
    updateBalance({ commit }, amount) {
      commit('UPDATE_BALANCE', amount)
    }
  }
})
