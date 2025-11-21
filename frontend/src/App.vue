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

export default {
  name: 'App',
  // components: {
  //   Navbar
  // },
  data() {
    return {
      currentUser: null
    }
  },
  computed: {
    showHeader() {
      return this.$route.path !== '/login' && this.$route.path !== '/register'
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
