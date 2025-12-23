<template>
  <div ref="pieChartContainer" class="pie-chart-container"></div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import * as echarts from 'echarts';
import axios from '../axios';

const props = defineProps({
  mode: {
    type: String,
    required: true,
    validator: (value) => ['month', 'year'].includes(value),
  },
});

const pieChartContainer = ref(null);
let pieChart = null;

const getChartData = async (mode) => {
  const now = new Date();
  const currentYear = now.getFullYear();
  let startDate, endDate;

  if (mode === 'month') {
    const currentMonth = String(now.getMonth() + 1).padStart(2, '0');
    const lastDayOfMonth = new Date(currentYear, now.getMonth() + 1, 0).getDate();
    startDate = `${currentYear}-${currentMonth}-01`;
    endDate = `${currentYear}-${currentMonth}-${String(lastDayOfMonth).padStart(2, '0')}`;
  } else {
    startDate = `${currentYear}-01-01`;
    endDate = `${currentYear}-12-31`;
  }

  try {
    const response = await axios.get('/statistics/service-type-summary', {
      params: { startDate, endDate },
    });
    if (response.data.success) {
      const data = response.data.data;
      const serviceTypes = data.map(item => item.SERVICE_TYPE);
      return {
        serviceTypes,
        requests: data.map(item => ({ value: item.REQUEST_COUNT, name: item.SERVICE_TYPE })),
        responses: data.map(item => ({ value: item.SUCCESS_COUNT, name: item.SERVICE_TYPE })),
      };
    }
  } catch (error) {
    console.error('Failed to fetch service type summary:', error);
  }
  return { serviceTypes: [], requests: [], responses: [] };
};

const initChart = () => {
  if (pieChartContainer.value) {
    pieChart = echarts.init(pieChartContainer.value);
  }
};

const updateChart = async () => {
  const data = await getChartData(props.mode);

  const option = {
    title: [
      {
        text: '需求数占比',
        left: '50%',
        top: '0%',
        textAlign: 'center',
      },
      {
        text: '成功响应数占比',
        left: '50%',
        top: '50%',
        textAlign: 'center',
      },
    ],
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)',
    },
    legend: {
      data: data.serviceTypes,
      orient: 'vertical',
      left: 'left',
      top: 'middle',
    },
    series: [
      {
        name: '需求数',
        type: 'pie',
        radius: '27%',
        center: ['50%', '25%'],
        data: data.requests,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      },
      {
        name: '成功响应数',
        type: 'pie',
        radius: '27%',
        center: ['50%', '75%'],
        data: data.responses,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',
          },
        },
      },
    ],
  };

  pieChart.setOption(option);
};

onMounted(() => {
  initChart();
  updateChart();
});

watch(() => props.mode, () => {
  updateChart();
});

window.addEventListener('resize', () => {
  if (pieChart) {
    pieChart.resize();
  }
});

</script>

<style scoped>
.pie-chart-container {
  width: 100%;
  height: 100%;
}
</style>