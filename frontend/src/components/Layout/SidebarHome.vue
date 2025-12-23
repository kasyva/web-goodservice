<template>
  <el-menu
    :default-active="activeIndex"
    class="custom-menu"
    background-color="#a8636f"
    text-color="#fff"
    active-text-color="#ffe3de"
    :router="false"
    @select="handleSelect"
  >
    <!-- 全部需要（默认） -->
    <el-menu-item index="all-requests" v-if="loginType === 'system'">
      <el-icon><Document /></el-icon>
      全部需要
    </el-menu-item>

    <!-- 全部服务 -->
    <el-menu-item index="all-services" v-if="loginType === 'system'">
      <el-icon><Document /></el-icon>
      全部服务
    </el-menu-item>

    <!-- 全部用户-->
    <el-menu-item index="all-users" v-if="loginType === 'system'">
      <el-icon><User /></el-icon>
      全部用户
    </el-menu-item>

    <!-- 我需要 -->
    <el-menu-item index="my-requests" v-if="loginType === 'user'">
      <el-icon><List /></el-icon>
      我需要
    </el-menu-item>

    <!-- 我服务 -->
    <el-menu-item index="my-services" v-if="loginType === 'user'">
      <el-icon><UserFilled /></el-icon>
      我服务
    </el-menu-item>

    <!-- 统计分析 -->
    <el-sub-menu index="statistics-summary" v-if="loginType === 'system'">
      <template #title>
        <el-icon style="margin-right: 10px;"><PieChart /></el-icon>
        统计分析
      </template>

      <el-menu-item index="statistics-summary">
        <el-icon><TrendCharts /></el-icon>
        概要
      </el-menu-item>
      <el-menu-item index="statistics-details">
        <el-icon><Histogram /></el-icon>
        详情
      </el-menu-item>
    </el-sub-menu>

    <!-- 个人信息 -->
    <el-menu-item index="profile">
      <el-icon><User /></el-icon>
      个人信息
    </el-menu-item>
  </el-menu>
</template>

<script>
import {
  Document,
  List,
  UserFilled,
  PieChart,
  User,
  TrendCharts,
  Histogram
} from "@element-plus/icons-vue";

export default {
  name: "SidebarHome",
  components: {
    Document,
    List,
    UserFilled,
    PieChart,
    User,
    TrendCharts,
    Histogram
  },
  props: {
    activeIndex: {
      type: String,
      default: "all-requests",
    },
    loginType: {
      type: String,
      default: "user",
    },
  },
  emits: ["select"],
  methods: {
    handleSelect(index) {
      this.$emit("select", index);
    },
  },
};
</script>

<style scoped>
.custom-menu {
  overflow: hidden;
  border: none;
}

/* 菜单项样式 */
.el-menu-item {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 14px;
  transition: 0.3s;
}

/* 选中项 */
.el-menu-item.is-active {
  background-color: #9e5a66 !important; /* 选中时的背景颜色 */
}
</style>