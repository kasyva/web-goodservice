<template>
  <div class="col-search-wrapper">
    <el-popover
      v-model:visible="visible"
      trigger="manual"
      placement="bottom-start"
      :width="220"
    >
      <!-- 浮层内容：输入框，鼠标离开一点点延时关掉 -->
      <div
        class="col-search-popup-inner"
        @mouseenter="cancelHide"
        @mouseleave="scheduleHide"
        @click.stop
      >
        <el-input
          v-model="innerValue"
          size="small"
          :placeholder="placeholder"
          @input="emitInput"
        />
      </div>

      <!-- 触发器：搜索图标，鼠标移出也会收起 -->
      <template #reference>
        <el-icon
          class="header-search-icon"
          @click.stop="toggleVisible"
          @mouseenter="cancelHide"
          @mouseleave="scheduleHide"
        >
          <Search/>
        </el-icon>
      </template>
    </el-popover>
  </div>
</template>

<script setup>
import { ref, watch, onBeforeUnmount } from "vue";
import { Search } from "@element-plus/icons-vue";

const props = defineProps({
  modelValue: {
    type: String,
    default: ""
  },
  placeholder: {
    type: String,
    default: "搜索"
  }
});

const emit = defineEmits(["update:modelValue", "input"]);

const visible = ref(false);
const innerValue = ref(props.modelValue);
const hideTimer = ref(null);

// 和外部 v-model 同步
watch(
  () => props.modelValue,
  (val) => {
    if (val !== innerValue.value) innerValue.value = val;
  }
);

const toggleVisible = () => {
  // 每次点放大镜，如果已经有值就保持，控制只负责开关
  visible.value = !visible.value;
};

const scheduleHide = () => {
  // 鼠标移出 icon 或浮层时，稍微延迟关掉，避免闪烁
  hideTimer.value && clearTimeout(hideTimer.value);
  hideTimer.value = setTimeout(() => {
    visible.value = false;
  }, 200);
};

const cancelHide = () => {
  // 鼠标又移回来了，取消关闭
  hideTimer.value && clearTimeout(hideTimer.value);
  hideTimer.value = null;
};

const emitInput = () => {
  emit("update:modelValue", innerValue.value);
  emit("input", innerValue.value);
};

onBeforeUnmount(() => {
  hideTimer.value && clearTimeout(hideTimer.value);
});
</script>

<style scoped>
.col-search-wrapper {
  position: relative;
  display: inline-flex;
  align-items: center;
}

.header-search-icon {
  cursor: pointer;
  font-size: 16px;
}

/* 这里只是包一层，真正的定位由 el-popover 处理 */
.col-search-popup-inner {
  padding: 4px 0;
}
</style>
