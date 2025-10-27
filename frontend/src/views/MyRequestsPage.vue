<template>
  <div class="my-requests">
    <el-card>
      <template #header>
        <div class="header-actions">
          <h2>我需要</h2>
          <el-button type="primary" @click="showDialog = true">发布新需求</el-button>
        </div>
      </template>
      
      <el-table :data="requests" v-loading="loading">
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="serviceType" label="服务类型" width="150"></el-table-column>
        <el-table-column prop="regionName" label="地域" width="150"></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">
              {{ scope.row.status === 0 ? '已发布' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleViewResponses(scope.row)">查看响应</el-button>
            <el-button size="small" v-if="scope.row.status === 0" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" v-if="scope.row.status === 0" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发布/编辑对话框 -->
    <el-dialog :title="editingId ? '编辑需求' : '发布需求'" v-model="showDialog" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="服务类型">
          <el-select v-model="form.serviceType" placeholder="请选择服务类型">
            <el-option label="管道维修" value="管道维修"></el-option>
            <el-option label="助老服务" value="助老服务"></el-option>
            <el-option label="保洁服务" value="保洁服务"></el-option>
            <el-option label="就诊服务" value="就诊服务"></el-option>
            <el-option label="营养餐服务" value="营养餐服务"></el-option>
            <el-option label="定期接送服务" value="定期接送服务"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地域">
          <el-select v-model="form.regionId" placeholder="请选择地域">
            <el-option v-for="region in regions" :key="region.id" :label="region.regionName" :value="region.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from '../axios'

export default {
  name: 'MyRequestsPage',
  data() {
    return {
      requests: [],
      loading: false,
      showDialog: false,
      editingId: null,
      regions: [],
      form: {
        serviceType: '',
        regionId: '',
        title: '',
        description: ''
      }
    }
  },
  mounted() {
    this.loadRequests()
    this.loadRegions()
  },
  methods: {
    async loadRequests() {
      this.loading = true
      try {
        const user = JSON.parse(localStorage.getItem('user'))
        const response = await axios.get(`/service-requests/user/${user.id}`)
        if (response.data.success) {
          this.requests = response.data.data
        }
      } catch (error) {
        this.$message.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },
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
    handleViewResponses(row) {
      this.$router.push({ path: '/service-responses', query: { requestId: row.id } })
    },
    handleEdit(row) {
      this.editingId = row.id
      this.form = {
        serviceType: row.serviceType,
        regionId: row.regionId,
        title: row.title,
        description: row.description
      }
      this.showDialog = true
    },
    async handleDelete(row) {
      this.$confirm('确定删除吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const response = await axios.delete(`/service-requests/${row.id}`)
          if (response.data.success) {
            this.$message.success('删除成功')
            this.loadRequests()
          }
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    async handleSubmit() {
      try {
        const user = JSON.parse(localStorage.getItem('user'))
        this.form.userId = user.id
        
        let response
        if (this.editingId) {
          response = await axios.put(`/service-requests/${this.editingId}`, this.form)
        } else {
          response = await axios.post('/service-requests', this.form)
        }
        
        if (response.data.success) {
          this.$message.success(this.editingId ? '更新成功' : '发布成功')
          this.showDialog = false
          this.editingId = null
          this.form = { serviceType: '', regionId: '', title: '', description: '' }
          this.loadRequests()
        }
      } catch (error) {
        this.$message.error('操作失败')
      }
    }
  }
}
</script>

<style scoped>
.my-requests {
  padding: 20px;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

h2 {
  margin: 0;
}
</style>

