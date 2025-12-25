<template>
  <router-view/>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const currentUser = ref(null)

    const showHeader = computed(() => {
      return route.path !== '/login' && route.path !== '/register'
    })

    watch(
      () => localStorage.getItem('user'),
      (newUser) => {
        currentUser.value = newUser ? JSON.parse(newUser) : null
      },
      { immediate: true }
    )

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
