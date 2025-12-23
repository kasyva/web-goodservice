<template>
  <BaseLayout :sidebarComponent="SidebarHome" :sidebarProps="sidebarProps">
    <!-- 根据左侧菜单切换不同页面 -->
    <component :is="currentView" :key="activeTab" class="content-view"/>
  </BaseLayout>
</template>

<script setup>
import {ref, computed} from "vue";
import {useRouter} from "vue-router";

import BaseLayout from "@/components/Layout/BaseLayout.vue";
import SidebarHome from "@/components/Layout/SidebarHome.vue";

import MyRequestsPage from "@/views/MyRequestsPage.vue";
import MyServicesPage from "@/views/MyServicesPage.vue";
import AllRequestsPage from "@/views/AllRequestsPage.vue";
import AllServicesPage from "@/views/AllServicesPage.vue";
import AllUsersPage from "@/views/AllUsersPage.vue";
import StatisticsSummaryPage from "@/views/StatisticsSummaryPage.vue";
import StatisticsDetailsPage from "@/views/StatisticsDetailsPage.vue";
import ProfilePage from "@/views/ProfilePage.vue";

// 登录用户类型信息
const userInfo = JSON.parse(localStorage.getItem("user") || "{}");
const loginType = userInfo.type || "user";

// 左侧菜单状态
const activeTab = ref(loginType === "system" ? "all-requests" : "my-requests");

const sidebarProps = computed(() => ({
  activeIndex: activeTab.value,
  loginType,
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
    case "my-requests":
      return MyRequestsPage;
    case "my-services":
      return MyServicesPage;
    case "statistics-summary":
      return StatisticsSummaryPage;
    case "statistics-details":
      return StatisticsDetailsPage;
    case "profile":
      return ProfilePage;
    case "all-users":
      return AllUsersPage;
    case "all-services":
      return AllServicesPage;
    default:
      return AllRequestsPage;
  }
});


const router = useRouter();
</script>

<style scoped>
.content-view {
  flex: 1;
  padding: 20px;
}
</style>
