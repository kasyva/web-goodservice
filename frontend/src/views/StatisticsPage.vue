<template>
  <div class="statistics">
    <el-card>
      <template #header>
        <h2>统计分析</h2>
      </template>
      
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="起始年月">
          <el-date-picker v-model="queryForm.startDate" type="month" format="YYYY-MM"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束年月">
          <el-date-picker v-model="queryForm.endDate" type="month" format="YYYY-MM"></el-date-picker>
        </el-form-item>
        <el-form-item label="地域">
          <el-select v-model="queryForm.region" placeholder="请选择地域">
            <el-option label="全部" value=""></el-option>
            <el-option v-for="region in regions" :key="region.id" :label="region.regionName" :value="region.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="列表统计" name="table">
          <el-table :data="statisticsData" v-loading="loading" :empty-text="loading ? '加载中...' : '暂无统计数据'">
            <el-table-column prop="month" label="月份" width="120"></el-table-column>
            <el-table-column prop="region" label="地域" width="200"></el-table-column>
            <el-table-column prop="serviceType" label="服务类型" width="150"></el-table-column>
            <el-table-column prop="requestCount" label="发布需求数" width="120"></el-table-column>
            <el-table-column prop="successCount" label="成功响应数" width="120"></el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="图表统计" name="chart">
          <div ref="chartRef" class="chart-container"></div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick, watch } from 'vue'
import axios from '../axios'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

const queryForm = reactive({
  startDate: new Date(new Date().setMonth(new Date().getMonth() - 6)),
  endDate: new Date(),
  region: ''
})
const statisticsData = ref([])
const loading = ref(false)
const regions = ref([])
const activeTab = ref('table')
const chartRef = ref(null)
let chartInstance = null

const loadRegions = async () => {
  try {
    const response = await axios.get('/regions')
    if (response.data.success) {
      regions.value = response.data.data
    }
  } catch (error) {
    console.error('加载地域失败', error)
  }
}

const initChart = () => {
  nextTick(() => {
    if (!chartRef.value) return

    const { clientWidth, clientHeight } = chartRef.value
    if (!clientWidth || !clientHeight) {
      // 容器尚未可见，稍后再尝试
      setTimeout(() => initChart(), 100)
      return
    }

    if (!chartInstance) {
      chartInstance = echarts.init(chartRef.value)
    } else {
      chartInstance.resize()
    }

    updateChart()
  })
}

const handleQuery = async () => {
  loading.value = true
  try {
    const startYearMonth = queryForm.startDate ? queryForm.startDate.toISOString().slice(0, 7) : '';
    const endYearMonth = queryForm.endDate ? queryForm.endDate.toISOString().slice(0, 7) : '';

    // 计算当月最后一天，避免 2 月、11 月等出现非法的 31 号
    const [endYear, endMonth] = endYearMonth.split('-').map(v => parseInt(v, 10))
    const lastDayOfMonth = new Date(endYear, endMonth, 0).getDate()

    const params = {
      startDate: startYearMonth + '-01',
      endDate: `${endYearMonth}-${String(lastDayOfMonth).padStart(2, '0')}`
    }
    if (queryForm.region) {
      params.regionId = queryForm.region
    }

    const response = await axios.get('/statistics/monthly', { params })
    if (response.data.success) {
      statisticsData.value = (response.data.data || []).map(item => ({
        // 兼容 H2 / MyBatis 返回的大写字段名
        month: item.month_str || item.MONTH_STR || item.month || item.MONTH,
        region: item.region_name || item.REGION_NAME,
        serviceType: item.service_type || item.SERVICE_TYPE,
        requestCount: item.request_count || item.REQUEST_COUNT || 0,
        successCount: item.success_count || item.SUCCESS_COUNT || 0
      }))
    } else {
      ElMessage.error(response.data.message)
    }
    
    if (activeTab.value === 'chart') {
      updateChart()
    }
  } catch (error) {
    ElMessage.error('查询失败：' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  queryForm.startDate = new Date(new Date().setMonth(new Date().getMonth() - 6))
  queryForm.endDate = new Date()
  queryForm.region = ''
}

const updateChart = () => {
  if (chartInstance) {
    // 按月份汇总发布需求数和成功响应数
    const monthMap = new Map()
    statisticsData.value.forEach(item => {
      if (!monthMap.has(item.month)) {
        monthMap.set(item.month, { requestCount: 0, successCount: 0 })
      }
      const agg = monthMap.get(item.month)
      agg.requestCount += item.requestCount || 0
      agg.successCount += item.successCount || 0
    })

    const months = Array.from(monthMap.keys()).sort()
    const requestSeries = months.map(m => monthMap.get(m).requestCount)
    const successSeries = months.map(m => monthMap.get(m).successCount)

    const option = {
      title: {
        text: '需求与成功响应月度趋势',
        left: 'center',
        textStyle: {
          color: '#333',
          fontSize: 18,
          fontWeight: 'bold'
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function (params) {
          let res = params[0].name + '<br/>';
          params.forEach(item => {
            res += `<span style="display:inline-block;margin-right:4px;border-radius:10px;width:10px;height:10px;background-color:${item.color};"></span>` +
                   `${item.seriesName}: ${item.value}<br/>`;
          });
          return res;
        }
      },
      legend: {
        data: ['发布需求数', '成功响应数'],
        bottom: '0%',
        textStyle: {
          color: '#666'
        }
      },
      xAxis: {
        type: 'category',
        data: months,
        axisLabel: {
          color: '#666'
        },
        axisLine: {
          lineStyle: {
            color: '#ddd'
          }
        }
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          color: '#666'
        },
        axisLine: {
          lineStyle: {
            color: '#ddd'
          }
        },
        splitLine: {
          lineStyle: {
            type: 'dashed'
          }
        }
      },
      series: [
        {
          name: '发布需求数',
          type: 'line',
          smooth: true,
          itemStyle: {
            color: '#409EFF'
          },
          data: requestSeries
        },
        {
          name: '成功响应数',
          type: 'line',
          smooth: true,
          itemStyle: {
            color: '#67C23A'
          },
          data: successSeries
        }
      ]
    }
    chartInstance.setOption(option)
  }
}

onMounted(() => {
  loadRegions()
  handleQuery()
})

watch(activeTab, (newVal) => {
  if (newVal === 'chart') {
    nextTick(() => {
      initChart()
    })
  }
})
</script>

<style scoped>
.statistics {
  padding: 24px;
  background-color: #f5f7fa;
}

h2 {
  margin: 0;
}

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
</style>

