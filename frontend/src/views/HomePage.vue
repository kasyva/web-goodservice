<template>
  <BaseLayout :sidebarComponent="SidebarHome" :sidebarProps="sidebarProps">
    <!-- 根据左侧菜单切换不同页面 -->
    <component :is="currentView" class="content-view" />
  </BaseLayout>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";

import BaseLayout from "@/components/Layout/BaseLayout.vue";
import SidebarHome from "@/components/Layout/SidebarHome.vue";

import MyRequestsPage from "@/views/MyRequestsPage.vue";
import MyServicesPage from "@/views/MyServicesPage.vue";
import ServiceRequestsPage from "@/views/ServiceRequestsPage.vue";
import StatisticsPage from "@/views/StatisticsPage.vue";
import ProfilePage from "@/views/ProfilePage.vue";

// 左侧菜单状态
const activeTab = ref("service-requests");

// 必须改成 computed，否则 Sidebar 不会渲染！
const sidebarProps = computed(() => ({
  activeIndex: activeTab.value,
  onSelect: (key) => {
    if (key === "logout") {
      localStorage.removeItem("user");
      localStorage.removeItem("token");
      router.push("/login");
      return;
    }
    activeTab.value = key;
  }
}));

// 根据 activeTab 切换页面
const currentView = computed(() => {
  switch (activeTab.value) {
    case "my-requests": return MyRequestsPage;
    case "my-services": return MyServicesPage;
    case "statistics": return StatisticsPage;
    case "profile": return ProfilePage;
    default: return ServiceRequestsPage;
  }
});

// 第一次进入 /home → 自动跳转到 /service-requests
const router = useRouter();
// onMounted(() => {
//   if (router.currentRoute.value.path === "/home") {
//     router.replace("/service-requests");
//   }
// });
</script>

<style scoped>
.content-view {
  flex: 1;
  padding: 20px;
}
</style>
