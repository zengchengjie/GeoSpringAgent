import { createStore } from 'vuex'
import axios from 'axios'

export default createStore({
  state: {
    user: null,
    token: localStorage.getItem('token') || null,
    status: ''
  },
  getters: {
    isAuthenticated: state => !!state.token,
    currentUser: state => state.user,
    authStatus: state => state.status
  },
  mutations: {
    AUTH_REQUEST: (state) => {
      state.status = 'loading'
    },
    AUTH_SUCCESS: (state, { token, user }) => {
      state.status = 'success'
      state.token = token
      state.user = user
    },
    AUTH_ERROR: (state) => {
      state.status = 'error'
    },
    LOGOUT: (state) => {
      state.user = null
      state.token = null
      state.status = ''
    }
  },
  actions: {
    login({ commit }, { username, password }) {
      return new Promise((resolve, reject) => {
        commit('AUTH_REQUEST')
        const params = new URLSearchParams()
        params.append('username', username)
        params.append('password', password)

        axios.post('/api/auth/login', params)
          .then(response => {
            const token = response.data.token
            const user = {
              username: response.data.username,
              authorities: response.data.authorities
            }

            // 存储token到localStorage
            localStorage.setItem('token', token)
            // 设置axios默认的Authorization header
            axios.defaults.headers.common['Authorization'] = `Bearer ${token}`

            commit('AUTH_SUCCESS', { token, user })
            resolve(response)
          })
          .catch(err => {
            commit('AUTH_ERROR')
            // 清除localStorage中的token
            localStorage.removeItem('token')
            reject(err)
          })
      })
    },
    logout({ commit }) {
      return new Promise((resolve) => {
        commit('LOGOUT')
        localStorage.removeItem('token')
        // 删除axios默认的Authorization header
        delete axios.defaults.headers.common['Authorization']
        resolve()
      })
    }
  }
})
