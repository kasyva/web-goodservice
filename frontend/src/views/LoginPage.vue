<template>
  <BaseLayout
    :sidebarComponent="SidebarLogin"
    :sidebarProps="sidebarProps"
    :show-logout-button="false"
  >
    <div class="login-main">
      <div class="login-card">
        <h2>{{ loginType === "user" ? "用户登录" : "系统登录" }}</h2>

        <!-- 只保留一个组件 -->
        <LoginForm :type="loginType" />
      </div>
    </div>
  </BaseLayout>
</template>

<script setup>
import { ref, computed } from "vue";
import BaseLayout from "@/components/Layout/BaseLayout.vue";
import SidebarLogin from "@/components/Layout/SidebarLogin.vue";
import LoginForm from "@/components/LoginForm.vue";

// Sidebar 控制的 tab
const activeTab = ref("1");

const sidebarProps = {
  activeIndex: activeTab.value,
  onSelect: (key) => {
    activeTab.value = key;
  },
};

// 根据 activeTab 计算当前登录类型
const loginType = computed(() =>
    activeTab.value === "1" ? "user" : "system"
);
</script>

<style scoped>
.login-main {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.login-card {
  width: 400px;
  background: white;
  padding: 30px;
  box-shadow: var(--el-box-shadow-light);
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
</style>
