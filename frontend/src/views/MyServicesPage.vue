<template>
  <div class="my-services">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="我服务的响应" name="responses">
        <el-card>
          <el-table :data="responses" v-loading="loading">
            <el-table-column prop="title" label="需求标题" width="200"></el-table-column>
            <el-table-column prop="description" label="响应描述" show-overflow-tooltip></el-table-column>
            <el-table-column prop="status" label="状态" width="150">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" v-if="scope.row.status === 0" @click="handleEdit(scope.row)">编辑</el-button>
                <el-button size="small" type="danger" v-if="scope.row.status === 0" @click="handleDelete(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="已接受的服务" name="accepted">
        <el-card>
          <el-table :data="acceptedServices" v-loading="loading">
            <el-table-column prop="title" label="需求标题" width="200"></el-table-column>
            <el-table-column prop="description" label="响应描述" show-overflow-tooltip></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default>
                <el-tag type="success">已接受</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from '../axios'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const activeTab = ref('responses')
const responses = ref([])
const acceptedServices = ref([])
const loading = ref(false)
const showDialog = ref(false)
const editingId = ref(null)
const form = reactive({
  description: '',
  imageFiles: '',
  videoFiles: ''
})

const getStatusText = (status) => {
  const statusMap = {
    0: '待接受',
    1: '已同意',
    2: '已拒绝',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

const loadResponses = async () => {
  loading.value = true
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    const response = await axios.get(`/service-responses/user/${user.id}`)
    if (response.data.success) {
      responses.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('加载失败：' + error.message)
  } finally {
    loading.value = false
  }
}

const loadAcceptedServices = async () => {
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    const response = await axios.get(`/service-responses/user/${user.id}`)
    if (response.data.success) {
      acceptedServices.value = response.data.data.filter(item => item.status === 1)
    }
  } catch (error) {
    console.error('加载已接受服务失败', error)
  }
}

const handleEdit = (row) => {
  editingId.value = row.id
  form.description = row.description
  form.imageFiles = row.imageFiles || '';
  form.videoFiles = row.videoFiles || '';
  showDialog.value = true
}

const handleDelete = async (row) => {
  ElMessageBox.confirm('确定删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/service-responses/${row.id}`)
      if (response.data.success) {
        ElMessage.success('删除成功')
        loadResponses()
      } else {
        ElMessage.error(response.data.message)
      }
    } catch (error) {
      ElMessage.error('删除失败：' + (error.response?.data?.message || error.message))
    }
  })
}

onMounted(() => {
  loadResponses()
  loadAcceptedServices()
})
</script>

<style scoped>
.my-services {
  padding: 20px;
}
</style>

