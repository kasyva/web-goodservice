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

    <el-dialog v-model="showDialog" title="编辑服务响应" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea"></el-input>
        </el-form-item>
        <el-form-item label="图片文件">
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
        <el-form-item label="视频文件">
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
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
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
import { ElForm, ElFormItem, ElInput, ElDialog } from 'element-plus'

const router = useRouter()

const activeTab = ref('responses')
const responses = ref([])
const acceptedServices = ref([])
const loading = ref(false)
const showDialog = ref(false)
const editingId = ref(null)
const form = reactive({
  description: '',
})

const imageFileList = ref([])
const videoFileList = ref([])

const getBase64 = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => resolve(reader.result)
    reader.onerror = error => reject(error)
  })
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

const handleEdit = async (row) => {
  editingId.value = row.id
  try {
    const response = await axios.get(`/service-responses/${row.id}`)
    if (response.data.success) {
      const responseDetails = response.data.data
      form.description = responseDetails.description
      form.imageFiles = responseDetails.imageFiles
      form.videoFiles = responseDetails.videoFiles

      imageFileList.value = responseDetails.imageFiles ? [{ name: 'image', url: responseDetails.imageFiles }] : []
      videoFileList.value = responseDetails.videoFiles ? [{ name: 'video', url: responseDetails.videoFiles }] : []
      showDialog.value = true
    } else {
      ElMessage.error('加载服务响应详情失败：' + response.data.message)
    }
  } catch (error) {
    ElMessage.error('加载服务响应详情失败：' + (error.response?.data?.message || error.message))
  }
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

const handleSave = async () => {
  try {
    const response = await axios.put(`/service-responses/${editingId.value}`, form)
    if (response.data.success) {
      ElMessage.success('保存成功')
      showDialog.value = false
      loadResponses()
      imageFileList.value = []
      videoFileList.value = []
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('保存失败：' + (error.response?.data?.message || error.message))
  }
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

