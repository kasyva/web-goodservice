<template>
  <el-form :model="loginForm" :rules="rules" ref="loginFormRef">
    <el-form-item :label="type === 'user' ? '用户名' : '管理员账号'" prop="username">
      <el-input v-model="loginForm.username" :placeholder="usernamePlaceholder" />
    </el-form-item>

    <el-form-item label="密码" prop="password">
      <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" class="login-btn" @click="handleLogin">
        登录
      </el-button>

      <el-button v-if="type === 'user'" @click="handleRegister">
        注册
      </el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import {ElMessage} from "element-plus";
import axios from "../axios";

// 接收 LoginPage 传入的类型
const props = defineProps({
  type: {
    type: String,
    required: true, // "user" 或 "system"
  },
});

// 表单数据
const loginForm = ref({
  username: "",
  password: "",
  type: props.type, // 登录类型也一起提交
});

const rules = {
  username: [{required: true, message: "请输入账号", trigger: "blur"}],
  password: [{required: true, message: "请输入密码", trigger: "blur"}],
};

const usernamePlaceholder = computed(() =>
    props.type === "user"
        ? "请输入用户名"
        : "请输入管理员账号"
);

const loginFormRef = ref(null);

const router = useRouter();

const handleLogin = async () => {
  loginFormRef.value.validate(async (valid) => {
    if (!valid) return;

    // 自动同步类型
    loginForm.value.type = props.type;

    try {
      const response = await axios.post("/auth/login", loginForm.value);

      if (response.data.success) {
        localStorage.setItem("user", JSON.stringify(response.data.data));
        ElMessage.success("登录成功");
        router.push("/home");
      } else {
        ElMessage.error(response.data.message);
      }
    } catch (error) {
      ElMessage.error(
          "登录失败：" + (error.response?.data?.message || error.message)
      );
    }
  });
};

const handleRegister = () => {
  if (props.type === "user") router.push("/register");
};
</script>

<style scoped>
.login-btn {
  width: 100%;
}
</style>
