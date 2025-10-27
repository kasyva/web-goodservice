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

<script>
import axios from '../axios'
import * as echarts from 'echarts'

export default {
  name: 'StatisticsPage',
  data() {
    return {
      queryForm: {
        startDate: new Date(new Date().setMonth(new Date().getMonth() - 6)),
        endDate: new Date(),
        region: ''
      },
      statisticsData: [],
      loading: false,
      regions: [],
      activeTab: 'table',
      chartRef: null,
      chartInstance: null
    }
  },
  mounted() {
    this.loadRegions()
    this.initChart()
    this.handleQuery()
  },
  methods: {
    async loadRegions() {
      try {
        const response = await axios.get('/regions')
        if (response.data.success) {
          this.regions = response.data.data
        }
      } catch (error) {
        console.error('加载地域失败', error)
      }
    },
    initChart() {
      this.$nextTick(() => {
        this.chartInstance = echarts.init(this.$refs.chartRef)
      })
    },
    async handleQuery() {
      this.loading = true
      try {
        // 模拟统计数据
        this.statisticsData = [
          { month: '2024-01', region: '北京市-东城区', serviceType: '管道维修', requestCount: 10, successCount: 8 },
          { month: '2024-02', region: '北京市-东城区', serviceType: '管道维修', requestCount: 12, successCount: 10 },
          { month: '2024-03', region: '北京市-东城区', serviceType: '管道维修', requestCount: 15, successCount: 12 }
        ]
        
        if (this.activeTab === 'chart') {
          this.updateChart()
        }
      } catch (error) {
        this.$message.error('查询失败')
      } finally {
        this.loading = false
      }
    },
    handleReset() {
      this.queryForm = {
        startDate: new Date(new Date().setMonth(new Date().getMonth() - 6)),
        endDate: new Date(),
        region: ''
      }
    },
    updateChart() {
      if (this.chartInstance) {
        const option = {
          title: {
            text: '服务需求统计'
          },
          tooltip: {
            trigger: 'axis'
          },
          legend: {
            data: ['发布需求数', '成功响应数']
          },
          xAxis: {
            type: 'category',
            data: this.statisticsData.map(item => item.month)
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '发布需求数',
              type: 'bar',
              data: this.statisticsData.map(item => item.requestCount)
            },
            {
              name: '成功响应数',
              type: 'bar',
              data: this.statisticsData.map(item => item.successCount)
            }
          ]
        }
        this.chartInstance.setOption(option)
      }
    }
  },
  watch: {
    activeTab(newVal) {
      if (newVal === 'chart') {
        this.$nextTick(() => {
          this.updateChart()
        })
      }
    }
  }
}
</script>

<style scoped>
.statistics {
  padding: 20px;
}

h2 {
  margin: 0;
}
</style>

