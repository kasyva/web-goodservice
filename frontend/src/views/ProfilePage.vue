<template>
  <div class="profile">
    <el-card>
      <template #header>
        <h2>个人信息</h2>
      </template>
      <el-form :model="user" :rules="rules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="user.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="user.realName" disabled></el-input>
        </el-form-item>
        <el-form-item label="用户类型">
          <el-input v-model="user.userType" disabled></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="user.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="个人简介" prop="userProfile">
          <el-input v-model="user.userProfile" type="textarea" placeholder="请输入个人简介"></el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="newPassword" type="password" placeholder="留空则不修改密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from '../axios'
import { ElMessage } from 'element-plus'

const userFormRef = ref(null)
const user = reactive({})
const newPassword = ref('')

const rules = reactive({
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  userProfile: [{ required: true, message: '请输入个人简介', trigger: 'blur' }]
})

const loadUser = async () => {
  const stored = JSON.parse(localStorage.getItem('user') || '{}')
  if (!stored.id) return

  try {
    const res = await axios.get(`/users/${stored.id}`)
    if (res.data.success) {
      Object.assign(user, res.data.data)   // 从后端获取完整用户信息
    } else {
      ElMessage.error("无法获取用户信息")
    }
  } catch (err) {
    ElMessage.error("获取用户信息失败")
  }
}


const handleSave = async () => {
  const valid = await userFormRef.value.validate()
  if (valid) {
    try {
      const updateData = {
        phone: user.phone,
        userProfile: user.userProfile
      }
      if (newPassword.value) {
        updateData.password = newPassword.value
      }
      
      const response = await axios.put(`/users/${user.id}`, updateData)
      if (response.data.success) {
        ElMessage.success('更新成功')
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        ElMessage.error(response.data.message)
      }
    } catch (error) {
      ElMessage.error('更新失败：' + (error.response?.data?.message || error.message))
    }
  }
}

const handleCancel = () => {
  newPassword.value = ''
  loadUser()
}

onMounted(() => {
  loadUser()
})
</script>

<style scoped>
.profile {
  max-width: 600px;
  margin: 20px auto;
}

.profile .el-input {
  max-width: 300px;   /* 自己设，推荐 250~350px */
}
.profile .el-textarea {
  max-width: 300px;
}

h2 {
  margin: 0;
}
</style>

