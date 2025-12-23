
<!--@/components/Layout/SidebarLogin.vue-->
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
    <!-- 用户登录（默认） -->
    <el-menu-item index="1">
      <el-icon><User /></el-icon>
      用户登录
    </el-menu-item>

    <!-- 系统登录 -->
    <el-menu-item index="2">
      <el-icon><Setting /></el-icon>
      系统登录
    </el-menu-item>

  </el-menu>
</template>

<script>
import { User, Setting } from "@element-plus/icons-vue";

export default {
  name: "SidebarFrontDesk",
  components: {
    User,
    Setting,
  },
  props: {
    activeIndex: {
      type: String,
      default: "1",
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
