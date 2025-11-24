<template>
  <el-menu
      :default-active="activeIndex"
      class="custom-menu"
      background-color="#ffffff"
      text-color="#666"
      active-text-color="#fff"
      :router="false"
      @select="handleSelect"
  >
    <!-- 全部需要（默认） -->
    <el-menu-item index="all-requests" v-if="loginType === 'system'">
      <el-icon>
        <Document/>
      </el-icon>
      <span class="menu-text">全部需要</span>
    </el-menu-item>

    <!-- 全部服务 -->
    <el-menu-item index="all-services" v-if="loginType === 'system'">
      <el-icon>
        <Document/>
      </el-icon>
      <span class="menu-text">全部服务</span>
    </el-menu-item>

    <!-- 全部用户-->
    <el-menu-item index="all-users" v-if="loginType === 'system'">
      <el-icon>
        <User/>
      </el-icon>
      <span class="menu-text">全部用户</span>
    </el-menu-item>

    <!-- 我需要 -->
    <el-menu-item index="my-requests" v-if="loginType === 'user'">
      <el-icon>
        <List/>
      </el-icon>
      <span class="menu-text">我需要</span>
    </el-menu-item>

    <!-- 我服务 -->
    <el-menu-item index="my-services" v-if="loginType === 'user'">
      <el-icon>
        <UserFilled/>
      </el-icon>
      <span class="menu-text">我服务</span>
    </el-menu-item>

    <!-- 统计分析 -->
    <el-menu-item index="statistics" v-if="loginType === 'system'">
      <el-icon>
        <PieChart/>
      </el-icon>
      <span class="menu-text">统计分析</span>
    </el-menu-item>

    <!-- 个人信息 -->
    <el-menu-item index="profile">
      <el-icon>
        <User/>
      </el-icon>
      <span class="menu-text">个人信息</span>
    </el-menu-item>

  </el-menu>
</template>

<script>
import {
  Document,
  List,
  UserFilled,
  PieChart,
  User
} from "@element-plus/icons-vue";

export default {
  name: "SidebarHome",
  components: {
    Document,
    List,
    UserFilled,
    PieChart,
    User
  },
  props: {
    activeIndex: {
      type: String,
      default: "all-requests"
    },
    loginType: {
      type: String,
      default: "user"
    }
  },
  emits: ["select"],
  methods: {
    handleSelect(index) {
      this.$emit("select", index);
    }
  }
};
</script>

<style scoped>
.custom-menu {
  border-radius: 10px;
  overflow: hidden;
  border: none;
  padding: 10px;
}

/* 菜单项样式 */
.el-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  padding: 12px 20px;
  transition: 0.3s;
  border-radius: 30px;
  color: #666;
}

/* 鼠标悬停 */
.el-menu-item:hover {
  background-color: #f5f5f5;
}

/* 激活项样式 */
.el-menu-item.is-active {
  background-color: #409eff;
  color: #fff !important;
}
</style>
