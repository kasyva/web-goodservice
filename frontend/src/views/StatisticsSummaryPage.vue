<template>
  <div class="statistics-summary">
    <el-card class="full-height-card">
      <el-row :gutter="0">
        <el-col
          :xs="24"
          :sm="12"
          :md="6"
          style="text-align: center; padding: 12px 0"
        >
          <el-statistic
            style="text-align: center"
            title="本月发布需求数"
            :value="currentMonthRequests"
          >
            <template #prefix>
              <el-icon style="margin-right: 6px; color: #409eff">
                <List />
              </el-icon>
            </template>
          </el-statistic>
        </el-col>

        <el-col
          :xs="24"
          :sm="12"
          :md="6"
          style="
            text-align: center;
            padding: 12px 0;
            border-left: 1px dashed var(--el-border-color);
          "
        >
          <el-statistic title="本月成功响应数" :value="currentMonthResponses">
            <template #prefix>
              <el-icon style="margin-right: 6px; color: #67c23a">
                <CircleCheckFilled />
              </el-icon>
            </template>
          </el-statistic>
        </el-col>

        <el-col
          :xs="24"
          :sm="12"
          :md="6"
          style="
            text-align: center;
            padding: 12px 0;
            border-left: 1px dashed var(--el-border-color);
          "
        >
          <el-statistic title="本年发布需求数" :value="currentYearRequests">
            <template #prefix>
              <el-icon style="margin-right: 6px; color: #e6a23c">
                <Calendar />
              </el-icon>
            </template>
          </el-statistic>
        </el-col>

        <el-col
          :xs="24"
          :sm="12"
          :md="6"
          style="
            text-align: center;
            padding: 12px 0;
            border-left: 1px dashed var(--el-border-color);
          "
        >
          <el-statistic title="本年成功响应数" :value="currentYearResponses">
            <template #prefix>
              <el-icon style="margin-right: 6px; color: #e6a23c">
                <Histogram />
              </el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>

      <el-divider border-style="double" class="divider"/>

      <!-- 省份地图卡片 -->
      <div class="map-card-header">
        <el-switch
          v-model="isYearMode"
          size="large"
          inline-prompt
          style="--el-switch-on-color: #bea5a9; --el-switch-off-color: #a86370"
          active-text="本年"
          inactive-text="本月"
        />
      </div>
      <div class="charts-container">
        <div class="map-container">
          <ChinaProvinceMap :mode="mapMode" />
        </div>
        <div class="pie-charts-container">
          <ServiceTypePieCharts :mode="mapMode" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import axios from "../axios";
import ChinaProvinceMap from "../components/ChinaProvinceMap.vue";
import ServiceTypePieCharts from "../components/ServiceTypePieCharts.vue";
import {
  List,
  CircleCheckFilled,
  Calendar,
  Histogram,
} from "@element-plus/icons-vue";

const currentMonthRequests = ref(0);
const currentMonthResponses = ref(0);
const currentYearRequests = ref(0);
const currentYearResponses = ref(0);

const isYearMode = ref(false);
const mapMode = computed(() => (isYearMode.value ? 'year' : 'month'));

const calculateCurrentStats = async () => {
  try {
    const now = new Date();
    const currentYear = now.getFullYear();
    const currentMonth = String(now.getMonth() + 1).padStart(2, "0");
    const currentYearMonth = `${currentYear}-${currentMonth}`;

    // 计算当月最后一天
    const lastDayOfMonth = new Date(
      currentYear,
      now.getMonth() + 1,
      0
    ).getDate();

    // 查询本月数据
    const monthParams = {
      startDate: `${currentYearMonth}-01`,
      endDate: `${currentYearMonth}-${String(lastDayOfMonth).padStart(2, "0")}`,
    };

    const monthResponse = await axios.get("/statistics/monthly", {
      params: monthParams,
    });
    if (monthResponse.data.success) {
      const monthData = monthResponse.data.data || [];
      currentMonthRequests.value = monthData.reduce(
        (sum, item) => sum + (item.request_count || item.REQUEST_COUNT || 0),
        0
      );
      currentMonthResponses.value = monthData.reduce(
        (sum, item) => sum + (item.success_count || item.SUCCESS_COUNT || 0),
        0
      );
    }

    // 查询本年数据
    const yearParams = {
      startDate: `${currentYear}-01-01`,
      endDate: `${currentYear}-12-31`,
    };

    const yearResponse = await axios.get("/statistics/monthly", {
      params: yearParams,
    });
    if (yearResponse.data.success) {
      const yearData = yearResponse.data.data || [];
      currentYearRequests.value = yearData.reduce(
        (sum, item) => sum + (item.request_count || item.REQUEST_COUNT || 0),
        0
      );
      currentYearResponses.value = yearData.reduce(
        (sum, item) => sum + (item.success_count || item.SUCCESS_COUNT || 0),
        0
      );
    }
  } catch (error) {
    console.error("计算当前统计数据失败", error);
  }
};

onMounted(() => {
  calculateCurrentStats();
});
</script>

<style scoped>
.statistics-summary {
  height: 100%;
}

.full-height-card {
  height: 100%;
}

.full-height-card :deep(.el-card__body) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.divider {
  margin-bottom: 0;
}

.map-card-header {
  display: flex;
  justify-content: flex-start;
  padding: 10px 0;
}

.charts-container {
  display: flex;
  flex: 1 1 auto;
}

.map-container {
  margin-top: 5px;
  flex: 1 1 60%;
}

.pie-charts-container {
  margin-top: 5px;
  flex: 1 1 40%;
}

</style>
