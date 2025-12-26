<template>
  <div class="my-requests">
    <el-card>
      <template #header>
        <div class="header-actions">
          <h2>我需要</h2>
          <el-button type="primary" @click="showCreateDialog">发布新需求</el-button>
        </div>
      </template>
      
      <el-table 
        :data="pagedTableData" 
        v-loading="loading" 
        style="width: 100%"
        @row-click="handleRowClick"
        @filter-change="handleFilterChange"
      >
        <!-- 服务类型：带筛选 -->
        <el-table-column 
          prop="serviceType" 
          label="服务类型 " 
          width="120"
          column-key="serviceType"
          :filters="serviceTypeFilters"
        />
        

        <!-- 标题：带搜索 -->
        <el-table-column prop="title" label="标题" width="220">
          <template #header>
            <div class="col-header-with-search">
              <span>标题</span>
              <ColumnSearch
                  v-model="titleSearch"
                  placeholder="搜索标题"
                  @input="onFiltersChange"
              />
            </div>
          </template>
          <template #default="scope">
            {{ scope.row.title }}
          </template>
        </el-table-column>

        <!-- 发布者 -->
        <el-table-column prop="realName" label="发布者" width="120">
          <template #default="scope">
            {{ scope.row.realName || '-' }}
          </template>
        </el-table-column>

        <!-- 地域：级联过滤 -->
        <el-table-column
            label="地域"
            width="190"
        >
          <template #header>
            <RegionFilter
                v-model="regionValue"
                :options="regionOptions"
                trigger="click"
                @change="onFiltersChange"
            />
          </template>

          <template #default="scope">
            {{ scope.row.province }}-{{ scope.row.city }}-{{ scope.row.regionName }}
          </template>

        </el-table-column>

        <!-- 发布时间 -->
        <el-table-column
            prop="createTime"
            label="发布时间"
            width="120"
            sortable
            :formatter="formatDate"
        />

        <!-- 修改时间 -->
        <el-table-column
            prop="updateTime"
            label="修改时间"
            width="120"
            sortable
            :formatter="formatDate"
        />

        <!-- 需求时间 -->
        <el-table-column
            prop="requiredTime"
            label="需求时间"
            width="140"
            sortable
        >
          <template #default="scope">
            {{ scope.row.requiredTime ? formatDateTimeShort(scope.row.requiredTime) : '未设置' }}
          </template>
        </el-table-column>
        
        <!-- 状态：带筛选 -->
        <el-table-column 
          prop="status" 
          label="状态 " 
          width="100"
          column-key="status"
          :filters="statusFilters"
        >
          <template #default="scope">
            <el-tag :type="getRequestStatus(scope.row).type">
              {{ getRequestStatus(scope.row).text }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="260">
          <template #default="scope">
            <el-button 
              size="small" 
              type="primary" 
              plain 
              round
              @click.stop="handleViewResponses(scope.row.id, scope.row.title)"
            >
              响应
            </el-button>
            
            <el-button
              size="small"
              type="warning"
              plain
              round
              v-if="scope.row.status === 0 && scope.row.currentStatus !== '待确认' && scope.row.currentStatus !== '已同意'"
              @click.stop="handleEdit(scope.row)"
            >编辑</el-button>
            <el-button
              size="small"
              type="danger"
              plain
              round
              v-if="scope.row.status === 0 && scope.row.currentStatus !== '待确认' && scope.row.currentStatus !== '已同意'"
              @click.stop="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="filterTableData.length"
          layout="total, prev, pager, next"
          style="margin-top: 13px; margin-left: 10px; text-align: right;"
      ></el-pagination>
    </el-card>

    <!-- 发布/编辑对话框 -->
    <el-dialog :title="editingId ? '编辑需求' : '发布需求'" v-model="showDialog" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="服务类型" prop="serviceType">
          <el-select v-model="form.serviceType" placeholder="请选择服务类型">
            <el-option
              v-for="type in serviceTypes"
              :key="type.id"
              :label="type.typeName"
              :value="type.typeName"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地域" prop="regionId">
          <el-cascader
            v-model="form.regionCascader"
            :options="formRegionOptions"
            clearable
            placeholder="请选择省/市/区"
            style="width: 100%"
            @change="handleRegionCascaderChange"
          />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="需求时间" prop="requiredTime">
          <el-date-picker
            v-model="form.requiredTime"
            type="datetime"
            placeholder="请选择需求具体时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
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
            accept="video/mp4,video/webm,video/ogg"
            :limit="1"
          >
            <el-button type="primary">点击上传视频</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持MP4、WebM、Ogg格式，大小不超过10MB
              </div>
            </template>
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

    <!-- 详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="selectedRequest?.title"
        width="800px"
        style="margin-top: 10px;"
    >
      <el-descriptions :column="2" border v-if="selectedRequest">
        <el-descriptions-item label="服务类型">
          {{ selectedRequest.serviceType }}
        </el-descriptions-item>
        <el-descriptions-item label="发布者">
          {{ selectedRequest.realName || '我' }}
        </el-descriptions-item>
        <el-descriptions-item label="地域">
          {{ selectedRequest.province }}-{{ selectedRequest.city }}-{{ selectedRequest.regionName }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(selectedRequest.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(selectedRequest.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="需求时间">
          {{ formatDateTime(selectedRequest.requiredTime) || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ getRequestStatus(selectedRequest).text }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 描述：单独块 -->
      <h3 style="margin-top: 20px;">描述</h3>
      <div class="description-text">
        {{ selectedRequest?.description }}
      </div>

      <!-- 图片 -->
      <h3 v-if="selectedRequest?.imageFiles" style="margin-top: 20px;">图片</h3>
      <div v-if="selectedRequest?.imageFiles">
        <img
            :src="selectedRequest.imageFiles"
            class="detail-img"
        />
      </div>

      <!-- 视频 -->
      <h3 v-if="selectedRequest?.videoFiles" style="margin-top: 20px;">视频</h3>
      <div v-if="selectedRequest?.videoFiles">
        <video
            :src="selectedRequest.videoFiles"
            controls
            class="detail-video"
            preload="metadata"
            @error="handleVideoError"
            @loadedmetadata="handleVideoLoaded"
        >
          您的浏览器不支持视频播放
        </video>
        <div style="margin-top: 10px; font-size: 12px; color: #999;">
          视频大小: {{ (selectedRequest.videoFiles.length / 1024).toFixed(2) }} KB
        </div>
      </div>

      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 查看响应对话框 -->
    <el-dialog :title="currentRequestTitle + ' 的服务响应'" v-model="showResponsesDialog" width="900px">
      <el-table :data="currentRequestResponses" v-loading="loading" @row-click="handleResponseRowClick">
        <el-table-column prop="description" label="响应描述" show-overflow-tooltip></el-table-column>
        <el-table-column prop="realName" label="响应用户" width="120"></el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button
              size="small"
              type="primary"
              plain
              @click.stop="handleViewResponseDetail(scope.row)"
            >查看详情</el-button>
            <el-button
              size="small"
              type="success"
              v-if="scope.row.status === 0"
              @click.stop="handleAcceptResponse(scope.row)"
            >接受</el-button>
            <el-button
              size="small"
              type="danger"
              v-if="scope.row.status === 0"
              @click.stop="handleRejectResponse(scope.row)"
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

    <!-- 响应详情对话框 -->
    <el-dialog
        v-model="showResponseDetailDialog"
        title="服务响应详情"
        width="800px"
        style="margin-top: 10px;"
    >
      <el-descriptions :column="2" border v-if="selectedResponse">
        <el-descriptions-item label="响应用户">
          {{ selectedResponse.realName }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ selectedResponse.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="响应时间">
          {{ formatDateTime(selectedResponse.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(selectedResponse.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedResponse.status)">
            {{ getStatusText(selectedResponse.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 描述：单独块 -->
      <h3 style="margin-top: 20px;">服务描述</h3>
      <div class="description-text">
        {{ selectedResponse?.description }}
      </div>

      <!-- 图片 -->
      <h3 v-if="selectedResponse?.imageFiles" style="margin-top: 20px;">图片</h3>
      <div v-if="selectedResponse?.imageFiles">
        <img
            :src="selectedResponse.imageFiles"
            class="detail-img"
        />
      </div>

      <!-- 视频 -->
      <h3 v-if="selectedResponse?.videoFiles" style="margin-top: 20px;">视频</h3>
      <div v-if="selectedResponse?.videoFiles">
        <video
            :src="selectedResponse.videoFiles"
            controls
            class="detail-video"
            preload="metadata"
        >
          您的浏览器不支持视频播放
        </video>
      </div>

      <template #footer>
        <el-button @click="showResponseDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from 'vue'
import axios from '../axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import ColumnSearch from "@/components/ColumnSearch.vue";
import RegionFilter from "@/components/RegionFilter.vue";

const requests = ref([])
const loading = ref(false)
const showDialog = ref(false)
const editingId = ref(null)
const regions = ref([])
const serviceTypes = ref([]) // 服务类型列表
const imageFileList = ref([])
const videoFileList = ref([])
const formRef = ref(null) // 表单引用
const showResponsesDialog = ref(false)
const currentRequestResponses = ref([])
const currentRequestTitle = ref('')
const currentRequestId = ref(null)

// 响应详情对话框
const showResponseDetailDialog = ref(false)
const selectedResponse = ref(null)

// 详情对话框
const showDetailDialog = ref(false)
const selectedRequest = ref(null)

const form = reactive({
  serviceType: '',
  regionId: '',
  regionCascader: [], // 级联选择器的值 [省, 市, 区]
  title: '',
  description: '',
  requiredTime: null,
  imageFiles: null,
  videoFiles: null
})

const rules = reactive({
  serviceType: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  regionId: [{ required: true, message: '请选择地域', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }],
  requiredTime: [{ required: true, message: '请选择需求时间', trigger: 'change' }]
})

// 禁用当前时间之前的日期
const disabledDate = (time) => {
  // 禁用今天之前的所有日期
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
}

// 分页相关
const currentPage = ref(1);
const pageSize = ref(10);
const titleSearch = ref("");
const regionValue = ref([]);
const selectedServiceType = ref([]); // 选中的服务类型
const selectedStatus = ref([]); // 选中的状态

// 服务类型过滤（动态生成）
const serviceTypeFilters = computed(() => {
  return serviceTypes.value.map(t => ({
    text: t.typeName,
    value: t.typeName
  }))
})

// 状态过滤
const statusFilters = [
  {text: "已发布", value: "已发布"},
  {text: "待确认", value: "待确认"},
  {text: "已同意", value: "已同意"}
];

// 格式化日期
const formatDate = (_row, _column, cellValue) => {
  if (!cellValue) return "";
  return String(cellValue).substring(0, 10);
};

const formatDateTime = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  return str.split(".")[0];
};

// 简短时间格式化：yyyy-MM-dd HH:mm（用于表格显示）
const formatDateTimeShort = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  const fullTime = str.split(".")[0];
  // 去掉秒数，只保留到分钟
  return fullTime.substring(0, 16);
};

const onFiltersChange = () => {
  currentPage.value = 1;
};

// 提交筛选的服务类型和状态
const handleFilterChange = (filters) => {
  selectedServiceType.value = filters.serviceType || [];
  selectedStatus.value = filters.status || [];
  currentPage.value = 1;
};

// 动态生成级联选项（用于表格筛选）
const regionOptions = computed(() => {
  const provMap = {};
  requests.value.forEach((r) => {
    if (!r.province) return;
    if (!provMap[r.province]) provMap[r.province] = {};
    const city = r.city || "";
    if (!provMap[r.province][city]) provMap[r.province][city] = new Set();
    if (r.regionName) provMap[r.province][city].add(r.regionName);
  });

  const opts = [];
  for (const [p, cityObj] of Object.entries(provMap)) {
    const cityArr = [];
    for (const [c, regionSet] of Object.entries(cityObj)) {
      const regionArr = Array.from(regionSet).map((reg) => ({
        value: reg,
        label: reg
      }));
      cityArr.push({
        value: c,
        label: c,
        children: regionArr
      });
    }
    opts.push({
      value: p,
      label: p,
      children: cityArr
    });
  }
  return opts;
});

// 动态生成级联选项（用于表单对话框）
const formRegionOptions = computed(() => {
  const provMap = {};
  
  // 从regions数据构建级联结构
  regions.value.forEach((r) => {
    if (!r.province) return;
    if (!provMap[r.province]) provMap[r.province] = {};
    const city = r.city || "";
    if (!provMap[r.province][city]) provMap[r.province][city] = [];
    provMap[r.province][city].push({
      value: r.id,
      label: r.regionName,
      regionId: r.id
    });
  });

  const opts = [];
  for (const [p, cityObj] of Object.entries(provMap)) {
    const cityArr = [];
    for (const [c, regionArr] of Object.entries(cityObj)) {
      cityArr.push({
        value: c,
        label: c,
        children: regionArr
      });
    }
    opts.push({
      value: p,
      label: p,
      children: cityArr
    });
  }
  return opts;
});

// 过滤数据
const filterTableData = computed(() => {
  let list = requests.value;

  // 标题搜索
  if (titleSearch.value) {
    const kw = titleSearch.value.toLowerCase();
    list = list.filter(r => (r.title || "").toLowerCase().includes(kw));
  }

  // 地域过滤
  if (regionValue.value.length) {
    const [p, c, r] = regionValue.value;
    list = list.filter(row => {
      if (p && row.province !== p) return false;
      if (c && row.city !== c) return false;
      if (r && row.regionName !== r) return false;
      return true;
    });
  }

  // 服务类型过滤
  if (selectedServiceType.value.length) {
    list = list.filter(r => selectedServiceType.value.includes(r.serviceType));
  }

  // 状态过滤
  if (selectedStatus.value.length) {
    list = list.filter(r => {
      const statusText = getRequestStatus(r).text;
      return selectedStatus.value.includes(statusText);
    });
  }

  return list;
});

// 分页数据
const pagedTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filterTableData.value.slice(start, end);
});

// 行点击查看详情
const handleRowClick = (row) => {
  selectedRequest.value = row;
  showDetailDialog.value = true;
  
  // 调试视频数据
  if (row.videoFiles) {
    console.log('视频数据:', {
      hasVideo: !!row.videoFiles,
      videoLength: row.videoFiles.length,
      videoPreview: row.videoFiles.substring(0, 100),
      startsWithData: row.videoFiles.startsWith('data:')
    })
  }
};

// 需求状态展示：已发布 / 待确认 / 已确认
const getRequestStatus = (row) => {
  const text = row.currentStatus || '已发布'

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
    reader.readAsDataURL(file)//读取为data url格式
    reader.onload = () => resolve(reader.result)
    reader.onerror = error => reject(error)
  })
}

const handleRegionCascaderChange = (value) => {
  // value 是 [省, 市, 区域ID]
  if (value && value.length === 3) {
    form.regionId = value[2] // 最后一级是区域ID
  } else {
    form.regionId = ''
  }
}

const resetForm = () => {
  editingId.value = null
  form.serviceType = ''
  form.regionId = ''
  form.regionCascader = []
  form.title = ''
  form.description = ''
  form.requiredTime = null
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
    //图片转化为base64编码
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
    // 检查文件格式
    const allowedTypes = ['video/mp4', 'video/webm', 'video/ogg']
    if (!allowedTypes.includes(file.raw.type)) {
      ElMessage.error(`不支持的视频格式: ${file.raw.type}。请使用MP4、WebM或Ogg格式`)
      videoFileList.value = []
      form.videoFiles = null
      return
    }
    
    // 检查文件大小（限制为10MB）
    const maxSize = 10 * 1024 * 1024 // 10MB
    if (file.raw.size > maxSize) {
      ElMessage.error('视频文件大小不能超过10MB')
      videoFileList.value = []
      form.videoFiles = null
      return
    }
    
    form.videoFiles = await getBase64(file.raw)
    console.log('视频文件信息:', {
      name: file.raw.name,
      type: file.raw.type,
      size: file.raw.size,
      base64Length: form.videoFiles.length,
      base64Preview: form.videoFiles.substring(0, 100)
    })
    ElMessage.success('视频上传成功')
  } else {
    form.videoFiles = null
  }
}

const handleVideoRemove = (file, fileList) => {
  videoFileList.value = fileList
  form.videoFiles = null
}

const handleVideoError = (event) => {
  console.error('视频加载错误:', event)
  ElMessage.error('视频加载失败，请检查视频格式或大小')
}

const handleVideoLoaded = (event) => {
  console.log('视频加载成功:', {
    duration: event.target.duration,
    videoWidth: event.target.videoWidth,
    videoHeight: event.target.videoHeight
  })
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

const loadServiceTypes = async () => {
  try {
    const response = await axios.get('/service-types')
    if (response.data.success) {
      serviceTypes.value = response.data.data
    }
  } catch (error) {
    console.error('加载服务类型失败', error)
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

// 查看响应详情
const handleViewResponseDetail = (row) => {
  selectedResponse.value = row
  showResponseDetailDialog.value = true
}

// 响应行点击
const handleResponseRowClick = (row) => {
  handleViewResponseDetail(row)
}

const handleEdit = async (row) => {
  editingId.value = row.id
  try {
    const response = await axios.get(`/service-requests/${row.id}`)
    if (response.data.success) {
      const requestDetails = response.data.data
      form.serviceType = requestDetails.serviceType
      form.regionId = requestDetails.regionId
      
      // 根据regionId找到对应的省市区，设置级联选择器的值
      const region = regions.value.find(r => r.id === requestDetails.regionId)
      if (region) {
        form.regionCascader = [region.province, region.city, region.id]
      } else {
        form.regionCascader = []
      }
      
      form.title = requestDetails.title
      form.description = requestDetails.description
      form.requiredTime = requestDetails.requiredTime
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
  }).catch(() => {
    // 用户取消操作，不做任何处理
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
  }).catch(() => {
    // 用户取消操作，不做任何处理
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
  }).catch(() => {
    // 用户取消操作，不做任何处理
  })
}

const handleSubmit = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        //构建请求数据
        const user = JSON.parse(localStorage.getItem('user'))
        const payload = {
          userId: user.id,
          regionId: form.regionId,
          serviceType: form.serviceType,
          title: form.title,
          description: form.description,
          requiredTime: form.requiredTime,
          imageFiles: form.imageFiles,
          videoFiles: form.videoFiles
        }
        //发送请求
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
          form.regionCascader = []
          form.title = ''
          form.description = ''
          form.requiredTime = null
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
  loadServiceTypes()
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

/* 表头：文字 + 图标/输入框 布局 */
.col-header-with-search {
  display: flex;
  align-items: center;
  gap: 6px;
}

::v-deep(.el-table__row) {
  cursor: pointer;
}

/* 描述块样式 */
.description-text {
  margin-top: 10px;
  font-size: 14px;
  line-height: 1.6;
  background: #f8f8f8;
  padding: 10px;
  border-radius: 6px;
}

/* 图片 / 视频 */
.detail-img {
  width: 200px;
  margin-right: 10px;
  margin-top: 10px;
}

.detail-video {
  width: 300px;
  margin-right: 10px;
  margin-top: 10px;
}
</style>

