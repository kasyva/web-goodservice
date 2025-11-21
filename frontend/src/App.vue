<template>
<!--  <el-container>-->
<!--    <el-header v-if="showHeader">-->
<!--      <Navbar @update:user="currentUser = $event" />-->
<!--    </el-header>-->
<!--    <el-main>-->
<!--      <router-view @update:user="currentUser = $event" />-->
<!--    </el-main>-->
<!--  </el-container>-->
  <router-view/>
</template>

<script>
import Navbar from './components/Navbar.vue'
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  // components: {
  //   Navbar
  // },
  setup() {
    const route = useRoute()
    const currentUser = ref(null)

    const showHeader = computed(() => {
      return route.path !== '/login' && route.path !== '/register'
    })

    // You might need a way to update currentUser when user logs in/out.
    // This example assumes it's handled via local storage and component re-render on route change.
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
}

.el-header {
  padding: 0;
  background: #409EFF;
}

.el-main {
  min-height: calc(100vh - 60px);
}
</style>
