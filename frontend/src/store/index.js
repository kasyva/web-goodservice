import { createStore } from 'vuex'
import axios from '../axios'

export default createStore({
  state: {
    serviceTypes: [],
    regions: [],
    user: JSON.parse(sessionStorage.getItem('user')) || null
  },

  getters: {
    // 服务类型过滤选项
    serviceTypeFilters: (state) => {
      return state.serviceTypes.map(t => ({
        text: t.typeName,
        value: t.typeName
      }))
    },
    // 地域级联选项
    regionOptions: (state) => {
      const provMap = {}
      state.regions.forEach((r) => {
        if (!r.province) return
        if (!provMap[r.province]) provMap[r.province] = {}
        const city = r.city || ''
        if (!provMap[r.province][city]) provMap[r.province][city] = []
        provMap[r.province][city].push({
          value: r.id,
          label: r.regionName,
          regionId: r.id
        })
      })

      const opts = []
      for (const [p, cityObj] of Object.entries(provMap)) {
        const cityArr = []
        for (const [c, regionArr] of Object.entries(cityObj)) {
          cityArr.push({
            value: c,
            label: c,
            children: regionArr
          })
        }
        opts.push({
          value: p,
          label: p,
          children: cityArr
        })
      }
      return opts
    },
    // 用户相关 getters
    isLoggedIn: (state) => !!state.user,
    userId: (state) => state.user?.id,
    userType: (state) => state.user?.type || 'user',
    isAdmin: (state) => state.user?.type === 'system'
  },

  mutations: {
    SET_SERVICE_TYPES(state, types) {
      state.serviceTypes = types
    },
    SET_REGIONS(state, regions) {
      state.regions = regions
    },
    SET_USER(state, user) {
      state.user = user
      if (user) {
        sessionStorage.setItem('user', JSON.stringify(user))
      } else {
        sessionStorage.removeItem('user')
        sessionStorage.removeItem('token')
      }
    },
    UPDATE_USER(state, userData) {
      state.user = { ...state.user, ...userData }
      sessionStorage.setItem('user', JSON.stringify(state.user))
    }
  },

  actions: {
    async loadServiceTypes({ commit, state }) {
      if (state.serviceTypes.length > 0) return // 已加载则跳过
      try {
        const response = await axios.get('/service-types')
        if (response.data.success) {
          commit('SET_SERVICE_TYPES', response.data.data)
        }
      } catch (error) {
        console.error('加载服务类型失败', error)
      }
    },

    async loadRegions({ commit, state }) {
      if (state.regions.length > 0) return // 已加载则跳过
      try {
        const response = await axios.get('/regions')
        if (response.data.success) {
          commit('SET_REGIONS', response.data.data)
        }
      } catch (error) {
        console.error('加载地域失败', error)
      }
    },

    // 初始化公共数据
    async initCommonData({ dispatch }) {
      await Promise.all([
        dispatch('loadServiceTypes'),
        dispatch('loadRegions')
      ])
    },

    // 登录
    login({ commit }, userData) {
      commit('SET_USER', userData)
    },

    // 登出
    logout({ commit }) {
      commit('SET_USER', null)
    },

    // 更新用户信息
    updateUser({ commit }, userData) {
      commit('UPDATE_USER', userData)
    }
  }
})
