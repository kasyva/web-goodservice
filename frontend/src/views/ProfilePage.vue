<template>
  <div class="profile">
    <el-card>
      <template #header>
        <h2>个人信息</h2>
      </template>
      <el-form :model="formData" :rules="rules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="formData.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="formData.realName" disabled></el-input>
        </el-form-item>
        <el-form-item label="用户类型">
          <el-input v-model="formData.userType" disabled></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="个人简介" prop="userProfile">
          <el-input v-model="formData.userProfile" type="textarea" placeholder="请输入个人简介"></el-input>
        </el-form-item>
        
        <el-divider content-position="left">修改密码</el-divider>
        
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="formData.oldPassword" type="password" placeholder="修改密码时必填" show-password></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="formData.newPassword" type="password" placeholder="至少6位，包含至少两个数字，不能全大写或全小写" show-password :disabled="!formData.oldPassword"></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="formData.confirmPassword" type="password" placeholder="请再次输入新密码" show-password :disabled="!formData.newPassword"></el-input>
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
import { useStore } from 'vuex'
import axios from '../axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const store = useStore()
const userFormRef = ref(null)
const originalUser = reactive({})

// 合并的表单数据对象
const formData = reactive({
  username: '',
  realName: '',
  userType: '',
  phone: '',
  userProfile: '',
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

const validateNewPassword = (rule, value, callback) => {
  // 如果没有输入新密码，跳过验证
  if (!value) {
    callback()
    return
  }
  
  const error = isValidPassword(value)
  if (error) {
    callback(new Error(error))
    return
  }
  
  callback()
}

// 与后端 AuthService.isValidPassword 保持一致的验证逻辑
const isValidPassword = (password) => {
  // 至少6位
  if (!password || password.length < 6) {
    return '密码至少需要6位'
  }
  
  // 包含至少两个数字 (对应后端: .*\\d.*\\d.*)
  if (!/.*\d.*\d.*/.test(password)) {
    return '密码需要包含至少两个数字'
  }
  
  // 必须同时包含大写和小写字母
  const hasUpper = /[A-Z]/.test(password)
  const hasLower = /[a-z]/.test(password)
  
  if (!hasUpper || !hasLower) {
    return '密码必须同时包含大写和小写字母'
  }
  
  return null
}

const validateConfirmPassword = (rule, value, callback) => {
  // 如果输入了新密码，确认密码必填
  if (formData.newPassword && !value) {
    callback(new Error('请再次输入新密码'))
    return
  }
  
  // 如果两次密码不一致
  if (formData.newPassword && value !== formData.newPassword) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  
  callback()
}

const rules = reactive({
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  userProfile: [{message: '请输入个人简介', trigger: 'blur' }],
  newPassword: [{ validator: validateNewPassword, trigger: 'blur' }],
  confirmPassword: [{ validator: validateConfirmPassword, trigger: 'blur' }]
})

const loadUser = async () => {
  const userId = store.getters.userId
  if (!userId) return

  try {
    const res = await axios.get(`/users/${userId}`)
    if (res.data.success) {
      const userData = res.data.data
      // 更新表单数据
      formData.username = userData.username
      formData.realName = userData.realName
      formData.userType = userData.userType
      formData.phone = userData.phone
      formData.userProfile = userData.userProfile
      formData.id = userData.id
      // 保存原始数据
      Object.assign(originalUser, userData)
    } else {
      ElMessage.error("无法获取用户信息")
    }
  } catch (err) {
    ElMessage.error("获取用户信息失败")
  }
}

const verifyOldPassword = async () => {
  try {
    const res = await axios.post(`/users/${formData.id}/verify-password`, {
      oldPassword: formData.oldPassword
    })
    return res.data.success
  } catch (err) {
    return false
  }
}

const hasPasswordChanges = () => {
  return formData.oldPassword || formData.newPassword || formData.confirmPassword
}

const handleSave = async () => {
  // 检查密码修改逻辑
  const isChangingPassword = hasPasswordChanges()
  
  if (isChangingPassword) {
    // 如果填写了任何密码字段，必须三个都填写
    if (!formData.oldPassword) {
      ElMessage.error('请输入旧密码')
      return
    }
    
    if (!formData.newPassword) {
      ElMessage.error('请输入新密码')
      return
    }
    
    if (!formData.confirmPassword) {
      ElMessage.error('请确认新密码')
      return
    }
    
    // 验证新密码强度（与后端保持一致）
    const passwordError = isValidPassword(formData.newPassword)
    if (passwordError) {
      ElMessage.error(passwordError)
      return
    }
    
    // 验证两次新密码是否一致
    if (formData.newPassword !== formData.confirmPassword) {
      ElMessage.error('两次输入的新密码不一致')
      return
    }

    // 验证旧密码是否正确
    const isOldPasswordValid = await verifyOldPassword()
    if (!isOldPasswordValid) {
      ElMessage.error('旧密码不正确')
      return
    }
  }

  // 进行表单验证（手机号等其他字段）
  try {
    await userFormRef.value.validate()
  } catch (error) {
    ElMessage.error('请检查表单填写是否正确')
    return
  }

  // 检查是否有修改
  const hasChanges = formData.phone !== originalUser.phone || 
                     formData.userProfile !== originalUser.userProfile || 
                     formData.newPassword

  if (!hasChanges) {
    ElMessage.info('没有需要保存的修改')
    return
  }

  // 弹窗确认
  try {
    await ElMessageBox.confirm('是否确认修改？', '确认修改', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    })
  } catch {
    return
  }

  // 执行保存
  try {
    const updateData = {
      phone: formData.phone,
      userProfile: formData.userProfile
    }
    if (formData.newPassword) {
      updateData.password = formData.newPassword
    }
    
    const response = await axios.put(`/users/${formData.id}`, updateData)
    if (response.data.success) {
      ElMessage.success('更新成功')
      // 更新 store
      store.dispatch('updateUser', {
        phone: formData.phone,
        userProfile: formData.userProfile
      })
      Object.assign(originalUser, {
        ...originalUser,
        phone: formData.phone,
        userProfile: formData.userProfile
      })
      // 清空密码字段
      formData.oldPassword = ''
      formData.newPassword = ''
      formData.confirmPassword = ''
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('更新失败：' + (error.response?.data?.message || error.message))
  }
}

const handleCancel = () => {
  formData.oldPassword = ''
  formData.newPassword = ''
  formData.confirmPassword = ''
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

h2 {
  margin: 0;
}
</style>
