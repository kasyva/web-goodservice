<template>
  <div class="navbar">
    <div class="navbar-left">
      <h1>好服务平台</h1>
    </div>
    <el-menu mode="horizontal" class="navbar-menu">
      <el-menu-item index="home" @click="navigate('/home')">首页</el-menu-item>
      <el-menu-item index="my-requests" @click="navigate('/my-requests')">我需要</el-menu-item>
      <el-menu-item index="my-services" @click="navigate('/my-services')">我服务</el-menu-item>
      <el-menu-item index="service-requests" @click="navigate('/service-requests')">服务需求</el-menu-item>
      <el-menu-item index="statistics" @click="navigate('/statistics')">统计分析</el-menu-item>
      <el-menu-item index="profile" @click="navigate('/profile')">个人信息</el-menu-item>
      <el-menu-item index="logout" @click="handleLogout">退出</el-menu-item>
    </el-menu>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'Navbar',
  setup() {
    const router = useRouter()

    const navigate = (path) => {
      router.push(path)
    }

    const handleLogout = () => {
      localStorage.removeItem('user')
      localStorage.removeItem('token')
      router.push('/login')
    }

    return {
      navigate,
      handleLogout
    }
  }
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background: #409EFF;
}

.navbar-left h1 {
  color: white;
  font-size: 24px;
}

.navbar-menu {
  flex: 1;
  background: transparent;
  border: none;
}

.navbar-menu .el-menu-item {
  color: white;
}

.navbar-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
}
</style>


