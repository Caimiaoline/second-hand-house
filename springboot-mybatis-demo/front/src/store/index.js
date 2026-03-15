import { createStore } from 'vuex'

export default createStore({
  state: {
    user: null // 用户信息（未登录时为 null）
  },
  mutations: {
    // 设置用户信息
    setUser(state, user) {
      state.user = user
    },
    // 清除用户信息(如退出登录)
    clearUser(state) {
      state.user = null
    }
  },
  actions: {
    // 登录成功时调用此方法保存用户信息
    login({ commit }, { user, save }) {
      commit('setUser', user)
      if (save) {
        console.log("存储登录信息")
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        console.log("不存储登录信息")
      }

      // 本地存储
    },
    // 退出登录方法
    logout({ commit }) {
      commit('clearUser')
      // 删除本地存储
      localStorage.removeItem('user')
    },
    // 初始化用户信息（如从 localStorage 恢复）
    initializeUser({ commit }) {
      const user = localStorage.getItem('user')
      if (user) {
        console.log("已有登录信息")
        commit('setUser', JSON.parse(user))
      } else {
        console.log("无登录信息")
      }
    }
  },
  getters: {
    // 获取用户角色
    userRole: (state) => {
      return state.user?.role
    },
    // 判断是否已登录
    isAuthenticated: (state) => {
      return !!state.user
    },
    userStorage: (state) => {
      return state.user
    }
  }
})
