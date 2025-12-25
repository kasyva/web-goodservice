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
        
        <el-divider content-position="left">修改密码</el-divider>
        
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="修改密码时必填" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="留空则不修改密码" show-password :disabled="!passwordForm.oldPassword"></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password :disabled="!passwordForm.newPassword"></el-input>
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
import { ElMessage, ElMessageBox } from 'element-plus'

const userFormRef = ref(null)
const user = reactive({})
const originalUser = reactive({})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePhone = (rule, value, callback) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号格式'))
  } else {
    callback()
  }
}

const rules = reactive({
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  userProfile: [{message: '请输入个人简介', trigger: 'blur' }]
})

const loadUser = async () => {
  const stored = JSON.parse(localStorage.getItem('user') || '{}')
  if (!stored.id) return

  try {
    const res = await axios.get(`/users/${stored.id}`)
    if (res.data.success) {
      Object.assign(user, res.data.data)
      Object.assign(originalUser, res.data.data)
    } else {
      ElMessage.error("无法获取用户信息")
    }
  } catch (err) {
    ElMessage.error("获取用户信息失败")
  }
}

const verifyOldPassword = async () => {
  try {
    const res = await axios.post(`/users/${user.id}/verify-password`, {
      oldPassword: passwordForm.oldPassword
    })
    return res.data.success
  } catch (err) {
    return false
  }
}

const hasPasswordChanges = () => {
  return passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword
}

const handleSave = async () => {
  try {
    await userFormRef.value.validate()
  } catch {
    return
  }

  // 检查是否有密码修改
  if (hasPasswordChanges()) {
    if (!passwordForm.oldPassword) {
      ElMessage.error('请输入旧密码')
      return
    }
    
    if (!passwordForm.newPassword) {
      ElMessage.error('请输入新密码')
      return
    }
    
    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
      ElMessage.error('两次输入的新密码不一致')
      return
    }

    const isOldPasswordValid = await verifyOldPassword()
    if (!isOldPasswordValid) {
      ElMessage.error('旧密码不正确')
      return
    }
  }

  // 构建确认信息
  let confirmMessage = '确认要保存以下修改吗？\n'
  const changes = []
  
  if (user.phone !== originalUser.phone) {
    changes.push(`手机号: ${originalUser.phone || '(空)'} → ${user.phone || '(空)'}`)
  }
  if (user.userProfile !== originalUser.userProfile) {
    changes.push(`个人简介: 已修改`)
  }
  if (passwordForm.newPassword) {
    changes.push('密码: 将被修改')
  }

  if (changes.length === 0) {
    ElMessage.info('没有需要保存的修改')
    return
  }

  confirmMessage += changes.join('\n')

  // 弹窗确认
  try {
    await ElMessageBox.confirm(confirmMessage, '确认修改', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  // 执行保存
  try {
    const updateData = {
      phone: user.phone,
      userProfile: user.userProfile
    }
    if (passwordForm.newPassword) {
      updateData.password = passwordForm.newPassword
    }
    
    const response = await axios.put(`/users/${user.id}`, updateData)
    if (response.data.success) {
      ElMessage.success('更新成功')
      localStorage.setItem('user', JSON.stringify(user))
      Object.assign(originalUser, user)
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('更新失败：' + (error.response?.data?.message || error.message))
  }
}

const handleCancel = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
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
  max-width: 300px;
}
.profile .el-textarea {
  max-width: 300px;
}

h2 {
  margin: 0;
}
</style>
