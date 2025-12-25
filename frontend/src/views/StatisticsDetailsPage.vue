<template>
  <div class="statistics-details">
    <el-card>
      <!-- 筛选条件区域 -->
      <el-card class="filter-card" shadow="never">
        <el-form :model="queryForm" label-width="90px" :inline="true">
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
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="main-content-area">
        <div class="table-section">
          <el-table
            :data="statisticsData"
            v-loading="loading"
            :empty-text="loading ? '加载中...' : '暂无统计数据'"
            height="480px"
          >
            <el-table-column prop="timeRange" label="时间范围" width="145" />
            <el-table-column prop="region" label="地域" width="170" />
            <el-table-column prop="serviceType" label="服务类型" width="115" />
            <el-table-column prop="requestCount" label="发布需求" width="80" />
            <el-table-column prop="successCount" label="成功响应" width="80" />
          </el-table>
        </div>

        <div class="chart-section">
          <div ref="chartRef" class="chart-container"></div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import {
  reactive,
  ref,
  onMounted,
  onUnmounted,
  nextTick,
  computed,
  watch,
} from "vue";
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

const statisticsData = ref([]); // 表格数据
const chartData = ref([]); // 专供图表使用的月度数据
const loading = ref(false);
const regions = ref([]);
const chartRef = ref(null);
let chartInstance = null;
let initChartTimer = null;
let resizeTimer = null;

// 工具函数：统一月字符串格式为“YYYY-MM”
const normalizeMonth = (mStr) => {
  if (!mStr) return "";
  // 先把分隔符统一换成 -
  const replaced = mStr.replace(/[./]/g, "-");
  // 若格式已是 YYYY-MM 直接返回
  if (/^\d{4}-\d{2}$/.test(replaced)) return replaced;
  // 若是 YYYY-M ，补零
  if (/^\d{4}-\d{1}$/.test(replaced)) {
    const [y, m] = replaced.split("-");
    return `${y}-${m.padStart(2, "0")}`;
  }
  return replaced; // 兜底返回
};

// 生成开始到结束（含）所有月份“YYYY-MM”列表
const genMonthRange = (startDate, endDate) => {
  if (!startDate || !endDate) return [];
  const result = [];
  const cur = new Date(startDate.getFullYear(), startDate.getMonth(), 1);
  const end = new Date(endDate.getFullYear(), endDate.getMonth(), 1);
  while (cur <= end) {
    result.push(
      `${cur.getFullYear()}-${String(cur.getMonth() + 1).padStart(2, "0")}`
    );
    cur.setMonth(cur.getMonth() + 1);
  }
  return result;
};

// 将 regions 数据转换为级联选择器的格式
const regionCascaderOptions = computed(() => {
  const provMap = {};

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

const getRegionParams = () => {
  if (!queryForm.regionPath || queryForm.regionPath.length === 0) {
    return { province: null, city: null, region: null };
  }

  const [province, city, region] = queryForm.regionPath;
  return { province, city, region };
};

const initChart = () => {
  if (initChartTimer) clearTimeout(initChartTimer);

  nextTick(() => {
    if (!chartRef.value) return;

    initChartTimer = setTimeout(() => {
      const { clientWidth, clientHeight } = chartRef.value;
      if (!clientWidth || !clientHeight) {
        nextTick(() => {
          if (chartRef.value?.clientWidth && chartRef.value?.clientHeight)
            initChart();
        });
        return;
      }
      if (!chartInstance) {
        chartInstance = echarts.init(chartRef.value);
        window.addEventListener("resize", () => {
          if (resizeTimer) clearTimeout(resizeTimer);
          resizeTimer = setTimeout(() => chartInstance?.resize(), 300);
        });
      } else {
        chartInstance.resize();
      }
      updateChart();
    }, 200);
  });
};

const handleQuery = async () => {
  loading.value = true;
  try {
    if (!queryForm.startDate || !queryForm.endDate) {
      ElMessage.warning("请选择统计年月范围");
      return;
    }

    const formatYM = (d) =>
      `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
    const formatYMdot = (d) =>
      `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, "0")}`;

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
      startDate: `${startYearMonth}-01`,
      endDate: `${endYearMonth}-${String(lastDayOfMonth).padStart(2, "0")}`,
    };

    const regionParams = getRegionParams();
    if (regionParams.province) params.province = regionParams.province;
    if (regionParams.city) params.city = regionParams.city;
    if (regionParams.region) params.region = regionParams.region;

    let tableResponse;
    let chartResponse;

    if (regionParams.province) {
      [tableResponse, chartResponse] = await Promise.all([
        axios.get("/statistics/aggregate", { params }),
        axios.get("/statistics/monthly", { params }),
      ]);
    } else {
      chartResponse = tableResponse = await axios.get("/statistics/monthly", {
        params,
      });
    }

    /* 表格数据 */
    if (tableResponse.data.success) {
      const data = tableResponse.data.data || [];
      if (regionParams.province) {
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
            month: timeRangeLabel,
            timeRange: timeRangeLabel,
            region: regionLabel,
            serviceType: item.service_type || item.SERVICE_TYPE,
            requestCount: item.request_count || item.REQUEST_COUNT || 0,
            successCount: item.success_count || item.SUCCESS_COUNT || 0,
          };
        });
      } else {
        statisticsData.value = data.map((item) => ({
          month: normalizeMonth(
            item.month_str || item.MONTH_STR || item.month || item.MONTH
          ),
          timeRange: timeRangeLabel,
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
    }

    /* 图表数据 */
    if (chartResponse?.data?.success) {
      chartData.value = (chartResponse.data.data || []).map((item) => ({
        month: normalizeMonth(
          item.month_str || item.MONTH_STR || item.month || item.MONTH
        ),
        requestCount: item.request_count || item.REQUEST_COUNT || 0,
        successCount: item.success_count || item.SUCCESS_COUNT || 0,
      }));
    } else {
      chartData.value = [];
    }

    updateChart();
  } catch (e) {
    ElMessage.error("查询失败：" + (e.response?.data?.message || e.message));
  } finally {
    loading.value = false;
  }
};

const handleReset = () => {
  queryForm.startDate = new Date(DEFAULT_START);
  queryForm.endDate = new Date(DEFAULT_END);
  queryForm.regionPath = [...DEFAULT_REGION_PATH];
  handleQuery();
};

const updateChart = () => {
  if (!chartInstance) return;

  /* 将数据聚合到 Map */
  const monthMap = new Map();
  chartData.value.forEach((item) => {
    if (!monthMap.has(item.month)) {
      monthMap.set(item.month, { requestCount: 0, successCount: 0 });
    }
    const agg = monthMap.get(item.month);
    agg.requestCount += item.requestCount;
    agg.successCount += item.successCount;
  });

  /* 构造完整月份列表（无数据补 0） */
  const fullMonths = genMonthRange(queryForm.startDate, queryForm.endDate);
  const requestSeries = fullMonths.map(
    (m) => monthMap.get(m)?.requestCount || 0
  );
  const successSeries = fullMonths.map(
    (m) => monthMap.get(m)?.successCount || 0
  );

  chartInstance.setOption({
    title: {
      text: "需求与成功响应月度趋势",
      left: "center",
      textStyle: { color: "#333", fontSize: 16, fontWeight: "bold" },
    },
    tooltip: { trigger: "axis" },
    legend: { data: ["发布需求数", "成功响应数"], bottom: "0%" },
    xAxis: { type: "category", data: fullMonths },
    yAxis: { type: "value" },
    series: [
      {
        name: "发布需求数",
        type: "line",
        smooth: true,
        data: requestSeries,
        itemStyle: { color: "#409EFF" },
      },
      {
        name: "成功响应数",
        type: "line",
        smooth: true,
        data: successSeries,
        itemStyle: { color: "#67C23A" },
      },
    ],
  });
};

watch(
  () => queryForm.regionPath,
  () => {},
  { deep: true }
);

onMounted(() => {
  loadRegions();
  handleQuery();
  initChart();
});

watch(
  () => chartRef.value,
  (n, o) => {
    if (n && !o) nextTick(() => initChart());
  }
);

onUnmounted(() => {
  if (initChartTimer) clearTimeout(initChartTimer);
  if (resizeTimer) clearTimeout(resizeTimer);
  if (chartInstance) chartInstance.dispose();
});
</script>

<style scoped>
.statistics-details {
  height: 100%;
}

.filter-card {
  margin-bottom: 16px;
  background-color: #f8f9fa;
  border: 1px solid #ebeef5;
}

:deep(.el-form--inline .el-form-item) {
  margin-right: 20px;
  margin-bottom: 0;
}

.main-content-area {
  display: flex;
  gap: 16px;
  margin: 30px 40px 20px 30px;
}

.table-section {
  flex: 0 0 auto;
}

.chart-section {
  flex: 1 1 auto;
  min-width: 0;
}

.chart-container {
  width: 100%;
  height: 380px;
  margin-top: 40px;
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

.title-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
</style>
