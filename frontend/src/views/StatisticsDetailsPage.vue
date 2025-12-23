<template>
  <el-card>
    <div class="details-section">
      <!-- 左侧局部抽屉（挂载在本容器内） -->
      <el-drawer
        class="local-drawer"
        v-model="filterDrawer"
        title="筛选条件"
        direction="ltr"
        size="320px"
        :with-header="true"
        :modal="true"
        :append-to-body="false"
        :teleported="false"
        :lock-scroll="false"
        :close-on-click-modal="true"
      >
        <el-form :model="queryForm" label-width="90px">
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="monthRange"
              type="monthrange"
              start-placeholder="起始年月"
              end-placeholder="结束年月"
              format="YYYY-MM"
              unlink-panels
              clearable
            />
          </el-form-item>
          <el-form-item label="地域">
            <el-cascader
              v-model="queryForm.regionPath"
              :options="regionCascaderOptions"
              placeholder="请选择地域"
              clearable
              :props="{ checkStrictly: true, emitPath: true }"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQueryAndClose"
              >查询</el-button
            >
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-drawer>

      <el-card class="list-card">
        <el-table
          :data="statisticsData"
          v-loading="loading"
          :empty-text="loading ? '加载中...' : '暂无统计数据'"
        >
          <el-table-column prop="timeRange" label="时间范围" width="145" />
          <el-table-column prop="region" label="地域" width="170" />
          <el-table-column prop="serviceType" label="服务类型" width="115" />
          <el-table-column prop="requestCount" label="发布需求" width="80" />
          <el-table-column prop="successCount" label="成功响应" width="80" />
        </el-table>
      </el-card>

      <el-card>
        <div ref="chartRef" class="chart-container"></div>
      </el-card>
    </div>
  </el-card>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted, nextTick, computed, watch } from "vue";
import axios from "../axios";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";

// 默认时间：2025.06 ~ 2025.12
const DEFAULT_START = new Date(2025, 5, 1); // 月份从0开始
const DEFAULT_END = new Date(2025, 11, 1);
// 默认地域：北京市-北京市（选到市）
const DEFAULT_REGION_PATH = ["北京市", "北京市"];

const queryForm = reactive({
  startDate: new Date(DEFAULT_START),
  endDate: new Date(DEFAULT_END),
  regionPath: [...DEFAULT_REGION_PATH], // e.g. ['广东省', '深圳市'] 或 ['广东省']
});

// 将起始/结束年月合并为一个范围选择器的双向绑定
const monthRange = computed({
  get() {
    return [queryForm.startDate, queryForm.endDate];
  },
  set(val) {
    if (Array.isArray(val)) {
      queryForm.startDate = val[0] ?? null;
      queryForm.endDate = val[1] ?? null;
    } else {
      queryForm.startDate = null;
      queryForm.endDate = null;
    }
  },
});

const statisticsData = ref([]);
const loading = ref(false);
const regions = ref([]);
const chartRef = ref(null);
let chartInstance = null;
let initChartTimer = null;
let resizeTimer = null;

// 将 regions 数据转换为级联选择器的格式
const regionCascaderOptions = computed(() => {
  const provMap = {};

  // 按省份分组
  regions.value.forEach((region) => {
    const province = region.province || region.PROVINCE || "";
    const city = region.city || region.CITY || "";
    const regionName = region.regionName || region.REGION_NAME || "";

    if (!province) return;

    if (!provMap[province]) {
      provMap[province] = {};
    }

    if (!provMap[province][city]) {
      provMap[province][city] = new Set();
    }

    if (regionName) {
      provMap[province][city].add(regionName);
    }
  });

  // 构建级联选择器的选项结构
  const opts = [];
  for (const [province, cityObj] of Object.entries(provMap)) {
    const cityArr = [];
    for (const [city, regionSet] of Object.entries(cityObj)) {
      const regionArr = Array.from(regionSet).map((regionName) => ({
        value: regionName,
        label: regionName,
      }));

      cityArr.push({
        value: city,
        label: city,
        children: regionArr,
      });
    }

    opts.push({
      value: province,
      label: province,
      children: cityArr,
    });
  }

  return opts;
});

// 控制筛选抽屉显示
const filterDrawer = ref(false);
const handleQueryAndClose = async () => {
  await handleQuery();
  filterDrawer.value = false;
};

const loadRegions = async () => {
  try {
    const response = await axios.get("/regions");
    if (response.data.success) {
      regions.value = response.data.data;
    }
  } catch (error) {
    console.error("加载地域失败", error);
  }
};

// 从选择的地域路径中提取省份、城市、地区
const getRegionParams = () => {
  if (!queryForm.regionPath || queryForm.regionPath.length === 0) {
    return { province: null, city: null, region: null };
  }

  const [province, city, region] = queryForm.regionPath;
  return { province, city, region };
};

const initChart = () => {
  // 防抖：清除之前的定时器
  if (initChartTimer) {
    clearTimeout(initChartTimer);
  }

  nextTick(() => {
    if (!chartRef.value) return;

    // 使用定时器延迟执行，避免频繁触发 ResizeObserver
    initChartTimer = setTimeout(() => {
      const { clientWidth, clientHeight } = chartRef.value;
      
      // 如果容器还没有尺寸，等待下一次循环
      if (!clientWidth || !clientHeight) {
        // 不再递归调用，而是等待下一次 nextTick
        nextTick(() => {
          if (chartRef.value && chartRef.value.clientWidth && chartRef.value.clientHeight) {
            initChart();
          }
        });
        return;
      }

      if (!chartInstance) {
        chartInstance = echarts.init(chartRef.value);
        // 监听窗口大小变化，进行防抖 resize
        window.addEventListener("resize", () => {
          if (resizeTimer) clearTimeout(resizeTimer);
          resizeTimer = setTimeout(() => {
            if (chartInstance) chartInstance.resize();
          }, 300);
        });
      } else {
        chartInstance.resize();
      }

      updateChart();
    }, 200); // 增加延迟时间到 200ms，进一步降低触发频率
  });
};

const handleQuery = async () => {
  loading.value = true;
  try {
    if (!queryForm.startDate || !queryForm.endDate) {
      ElMessage.warning("请选择统计年月范围");
      return;
    }

    // 使用本地时间组装年月，避免 toISOString 引起的时区导致月份偏移
    const formatYM = (d) =>
      `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
    const formatYMdot = (d) =>
      `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, "0")}`;

    // 确保开始 <= 结束（若用户反选则自动交换）
    let start = queryForm.startDate;
    let end = queryForm.endDate;
    if (start && end && start > end) [start, end] = [end, start];

    const startYearMonth = formatYM(start);
    const endYearMonth = formatYM(end);
    const timeRangeLabel = `${formatYMdot(start)}～${formatYMdot(end)}`;

    const [endYear, endMonth] = endYearMonth
      .split("-")
      .map((v) => parseInt(v, 10));
    const lastDayOfMonth = new Date(endYear, endMonth, 0).getDate();

    const params = {
      startDate: startYearMonth + "-01",
      endDate: `${endYearMonth}-${String(lastDayOfMonth).padStart(2, "0")}`,
    };

    // 支持任意级别的地域选择 - 直接传递地域名称
    const regionParams = getRegionParams();
    if (regionParams.province) params.province = regionParams.province;
    if (regionParams.city) params.city = regionParams.city;
    if (regionParams.region) params.region = regionParams.region;

    // 省/市选择时，表格改用聚合接口；否则用按月接口
    let response;
    if (regionParams.province) {
      response = await axios.get("/statistics/aggregate", { params });
    } else {
      response = await axios.get("/statistics/monthly", { params });
    }

    if (response.data.success) {
      const data = response.data.data || [];

      if (regionParams.province) {
        // 聚合结果：按市或按区，与服务类型笛卡尔
        statisticsData.value = data.map((item) => {
          const province =
            item.province || item.PROVINCE || regionParams.province;
          const city = item.city || item.CITY || regionParams.city;
          const regionName =
            item.region_name || item.REGION_NAME || regionParams.region;
          const regionLabel = regionParams.city
            ? [province, city, regionName].filter(Boolean).join("-")
            : [province, city].filter(Boolean).join("-");
          return {
            month: timeRangeLabel, // 图表使用，聚合时即为范围
            timeRange: timeRangeLabel, // 表格显示范围
            region: regionLabel,
            serviceType: item.service_type || item.SERVICE_TYPE,
            requestCount: item.request_count || item.REQUEST_COUNT || 0,
            successCount: item.success_count || item.SUCCESS_COUNT || 0,
          };
        });
      } else {
        // 月度结果：图表保留真实月份，表格显示范围
        statisticsData.value = data.map((item) => ({
          month: item.month_str || item.MONTH_STR || item.month || item.MONTH, // 图表
          timeRange: timeRangeLabel, // 表格
          region:
            item.display_region ||
            item.DISPLAY_REGION ||
            [
              item.province || item.PROVINCE,
              item.city || item.CITY,
              item.region_name || item.REGION_NAME,
            ]
              .filter(Boolean)
              .join("-"),
          serviceType: item.service_type || item.SERVICE_TYPE,
          requestCount: item.request_count || item.REQUEST_COUNT || 0,
          successCount: item.success_count || item.SUCCESS_COUNT || 0,
        }));
      }

      if (statisticsData.value.length === 0) {
        ElMessage.info("该筛选条件下暂无数据");
      }
    } else {
      ElMessage.error(response.data.message);
    }

    updateChart();
  } catch (error) {
    ElMessage.error(
      "查询失败：" + (error.response?.data?.message || error.message)
    );
  } finally {
    loading.value = false;
  }
};

const handleReset = () => {
  queryForm.startDate = new Date(DEFAULT_START);
  queryForm.endDate = new Date(DEFAULT_END);
  queryForm.regionPath = [...DEFAULT_REGION_PATH];
};

const updateChart = () => {
  if (!chartInstance) return;
  const monthMap = new Map();
  statisticsData.value.forEach((item) => {
    if (!monthMap.has(item.month))
      monthMap.set(item.month, { requestCount: 0, successCount: 0 });
    const agg = monthMap.get(item.month);
    agg.requestCount += item.requestCount || 0;
    agg.successCount += item.successCount || 0;
  });

  const months = Array.from(monthMap.keys()).sort();
  const requestSeries = months.map((m) => monthMap.get(m).requestCount);
  const successSeries = months.map((m) => monthMap.get(m).successCount);

  const option = {
    title: {
      text: "需求与成功响应月度趋势",
      left: "center",
      textStyle: { color: "#333", fontSize: 18, fontWeight: "bold" },
    },
    tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
    legend: { data: ["发布需求数", "成功响应数"], bottom: "0%" },
    xAxis: { type: "category", data: months },
    yAxis: { type: "value" },
    series: [
      {
        name: "发布需求数",
        type: "line",
        smooth: true,
        itemStyle: { color: "#409EFF" },
        data: requestSeries,
      },
      {
        name: "成功响应数",
        type: "line",
        smooth: true,
        itemStyle: { color: "#67C23A" },
        data: successSeries,
      },
    ],
  };
  chartInstance.setOption(option);
};

// 监听地域选择变化，抽屉打开时不自动查询
watch(
  () => queryForm.regionPath,
  () => {
    if (filterDrawer.value) return;
  },
  { deep: true }
);

onMounted(() => {
  loadRegions();
  // 进入页面时，按默认选择自动查询
  handleQuery();
  initChart();
});

// 监听路由变化，确保页面切换时图表正确清理和重新初始化
watch(() => chartRef.value, (newVal, oldVal) => {
  if (newVal && !oldVal) {
    // 图表容器重新可用时，重新初始化
    nextTick(() => {
      initChart();
    });
  }
});

onUnmounted(() => {
  if (initChartTimer) {
    clearTimeout(initChartTimer);
  }
  if (resizeTimer) {
    clearTimeout(resizeTimer);
  }
  if (chartInstance) {
    chartInstance.dispose();
    chartInstance = null;
  }
});
</script>

<style scoped>
.chart-container {
  width: 100%;
  height: 420px;
}

.chart-empty {
  height: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.details-section {
  position: relative;
}

.filter-toolbar {
  margin-bottom: 12px;
}

/* 将抽屉限制在 details-section 内部左侧 */
.local-drawer :deep(.el-drawer) {
  position: absolute !important;
  left: 0;
  top: 0;
  height: 100%;
  z-index: 2000;
}

/* 防止抽屉撑开页面滚动条 */
.local-drawer :deep(.el-drawer__body) {
  overflow: auto;
}

.title-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  justify-content: space-between;
  width: 100%;
}

.filter-trigger {
  color: #409eff;
  font-size: 16px;
  cursor: pointer;
}

.filter-trigger:hover {
  color: #337ecc; /* hover 更深 */
}

/* 让"列表"卡片靠左且按内容宽度收缩，不铺满整行 */
.list-card {
  display: inline-block; /* 让卡片宽度随内容收缩，默认靠左 */
  margin-top: 10px;
}

/* 让表格按列宽自适应其内容宽度（而不是占满卡片） */
.list-card :deep(.el-table) {
  width: auto;
}
</style>
