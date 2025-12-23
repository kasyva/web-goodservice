<template>
  <div class="province-map-wrapper" v-loading="loading">
    <div ref="mapRef" class="map-container"></div>
  </div>
</template>

<script setup>
import {
  ref,
  onMounted,
  onBeforeUnmount,
  watch,
  nextTick,
} from "vue";
import axios from "../axios";
import * as echarts from "echarts";
import { ElMessage } from "element-plus";

const props = defineProps({
  mode: {
    type: String,
    default: 'month', // 'month' | 'year'
  },
});

const mapRef = ref(null);
let chart = null;
const loading = ref(false);
let ro = null;
let resizeTimer = null;
let isComponentUnmounted = false;

const now = new Date();

function formatDate(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

function getRange(mode) {
  const y = now.getFullYear();
  if (mode === "year") {
    return { startDate: `${y}-01-01`, endDate: `${y}-12-31` };
  } else {
    const m = now.getMonth();
    const start = new Date(y, m, 1);
    const lastDay = new Date(y, m + 1, 0).getDate();
    const end = new Date(y, m, lastDay);
    return { startDate: formatDate(start), endDate: formatDate(end) };
  }
}

// 省份名标准化，便于匹配坐标
function normalizeProvince(name = "") {
  const map = {
    内蒙古自治区: "内蒙古",
    广西壮族自治区: "广西",
    宁夏回族自治区: "宁夏",
    新疆维吾尔自治区: "新疆",
    西藏自治区: "西藏",
    香港特别行政区: "香港",
    澳门特别行政区: "澳门",
  };
  if (map[name]) return map[name];

  // 去除省、市、自治区、特别行政区等后缀
  let normalized = name
    .replace(/省$|市$|自治区$|特别行政区$/g, "")
    .replace("黑龍江", "黑龙江"); // 容错

  return normalized;
}

// 各省经纬度（大致省会/中心点）
const provinceCoord = {
  北京: [116.4074, 39.9042],
  天津: [117.2, 39.1333],
  上海: [121.4737, 31.2304],
  重庆: [106.5505, 29.5639],
  河北: [114.5025, 38.0455],
  山西: [112.5492, 37.857],
  辽宁: [123.4315, 41.8057],
  吉林: [125.3245, 43.8868],
  黑龙江: [126.6424, 45.7567],
  江苏: [118.7969, 32.0603],
  浙江: [120.1551, 30.2741],
  安徽: [117.2272, 31.8206],
  福建: [119.2965, 26.0745],
  江西: [115.8582, 28.6829],
  山东: [117.0009, 36.6758],
  河南: [113.6254, 34.7466],
  湖北: [114.3054, 30.5931],
  湖南: [112.9388, 28.2278],
  广东: [113.2665, 23.1322],
  广西: [108.3275, 22.815],
  海南: [110.3492, 20.0174],
  四川: [104.0665, 30.5723],
  贵州: [106.7135, 26.5783],
  云南: [102.8332, 24.8797],
  陕西: [108.9398, 34.3416],
  甘肃: [103.8343, 36.0611],
  青海: [101.7782, 36.6171],
  内蒙古: [111.7656, 40.8174],
  宁夏: [106.2782, 38.4664],
  新疆: [87.6168, 43.8256],
  西藏: [91.1322, 29.6604],
  台湾: [121.5091, 25.0443],
  香港: [114.1694, 22.3193],
  澳门: [113.5439, 22.1987],
};

let chinaGeoJSONLoaded = false;

async function registerFrom(url) {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`fetch ${url} failed: ${res.status}`);
  const geoJson = await res.json();
  echarts.registerMap("china", geoJson);
}

async function ensureChinaMapRegistered() {
  if (chinaGeoJSONLoaded) return;

  // 建议：优先用 jsDelivr（一般更稳），阿里云 DataV 做备用
  try {
    await registerFrom(
      "https://cdn.jsdelivr.net/npm/china-map-echarts@1.0.5/map/100000.json"
    );
    chinaGeoJSONLoaded = true;
  } catch (e1) {
    console.warn("jsDelivr 中国地图加载失败，尝试备用源（Aliyun DataV）", e1);
    try {
      await registerFrom(
        "https://geo.datav.aliyun.com/areas_v3/bound/100000_full.json"
      );
      chinaGeoJSONLoaded = true;
    } catch (e2) {
      console.error("备用源加载中国地图也失败", e2);
      ElMessage.error("中国地图加载失败，请检查网络或稍后重试");
      throw e2;
    }
  }
}

async function fetchData() {
  const { startDate, endDate } = getRange(props.mode);
  try {
    const resp = await axios.get("/statistics/province-summary", {
      params: { startDate, endDate },
    });
    if (resp.data && resp.data.success) {
      return resp.data.data || [];
    }
  } catch (e) {
    console.warn("获取省份统计数据失败，将以0值渲染", e);
    ElMessage.warning("后端统计接口不可用，图上将以0值占位");
  }
  return [];
}

function transformData(raw) {
  // 先为所有省份初始化 0 值
  const agg = {};
  Object.keys(provinceCoord).forEach((key) => {
    agg[key] = { req: 0, suc: 0, display: key };
  });

  // 覆盖后端有数据的省份
  raw.forEach((item) => {
    const pName = (item.province || item.PROVINCE || "").trim();
    if (!pName) return;
    const norm = normalizeProvince(pName);
    const req = Number(item.request_count ?? item.REQUEST_COUNT ?? 0);
    const suc = Number(item.success_count ?? item.SUCCESS_COUNT ?? 0);
    if (!agg[norm]) {
      // 若坐标表中没有该名称，跳过
      return;
    }
    agg[norm] = { req, suc, display: pName };
  });

  // 返回完整的省份数据用于地图tooltip和显示
  return { provinceData: agg };
}

function renderChart(data) {
  if (!chart) {
    chart = echarts.init(mapRef.value);
    window.addEventListener("resize", () => chart && chart.resize());
  } else {
    chart.resize();
  }

  // 准备地图数据，为每个省份添加数值
  const mapData = Object.keys(data.provinceData).map((key) => {
    const info = data.provinceData[key];
    // ECharts 地图需要完整的省份名称才能匹配
    const nameMap = {
      内蒙古: "内蒙古自治区",
      广西: "广西壮族自治区",
      宁夏: "宁夏回族自治区",
      新疆: "新疆维吾尔自治区",
      西藏: "西藏自治区",
      香港: "香港特别行政区",
      澳门: "澳门特别行政区",
      台湾: "台湾省",
    };
    let mapName = nameMap[key];
    if (!mapName) {
      if (["北京", "天津", "上海", "重庆"].includes(key)) {
        mapName = key + "市";
      } else {
        mapName = key + "省";
      }
    }

    return {
      name: mapName, // 使用处理过的、能匹配地图的名称
      value: info.req + info.suc, // 总数用于可能的视觉映射
      req: info.req,
      suc: info.suc,
    };
  });

  const values = mapData.map((item) => item.value).filter((v) => !isNaN(v));
  const maxVal = values.length > 0 ? Math.max(...values) : 0;

  const option = {
    tooltip: {
      trigger: "item",
      formatter: (p) => {
        // 当鼠标悬停在地图省份上时，显示该省份的数据
        const provinceName = p.name;
        const normName = normalizeProvince(provinceName);
        const provinceInfo = data.provinceData?.[normName];
        if (provinceInfo) {
          return `${provinceName}<br/>发布需求数：${provinceInfo.req}<br/>成功响应数：${provinceInfo.suc}`;
        }
        // 如果没有找到数据，尝试直接从 p.data 获取
        if (p.data && p.data.req !== undefined) {
          return `${provinceName}<br/>发布需求数：${p.data.req}<br/>成功响应数：${p.data.suc}`;
        }
        return provinceName || "";
      },
    },
    visualMap: {
      min: 0,
      max: maxVal > 0 ? maxVal : 1, // 避免所有省份都为0时，visualMap失效
      left: "left",
      top: "bottom",
      text: ["高", "低"],
      textStyle: {
        fontSize: 12, 
        color: "#333",
      },
      itemWidth: 17, // 色条宽度
      itemHeight: 90, // 色条高度
      calculable: true,
      inRange: {
        color: ["#E8F3FF", "#409EFF", "#005CBF"], // 浅蓝到深蓝
      },
      outOfRange: {
        color: ["#E8F3FF"], // 将范围外的颜色（包括0）也设置为浅蓝色
      },
    },
    series: [
      {
        name: "省份数据",
        type: "map",
        map: "china",
        roam: true,
        zoom: 1.2,
        center: undefined, // 调整地图中心点，例如 [105, 36] 可以移动地图位置
        layoutCenter: ['50%', '63%'], // 或使用 layoutCenter 和 layoutSize 来精确控制
        layoutSize: '100%', // 地图占容器的百分比
        selectedMode: false, // 禁用选中模式
        label: {
          show: true,
          color: "#333",
          fontSize: 11,
          fontWeight: "normal",
        },
        itemStyle: {
          // areaColor 由 visualMap 控制
          borderColor: "#9CC5FF",
        },
        emphasis: {
          label: {
            show: true,
            color: "#333",
            fontSize: 12,
            fontWeight: "bold",
          },
          itemStyle: { areaColor: "#CDE5FF" },
        },
        data: mapData,
      },
    ],
  };

  chart.setOption(option);
}

async function loadAndDraw() {
  loading.value = true;
  try {
    await ensureChinaMapRegistered();
    const raw = await fetchData();
    const data = transformData(raw);
    renderChart(data);
  } finally {
    loading.value = false;
  }
}

watch(() => props.mode, () => {
  loadAndDraw();
});

onMounted(async () => {
  await nextTick();
  if (!mapRef.value) return;
  // 观察容器尺寸，避免因折叠/布局导致初始为0而空白
  try {
    ro = new ResizeObserver(() => {
      // 检查组件是否已卸载
      if (isComponentUnmounted || !mapRef.value) return;
      
      // 防抖：清除之前的定时器
      if (resizeTimer) {
        clearTimeout(resizeTimer);
      }
      
      // 延迟执行 resize，避免频繁触发
      resizeTimer = setTimeout(() => {
        // 再次检查组件是否已卸载
        if (isComponentUnmounted || !mapRef.value) return;
        
        const { clientWidth, clientHeight } = mapRef.value;
        if (clientWidth && clientHeight) {
          if (chart) {
            chart.resize();
          } else {
            loadAndDraw();
          }
        }
      }, 150); // 延迟 150ms
    });
    ro.observe(mapRef.value);
  } catch (e) {
    // Safari 旧版可能不支持，忽略
  }
  await loadAndDraw();
});

onBeforeUnmount(() => {
  // 清理定时器
  if (resizeTimer) {
    clearTimeout(resizeTimer);
    resizeTimer = null;
  }
  
  if (ro) {
    try {
      ro.disconnect(); // 使用 disconnect 彻底清理
      ro = null;
    } catch (e) {
      // 某些浏览器/状态下 disconnect 可能抛错，这里安全忽略
      console.debug("ResizeObserver disconnect failed", e);
    }
  }
  if (chart) {
    chart.dispose();
    chart = null;
  }
});
</script>

<style scoped>
.province-map-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.map-container {
  width: 100%;
  height: 100%;
}
</style>
