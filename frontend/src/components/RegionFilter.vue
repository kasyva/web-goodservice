<!-- 地域选择器组件 -->
<template>
  <div class="region-filter">
    <span>{{ label }}</span>

    <el-popover
      :trigger="trigger"
      placement="bottom"
      width="260"
      popper-class="region-popper"
    >
      <!-- 触发器 -->
      <template #reference>
        <span class="reference-wrapper pointer">
          <el-icon>
            <ArrowDown />
          </el-icon>
        </span>
      </template>

      <!-- 这里的 cascader 是关键 -->
      <el-cascader
        :model-value="modelValue"
        :options="options"
        clearable
        placeholder="选择省/市/区"
        style="width: 240px;"
        :teleported="false"
        @update:modelValue="updateValue"
        @clear="handleClear"
      />
    </el-popover>
  </div>
</template>

<script setup>
import { ArrowDown } from "@element-plus/icons-vue";

const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []      // ✅ 避免 null / undefined 带来的问题
  },
  options: {
    type: Array,
    default: () => []
  },
  trigger: { type: String, default: "click" },
  label: { type: String, default: "地域" }
});

const emit = defineEmits(["update:modelValue", "change"]);

const updateValue = (val) => {
  // el-cascader 在清空的时候可能给你 null，这里统一成 []
  const safeVal = val || [];
  emit("update:modelValue", safeVal);
  emit("change", safeVal);
};

// 明确处理「点叉清空」的情况（有些版本 change 不会触发）
const handleClear = () => {
  emit("update:modelValue", []);
  emit("change", []);
};
</script>

<style scoped>
.region-filter {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pointer {
  cursor: pointer;
}

.reference-wrapper {
  display: inline-flex;
  align-items: center;
}
</style>

<style>

</style>
