<template>
  <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="60px">
    <el-form-item :label="type === 'user' ? '账号' : '账号'" prop="username">
      <el-input v-model="loginForm.username" :placeholder="usernamePlaceholder"/>
    </el-form-item>

    <el-form-item label="密码" prop="password">
      <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"/>
    </el-form-item>

    <div class="login-btn">
      <el-button type="primary" class="login-btn" style="width: 100px;" @click="handleLogin">
        登录
      </el-button>
    </div>

    <div class="register-btn">
      <el-button v-if="type === 'user'" @click="handleRegister">
        注册
      </el-button>
    </div>
  </el-form>
</template>

<script setup>
import {ref, computed} from "vue";
import {useRouter} from "vue-router";
import { useStore } from 'vuex'
import {ElMessage} from "element-plus";
import axios from "../axios";

const store = useStore()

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
        ? "请输入用户账号"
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
        // 把当前登录类型也一起存进去
        const userData = {
          ...response.data.data, // 后端返回的内容
          type: props.type       // "user" 或 "system"
        }
        store.dispatch('login', userData)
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

const emit = defineEmits(["openRegister"]);

const handleRegister = () => {
  if (props.type === "user") emit("openRegister");
};
</script>

<style scoped>

.login-btn {
  margin-top: 5px;
  display: flex;
  justify-content: center;
}

.register-btn {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
