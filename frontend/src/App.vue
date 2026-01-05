<template>
  <router-view/>
</template>

<script>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const store = useStore()
    const route = useRoute()

    const currentUser = computed(() => store.state.user)

    const showHeader = computed(() => {
      return route.path !== '/login' && route.path !== '/register'
    })

    return {
      currentUser,
      showHeader
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

#app {
  min-height: 100vh;
  border-radius: 0 !important;
}
</style>
