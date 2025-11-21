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

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from '../axios'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const requests = ref([])
const loading = ref(false)
const showDialog = ref(false)
const editingId = ref(null)
const regions = ref([])
const form = reactive({
  serviceType: '',
  regionId: '',
  title: '',
  description: ''
})

const loadRequests = async () => {
  loading.value = true
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    const response = await axios.get(`/service-requests/user/${user.id}`)
    if (response.data.success) {
      requests.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('加载失败：' + error.message)
  } finally {
    loading.value = false
  }
}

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

const handleViewResponses = (row) => {
  router.push({ path: '/service-responses', query: { requestId: row.id } })
}

const handleEdit = (row) => {
  editingId.value = row.id
  form.serviceType = row.serviceType
  form.regionId = row.regionId
  form.title = row.title
  form.description = row.description
  showDialog.value = true
}

const handleDelete = async (row) => {
  ElMessageBox.confirm('确定删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/service-requests/${row.id}`)
      if (response.data.success) {
        ElMessage.success('删除成功')
        loadRequests()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    form.userId = user.id
    
    let response
    if (editingId.value) {
      response = await axios.put(`/service-requests/${editingId.value}`, form)
    } else {
      response = await axios.post('/service-requests', form)
    }
    
    if (response.data.success) {
      ElMessage.success(editingId.value ? '更新成功' : '发布成功')
      showDialog.value = false
      editingId.value = null
      form.serviceType = ''
      form.regionId = ''
      form.title = ''
      form.description = ''
      loadRequests()
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('操作失败：' + (error.response?.data?.message || error.message))
  }
}

onMounted(() => {
  loadRequests()
  loadRegions()
})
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

