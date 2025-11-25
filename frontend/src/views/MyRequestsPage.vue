<template>
  <div class="my-requests">
    <el-card>
      <template #header>
        <div class="header-actions">
          <h2>我需要</h2>
          <el-button type="primary" @click="showCreateDialog">发布新需求</el-button>
        </div>
      </template>
      
      <el-table :data="requests" v-loading="loading">
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="serviceType" label="服务类型" width="150"></el-table-column>
        <el-table-column prop="regionName" label="地域" width="150"></el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getRequestStatus(scope.row).type">
              {{ getRequestStatus(scope.row).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleViewResponses(scope.row.id, scope.row.title)">查看响应</el-button>
            
            <el-button
              size="small"
              type="danger"
              v-if="scope.row.status === 0 && scope.row.currentStatus !== '待确认' && scope.row.currentStatus !== '已同意'"
              @click="handleEdit(scope.row)"
            >编辑</el-button>
            <el-button
              size="small"
              type="danger"
              v-if="scope.row.status === 0 && scope.row.currentStatus !== '待确认' && scope.row.currentStatus !== '已同意'"
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发布/编辑对话框 -->
    <el-dialog :title="editingId ? '编辑需求' : '发布需求'" v-model="showDialog" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="服务类型" prop="serviceType">
          <el-select v-model="form.serviceType" placeholder="请选择服务类型">
            <el-option label="管道维修" value="管道维修"></el-option>
            <el-option label="助老服务" value="助老服务"></el-option>
            <el-option label="保洁服务" value="保洁服务"></el-option>
            <el-option label="就诊服务" value="就诊服务"></el-option>
            <el-option label="营养餐服务" value="营养餐服务"></el-option>
            <el-option label="定期接送服务" value="定期接送服务"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地域" prop="regionId">
          <el-select v-model="form.regionId" placeholder="请选择地域">
            <el-option v-for="region in regions" :key="region.id" :label="region.regionName" :value="region.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="图片" prop="imageFiles">
          <el-upload
            class="upload-demo"
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :file-list="imageFileList"
            list-type="picture"
            accept="image/*"
            :limit="1"
          >
            <el-button type="primary">点击上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="视频" prop="videoFiles">
          <el-upload
            class="upload-demo"
            :auto-upload="false"
            :on-change="handleVideoChange"
            :on-remove="handleVideoRemove"
            :file-list="videoFileList"
            list-type="text"
            accept="video/*"
            :limit="1"
          >
            <el-button type="primary">点击上传视频</el-button>
          </el-upload>
          <!-- <div v-if="videoFileList.length > 0" style="margin-top: 10px;">
            <video :src="videoFileList[0].url" controls width="200"></video>
          </div> -->
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看响应对话框 -->
    <el-dialog :title="currentRequestTitle + ' 的服务响应'" v-model="showResponsesDialog" width="800px">
      <el-table :data="currentRequestResponses" v-loading="loading">
        <el-table-column prop="description" label="响应描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="username" label="响应用户" width="120"></el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button
              size="small"
              type="success"
              v-if="scope.row.status === 0"
              @click="handleAcceptResponse(scope.row)"
            >接受</el-button>
            <el-button
              size="small"
              type="danger"
              v-if="scope.row.status === 0"
              @click="handleRejectResponse(scope.row)"
            >拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showResponsesDialog = false">关闭</el-button>
        </span>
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
const imageFileList = ref([])
const videoFileList = ref([])
const formRef = ref(null) // 表单引用
const showResponsesDialog = ref(false)
const currentRequestResponses = ref([])
const currentRequestTitle = ref('')
const currentRequestId = ref(null)
const form = reactive({
  serviceType: '',
  regionId: '',
  title: '',
  description: '',
  imageFiles: null,
  videoFiles: null
})

const rules = reactive({
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  regionId: [{ required: true, message: '请选择地域', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }]
})

// 需求状态展示：已发布 / 待确认 / 已确认 / 已取消
const getRequestStatus = (row) => {
  const text = row.currentStatus || '已发布'

  if (text === '已取消') {
    return { text, type: 'info' }
  }
  if (text === '已同意') {
    return { text, type: 'success' }
  }
  if (text === '待确认') {
    return { text, type: 'warning' }
  }
  // 已发布 或 其它默认归为已发布
  return { text: '已发布', type: 'success' }
}

const getBase64 = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => resolve(reader.result)
    reader.onerror = error => reject(error)
  })
}

const resetForm = () => {
  editingId.value = null
  form.serviceType = ''
  form.regionId = ''
  form.title = ''
  form.description = ''
  form.imageFiles = null
  form.videoFiles = null
  imageFileList.value = []
  videoFileList.value = []
}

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

const showCreateDialog = () => {
  resetForm()
  showDialog.value = true
}

const handleImageChange = async (file, fileList) => {
  imageFileList.value = fileList
  if (file.raw) {
    form.imageFiles = await getBase64(file.raw)
  } else {
    form.imageFiles = null
  }
}

const handleImageRemove = (file, fileList) => {
  imageFileList.value = fileList
  form.imageFiles = null
}

const handleVideoChange = async (file, fileList) => {
  videoFileList.value = fileList
  if (file.raw) {
    form.videoFiles = await getBase64(file.raw)
  } else {
    form.videoFiles = null
  }
}

const handleVideoRemove = (file, fileList) => {
  videoFileList.value = fileList
  form.videoFiles = null
}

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

const handleViewResponses = async (requestId, title) => {
  currentRequestId.value = requestId
  currentRequestTitle.value = title
  try {
    const response = await axios.get(`/service-responses/request/${requestId}`)
    if (response.data.success) {
      currentRequestResponses.value = response.data.data
      showResponsesDialog.value = true
    } else {
      ElMessage.error('加载服务响应失败：' + response.data.message)
    }
  } catch (error) {
    ElMessage.error('加载服务响应失败：' + (error.response?.data?.message || error.message))
  }
}

const handleEdit = async (row) => {
  editingId.value = row.id
  try {
    const response = await axios.get(`/service-requests/${row.id}`)
    if (response.data.success) {
      const requestDetails = response.data.data
      form.serviceType = requestDetails.serviceType
      form.regionId = requestDetails.regionId
      form.title = requestDetails.title
      form.description = requestDetails.description
      imageFileList.value = requestDetails.imageFiles ? [{ name: 'image', url: requestDetails.imageFiles }] : []
      form.imageFiles = requestDetails.imageFiles
      videoFileList.value = requestDetails.videoFiles ? [{ name: 'video', url: requestDetails.videoFiles }] : []
      form.videoFiles = requestDetails.videoFiles
      showDialog.value = true
    } else {
      ElMessage.error('加载服务请求详情失败：' + response.data.message)
    }
  } catch (error) {
    ElMessage.error('加载服务请求详情失败：' + (error.response?.data?.message || error.message))
  }
}

const handleAcceptResponse = async (row) => {
  ElMessageBox.confirm('确定接受该服务响应吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.put(`/service-responses/${row.id}/status`, { status: 1 })
      if (response.data.success) {
        ElMessage.success('已接受')
        // 刷新当前请求的响应列表
        handleViewResponses(currentRequestId.value, currentRequestTitle.value)
        // 刷新我的需求列表
        loadRequests()
      } else {
        ElMessage.error(response.data.message)
      }
    } catch (error) {
      ElMessage.error('操作失败：' + (error.response?.data?.message || error.message))
    }
  })
}

const handleRejectResponse = async (row) => {
  ElMessageBox.confirm('确定拒绝该服务响应吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.put(`/service-responses/${row.id}/status`, { status: 2 })
      if (response.data.success) {
        ElMessage.success('已拒绝')
        // 刷新当前请求的响应列表
        handleViewResponses(currentRequestId.value, currentRequestTitle.value)
        // 刷新我的需求列表
        loadRequests()
      } else {
        ElMessage.error(response.data.message)
      }
    } catch (error) {
      ElMessage.error('操作失败：' + (error.response?.data?.message || error.message))
    }
  })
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
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const user = JSON.parse(localStorage.getItem('user'))
        const payload = {
          userId: user.id,
          regionId: form.regionId,
          serviceType: form.serviceType,
          title: form.title,
          description: form.description,
          imageFiles: form.imageFiles,
          videoFiles: form.videoFiles
        }
        
        let response
        if (editingId.value) {
          response = await axios.put(`/service-requests/${editingId.value}`, payload)
        } else {
          response = await axios.post('/service-requests', payload)
        }
        
        if (response.data.success) {
          ElMessage.success(editingId.value ? '更新成功' : '发布成功')
          showDialog.value = false
          editingId.value = null
          form.serviceType = ''
          form.regionId = ''
          form.title = ''
          form.description = ''
          form.imageFiles = null
          form.videoFiles = null
          imageFileList.value = []
          videoFileList.value = []
          loadRequests()
        } else {
          ElMessage.error(response.data.message)
        }
      } catch (error) {
        ElMessage.error('操作失败：' + (error.response?.data?.message || error.message))
      }
    } else {
      ElMessage.error('请检查表单填写是否完整')
    }
  }) // Close validate callback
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

