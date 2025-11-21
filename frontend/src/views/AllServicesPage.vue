<!--这个还没写-->
<template>
  <div class="service-requests">
    <el-card>
      <template #header>
        <div class="header-filters">
          <h2>服务需求</h2>
          <div class="filters">
            <el-select v-model="selectedServiceType" placeholder="选择服务类型" @change="loadRequests">
              <el-option label="全部" value=""></el-option>
              <el-option label="管道维修" value="管道维修"></el-option>
              <el-option label="助老服务" value="助老服务"></el-option>
              <el-option label="保洁服务" value="保洁服务"></el-option>
              <el-option label="就诊服务" value="就诊服务"></el-option>
              <el-option label="营养餐服务" value="营养餐服务"></el-option>
              <el-option label="定期接送服务" value="定期接送服务"></el-option>
            </el-select>
            <el-input v-model="keyword" placeholder="搜索关键词" @input="handleSearch" style="width: 200px;"></el-input>
          </div>
        </div>
      </template>

      <el-table :data="requests" v-loading="loading">
        <el-table-column prop="title" label="标题" width="200"></el-table-column>
        <el-table-column prop="serviceType" label="服务类型" width="120"></el-table-column>
        <el-table-column label="地域" width="150">
          <template #default="scope">
            {{ scope.row.province }}-{{ scope.row.city }}-{{ scope.row.regionName }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip></el-table-column>
        <el-table-column label="发布者" width="100">
          <template #default="scope">
            {{ scope.row.realName }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">查看详情</el-button>
            <el-button size="small" @click="handleRespond(scope.row)">我服务</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        @current-change="loadRequests"
        layout="total, prev, pager, next"
        style="margin-top: 20px; text-align: right;"
      ></el-pagination>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog title="需求详情" v-model="showDetailDialog" width="800px">
      <el-descriptions :column="2" border v-if="selectedRequest">
        <el-descriptions-item label="标题">{{ selectedRequest.title }}</el-descriptions-item>
        <el-descriptions-item label="服务类型">{{ selectedRequest.serviceType }}</el-descriptions-item>
        <el-descriptions-item label="地域">
          {{ selectedRequest.province }}-{{ selectedRequest.city }}-{{ selectedRequest.regionName }}
        </el-descriptions-item>
        <el-descriptions-item label="发布者">{{ selectedRequest.realName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ selectedRequest.phone }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ selectedRequest.description }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showRespondDialog = true; showDetailDialog = false">我服务</el-button>
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 响应对话框 -->
    <el-dialog title="我服务" v-model="showRespondDialog" width="600px">
      <el-form :model="responseForm" label-width="100px">
        <el-form-item label="描述">
          <el-input v-model="responseForm.description" type="textarea" :rows="4" placeholder="请输入您的服务描述"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRespondDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitResponse">提交</el-button>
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
const selectedServiceType = ref('')
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showDetailDialog = ref(false)
const showRespondDialog = ref(false)
const selectedRequest = ref(null)
const responseForm = reactive({
  description: ''
})

const loadRequests = async () => {
  loading.value = true
  try {
    let url = '/service-requests'
    if (selectedServiceType.value) {
      url += `?serviceType=${selectedServiceType.value}`
    }
    const response = await axios.get(url)
    if (response.data.success) {
      requests.value = response.data.data
      total.value = requests.value.length
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('加载失败：' + (error.response?.data?.message || error.message))
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 这里可以实现搜索逻辑
  loadRequests()
}

const handleViewDetail = (row) => {
  selectedRequest.value = row
  showDetailDialog.value = true
}

const handleRespond = (row) => {
  selectedRequest.value = row
  showRespondDialog.value = true
  responseForm.description = ''
}

const handleSubmitResponse = async () => {
  try {
    const user = JSON.parse(localStorage.getItem('user'))
    const requestData = {
      requestId: selectedRequest.value.id,
      userId: user.id,
      description: responseForm.description,
      status: 0
    }

    const response = await axios.post('/service-responses', requestData)
    if (response.data.success) {
      ElMessage.success('提交成功')
      showRespondDialog.value = false
      responseForm.description = ''
    } else {
      ElMessage.error(response.data.message)
    }
  } catch (error) {
    ElMessage.error('提交失败：' + (error.response?.data?.message || error.message))
  }
}

onMounted(() => {
  loadRequests()
})
</script>

<style scoped>
.service-requests {
  padding: 20px;
}

.header-filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  gap: 10px;
}

h2 {
  margin: 0;
}
</style>

