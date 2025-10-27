<template>
  <div class="home">
    <h1>欢迎来到好服务平台</h1>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-statistic title="服务需求总数" :value="stats.totalRequests" />
      </el-col>
      <el-col :span="8">
        <el-statistic title="响应总数" :value="stats.totalResponses" />
      </el-col>
      <el-col :span="8">
        <el-statistic title="成功服务数" :value="stats.totalSuccess" />
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'HomePage',
  data() {
    return {
      stats: {
        totalRequests: 0,
        totalResponses: 0,
        totalSuccess: 0
      }
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    async loadStats() {
      // 这里可以调用实际的统计API
      this.stats = {
        totalRequests: 100,
        totalResponses: 50,
        totalSuccess: 30
      }
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
}

h1 {
  text-align: center;
  margin-bottom: 40px;
}

.stats-row {
  margin-top: 40px;
}
</style>

