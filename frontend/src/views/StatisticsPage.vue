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
          <el-table :data="statisticsData" v-loading="loading">
            <el-table-column prop="month" label="月份" width="120"></el-table-column>
            <el-table-column prop="region" label="地域" width="200"></el-table-column>
            <el-table-column prop="serviceType" label="服务类型" width="150"></el-table-column>
            <el-table-column prop="requestCount" label="发布需求数" width="120"></el-table-column>
            <el-table-column prop="successCount" label="成功响应数" width="120"></el-table-column>
          </el-table>
        </el-tab-pane>
        
        <el-tab-pane label="图表统计" name="chart">
          <div ref="chartRef" style="width: 100%; height: 400px;"></div>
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
    chartInstance = echarts.init(chartRef.value)
  })
}

const handleQuery = async () => {
  loading.value = true
  try {
    const startYearMonth = queryForm.startDate ? queryForm.startDate.toISOString().slice(0, 7) : '';
    const endYearMonth = queryForm.endDate ? queryForm.endDate.toISOString().slice(0, 7) : '';

    const response = await axios.get('/statistics/monthly', {
      params: {
        startDate: startYearMonth + '-01',
        endDate: endYearMonth + '-31' 
      }
    })
    if (response.data.success) {
      statisticsData.value = response.data.data.map(item => ({
        month: item[0],
        requestCount: item[1],
        successCount: item[2]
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
    const option = {
      title: {
        text: '月度服务需求与成功响应统计',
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
        data: statisticsData.value.map(item => item.month),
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
          data: statisticsData.value.map(item => item.requestCount)
        },
        {
          name: '成功响应数',
          type: 'line',
          smooth: true,
          itemStyle: {
            color: '#67C23A'
          },
          data: statisticsData.value.map(item => item.successCount)
        }
      ]
    }
    chartInstance.setOption(option)
  }
}

onMounted(() => {
  loadRegions()
  initChart()
  handleQuery()
})

watch(activeTab, (newVal) => {
  if (newVal === 'chart') {
    nextTick(() => {
      updateChart()
    })
  }
})
</script>

<style scoped>
.statistics {
  padding: 20px;
}

h2 {
  margin: 0;
}
</style>

