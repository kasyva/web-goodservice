<template>
  <div class="register-box">
    <h2>用户注册</h2>

    <el-form :model="registerForm" :rules="rules" label-width="70px" style="margin-top: 30px;" ref="registerFormRef">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input v-model="registerForm.password" type="password"
                  placeholder="至少6位，包含至少两个数字，不能全大写或全小写"></el-input>
      </el-form-item>

      <el-form-item label="姓名" prop="realName">
        <el-input v-model="registerForm.realName" placeholder="请输入真实姓名"></el-input>
      </el-form-item>

      <el-form-item label="手机号" prop="phone">
        <el-input v-model="registerForm.phone" placeholder="请输入11位手机号"></el-input>
      </el-form-item>

      <el-form-item label="个人简介" prop="userProfile">
        <el-input v-model="registerForm.userProfile" type="textarea" placeholder="请输入个人简介"></el-input>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" style="margin-top: 5px;" @click="handleRegister">注册</el-button>
        <el-button @click="$emit('close')">返回</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import axios from "../axios";
import {ElMessage} from "element-plus";

const emit = defineEmits(["close"]);

const registerFormRef = ref(null);
const registerForm = reactive({
  username: "",
  password: "",
  realName: "",
  phone: "",
  userProfile: ""
});

const validatePhone = (rule, value, callback) => {
  if (!value || value === '') {
    // 手机号为空时，允许通过验证（非必填）
    callback();
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error("请输入正确的11位手机号"));
  } else {
    callback();
  }
};

const rules = reactive({
  username: [{required: true, message: "请输入用户名", trigger: "blur"}],
  password: [{required: true, message: "请输入密码", trigger: "blur"}],
  realName: [{required: true, message: "请输入姓名", trigger: "blur"}],
  phone: [{validator: validatePhone, trigger: "blur"}],
  userProfile: [{message: "请输入个人简介", trigger: "blur"}]
});

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate();
  if (!valid) return;

  const response = await axios.post("/auth/register", registerForm);
  if (response.data.success) {
    ElMessage.success("注册成功");
    // 关闭弹窗
    emit("close");
  } else {
    ElMessage.error(response.data.message);
  }
};
</script>

<style scoped>
.register-box {
  margin: 20px;
}
</style>
