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

<script>
import axios from '../axios'

export default {
  name: 'ProfilePage',
  data() {
    return {
      user: {},
      newPassword: '',
      rules: {
        phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
        userProfile: [{ required: true, message: '请输入个人简介', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadUser()
  },
  methods: {
    loadUser() {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        this.user = JSON.parse(userStr)
      }
    },
    async handleSave() {
      this.$refs.userFormRef.validate(async (valid) => {
        if (valid) {
          try {
            const updateData = {
              phone: this.user.phone,
              userProfile: this.user.userProfile
            }
            if (this.newPassword) {
              updateData.password = this.newPassword
            }
            
            const response = await axios.put(`/users/${this.user.id}`, updateData)
            if (response.data.success) {
              this.$message.success('更新成功')
              localStorage.setItem('user', JSON.stringify(this.user))
            } else {
              this.$message.error(response.data.message)
            }
          } catch (error) {
            this.$message.error('更新失败：' + (error.response?.data?.message || error.message))
          }
        }
      })
    },
    handleCancel() {
      this.newPassword = ''
      this.loadUser()
    }
  }
}
</script>

<style scoped>
.profile {
  padding: 20px;
}

h2 {
  margin: 0;
}
</style>

