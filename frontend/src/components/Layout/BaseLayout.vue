<!--@/components/Layout/BaseLayout.vue-->
<!-- BaseLayout.vue -->
<template>
  <el-container class="card-container">
    <el-container style="flex: 1">
      <!-- 侧边栏 -->
      <el-aside class="aside-bar" width="220px">
        <div class="header-menu">
          <img src="/logoicon.png" style="width: 27px" />
          <img src="/logo.png" alt="Logo" style="width: 80px" />
        </div>

        <div style="margin: 0 12px 0 12px">
          <el-divider border-style="solid" style="margin: 0" />
        </div>

        <component :is="sidebarComponent" v-bind="sidebarProps" />
        <div class="header-logout">
          <!-- 控制登出按钮是否显示 -->
          <el-button v-if="showLogoutButton" type="text" @click="logout">
              <el-icon :size="25" color="#fff">
                <Back />
              </el-icon>
              <span class="logout-font">登出</span>
            </el-button>
        </div>
      </el-aside>

      <!-- 主体 -->
      <el-main class="main-part">
        <slot />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { useRouter } from "vue-router";
import { Back } from "@element-plus/icons-vue";
import { ElMessageBox } from "element-plus";

export default {
  name: "BaseLayout",
  components: { Back },
  props: {
    sidebarComponent: {
      type: [Object, Function, String],
      required: true,
    },
    sidebarProps: {
      type: Object,
      default: () => ({}),
    },
    showLogoutButton: {
      type: Boolean,
      default: true, // 默认显示登出按钮
    },
  },
  setup() {
    const router = useRouter();
    const logout = () => {
      ElMessageBox.confirm("确定要退出登录吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          router.push("/login");
        })
        .catch(() => {
          // 取消无操作
        });
    };

    return {
      logout,
      Back,
    };
  },
};
</script>

<style>
.common-layout {
  padding: 30px;
  background: #fcbfbbff;
  height: 100vh;
  box-sizing: border-box; /* 避免 padding 导致溢出 */
}

.card-container {
  height: 100vh;
  background: #ebebebff;
  overflow: hidden; /* 关键：不要让 layout 外层滚动，否则内层 100% 高度难生效 */
}

.header-menu {
  margin: 20px 0 17px 25px;
  display: flex;
  align-items: center;
  justify-content: left;
  gap: 8px;
}

.header-logout {
  margin: 14px 0 10px 5px;
  display: flex;
  align-content: center;
  justify-content: right;
  gap: 8px;
}

.logout-font {
  font-size: 17px;
  color: #fff6f8;
  margin-right: 10px;
}

.aside-bar {
  background: #a8636f;
}

.main-part {
  background: #fff6f8;
  --el-main-padding: 0 !important;
  padding: 0 !important;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden; /* 关键：让内部页面自己滚动，避免外层撑高 */
}
</style>