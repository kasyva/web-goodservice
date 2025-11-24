<template>
  <div class="service-requests">
    <el-card>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="需求列表" name="all-responses">
          <el-table
              :data="pagedTableData"
              v-loading="loading"
              @row-click="handleRowClick"
              style="width: 100%; margin: 0;"
          >
            <!-- 服务类型：列过滤 -->
            <el-table-column
                prop="serviceType"
                label="服务类型 "
                width="110"
                :filters="serviceTypeFilters"
                :filter-method="filterServiceType"
            />

            <!-- 标题：右侧搜索图标 + 输入框（只搜标题） -->
            <el-table-column prop="title" label="标题" width="230">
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

            <!-- 地域：一列 + 文字旁边一个“下拉符号”，点了才弹出选择器 -->
            <el-table-column label="地域" width="190">
              <template #header>
                <div class="col-header-with-search">
                  <span>地域</span>

                  <el-popover
                      trigger="click"
                      placement="bottom"
                      width="260"
                  >
                    <!-- 触发器：一个下拉小图标 -->
                    <template #reference>
                      <el-icon class="header-dropdown-icon" style="color: #303133; cursor: pointer;">
                        <ArrowDown/>
                      </el-icon>
                    </template>

                    <!-- 弹出的内容：级联选择器 -->
                    <el-cascader
                        v-model="regionValue"
                        :options="regionOptions"
                        clearable
                        placeholder="选择省/市/区"
                        style="width: 240px;"
                        @change="onFiltersChange"
                    />
                  </el-popover>
                </div>
              </template>

              <template #default="scope">
                {{ scope.row.province }}-{{ scope.row.city }}-{{ scope.row.regionName }}
              </template>
            </el-table-column>

            <!-- 发布者：右侧搜索图标 + 输入框（只搜发布者） -->
            <el-table-column prop="realName" label="发布者" width="90">
              <template #header>
                <div class="col-header-with-search">
                  <span>发布者</span>
                  <ColumnSearch
                      v-model="publisherSearch"
                      placeholder="搜索发布者"
                      @input="onFiltersChange"
                  />
                </div>
              </template>
              <template #default="scope">
                {{ scope.row.realName }}
              </template>
            </el-table-column>

            <!-- 发布时间：只日期，可排序 -->
            <el-table-column
                prop="createTime"
                label="发布时间"
                width="130"
                sortable
                :formatter="formatDate"
            />

            <!-- 修改时间：只日期，可排序 -->
            <el-table-column
                prop="updateTime"
                label="修改时间"
                width="130"
                sortable
                :formatter="formatDate"
            />

            <!-- 状态列 -->
            <el-table-column
                prop="currentStatus"
                label="状态 "
                width="100"
                :filters="statusFilters"
                :filter-method="filterStatus"
            />

            <!-- 操作：保留“我服务”，并阻止冒泡 -->
            <el-table-column label="操作" width=120>
              <template #default="scope">
                <el-button
                    size="small"
                    type="primary"
                    plain
                    round
                    @click.stop="handleRespond(scope.row)"
                >
                  我服务
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页（这里只显示总数，不切数据，有需要再加逻辑） -->
          <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="filterTableData.length"
              layout="total, prev, pager, next"
              style="margin-top: 13px; margin-left: 10px; text-align: right;"
          ></el-pagination>
        </el-tab-pane>
        <el-tab-pane label="我的服务" name="my-responses">
          <div style="overflow-y: auto; max-height: 600px;">
            <el-table
                :data="pagedMyResponses"
                v-loading="loading"
                @row-click="handleMyRowClick"
            >
              <!-- 服务类型（可筛选） -->
              <el-table-column
                  prop="serviceType"
                  label="服务类型 "
                  width="110"
                  :filters="serviceTypeFilters"
                  :filter-method="(value, row) => row.serviceType === value"
              />
              <!-- 标题（带搜索） -->
              <el-table-column prop="title" label="需求标题" width="230">
                <template #header>
                  <div class="col-header-with-search">
                    <span>需求标题</span>
                    <ColumnSearch
                        v-model="myTitleSearch"
                        placeholder="搜索标题"
                    />
                  </div>
                </template>
              </el-table-column>
              <!-- 地域（不筛选，只展示） -->
              <!--              <el-table-column label="地域" width="180">-->
              <!--                <template #default="scope">-->
              <!--                  {{ scope.row.province }}-{{ scope.row.city }}-{{ scope.row.regionName }}-->
              <!--                </template>-->
              <!--              </el-table-column>-->
              <!-- 发布者（带搜索） -->
              <el-table-column prop="description" label="响应描述" show-overflow-tooltip width="280">
                <template #header>
                  <div class="col-header-with-search">
                    <span>服务描述</span>
                    <ColumnSearch
                        v-model="myDescriptionSearch"
                        placeholder="搜索描述"
                    />
                  </div>
                </template>
              </el-table-column>
              <!-- 发布时间 -->
              <el-table-column
                  prop="createTime"
                  label="发布时间"
                  width="130"
                  sortable
                  :formatter="formatDate"
              />
              <!-- 更新时间 -->
              <el-table-column
                  prop="updateTime"
                  label="更新时间"
                  width="130"
                  sortable
                  :formatter="formatDate"
              />
              <!-- 状态 -->
              <el-table-column
                  prop="status"
                  label="状态 "
                  width="100"
                  :filters="myStatusOptions"
                  :filter-method="(value, row) => Number(row.status) === Number(value)"
              >
                <template #default="scope">
                  {{ myStatusText(scope.row.status) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button
                      size="small"
                      v-if="scope.row.status === 0"
                      @click.stop="handleEdit(scope.row)"
                  >
                    编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <el-pagination
              v-model:current-page="myCurrentPage"
              v-model:page-size="myPageSize"
              :total="filteredMyResponses.length"
              layout="total, prev, pager, next"
              style="margin-top: 13px; margin-left: 10px; text-align: right;"
          ></el-pagination>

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
          <div style="display: flex; justify-content: space-between; width: 100%;">

            <!-- 左边：删除按钮 -->
            <el-button
                type="danger"
                v-if="editingStatus === 0"
                @click="handleDeleteFromDialog"
            >
              删除
            </el-button>

            <!-- 右边：取消 / 保存 -->
            <div>
              <el-button @click="showDialog = false">取消</el-button>
              <el-button type="primary" @click="handleSave">保存</el-button>
            </div>

          </div>
        </template>

      </el-dialog>


    </el-card>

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
          {{ selectedRequest.realName }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ selectedRequest.phone }}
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
        <el-descriptions-item label="状态">
          {{ selectedRequest.currentStatus }}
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
            v-for="img in selectedRequest.imageFiles"
            :key="img"
            :src="img"
            class="detail-img"
        />
      </div>

      <!-- 视频 -->
      <h3 v-if="selectedRequest?.videoFiles" style="margin-top: 20px;">视频</h3>
      <div v-if="selectedRequest?.videoFiles">
        <video
            v-for="video in selectedRequest.videoFiles"
            :key="video"
            :src="video"
            controls
            class="detail-video"
        ></video>
      </div>

      <template #footer>
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 响应对话框（我服务） -->
    <el-dialog title="我服务" v-model="showRespondDialog" width="600px">
      <el-form :model="responseForm" label-width="100px">
        <el-form-item label="描述">
          <el-input
              v-model="responseForm.description"
              type="textarea"
              :rows="4"
              placeholder="请输入您的服务描述"
          ></el-input>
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
import {reactive, ref, computed, onMounted} from "vue";
import axios from "../axios";
import {ElDialog, ElForm, ElFormItem, ElInput, ElMessage, ElMessageBox} from "element-plus";
import ColumnSearch from "@/components/ColumnSearch.vue";
import {ArrowDown} from "@element-plus/icons-vue";

const activeTab = ref('all-responses')
const responses = ref([])
const acceptedServices = ref([])

const requests = ref([]);
const loading = ref(false);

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

// 我的服务搜索
const myTitleSearch = ref("");
const myDescriptionSearch = ref("");

const myStatusFilter = ref(""); // 用下拉选择
const myStatusOptions = [
  {text: "待接受", value: 0},
  {text: "已同意", value: 1},
  {text: "已拒绝", value: 2},
  {text: "已取消", value: 3}
];
const myStatusText = (status) => {
  const map = {
    0: '待接受',
    1: '已同意',
    2: '已拒绝',
    3: '已取消'
  }
  return map[status] ?? '未知'
}

const myPublisherSearch = ref("");
const filteredMyResponses = computed(() =>
    responses.value.filter(item => {
      // 标题搜索
      if (myTitleSearch.value) {
        const t = (item.title || "").toLowerCase();
        if (!t.includes(myTitleSearch.value.toLowerCase())) return false;
      }

      // 响应描述搜索
      if (myDescriptionSearch.value) {
        const d = (item.description || "").toLowerCase();
        if (!d.includes(myDescriptionSearch.value.toLowerCase())) return false;
      }

      // 发布者搜索
      if (myPublisherSearch.value) {
        const n = (item.realName || "").toLowerCase();
        if (!n.includes(myPublisherSearch.value.toLowerCase())) return false;
      }

      // 状态筛选
      if (myStatusFilter.value !== "") {
        if (item.status !== myStatusFilter.value) return false;
      }

      return true;
    })
);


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

const editingStatus = ref(0)

const handleEdit = async (row) => {
  editingId.value = row.id
  editingStatus.value = row.status
  try {
    const response = await axios.get(`/service-responses/${row.id}`)
    if (response.data.success) {
      const responseDetails = response.data.data
      form.description = responseDetails.description
      form.imageFiles = responseDetails.imageFiles
      form.videoFiles = responseDetails.videoFiles

      imageFileList.value = responseDetails.imageFiles ? [{name: 'image', url: responseDetails.imageFiles}] : []
      videoFileList.value = responseDetails.videoFiles ? [{name: 'video', url: responseDetails.videoFiles}] : []
      showDialog.value = true
    } else {
      ElMessage.error('加载服务响应详情失败：' + response.data.message)
    }
  } catch (error) {
    ElMessage.error('加载服务响应详情失败：' + (error.response?.data?.message || error.message))
  }
}

const handleDeleteFromDialog = async () => {
  ElMessageBox.confirm('确定删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/service-responses/${editingId.value}`)
      if (response.data.success) {
        ElMessage.success('删除成功')
        showDialog.value = false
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

// 分页（现在只是展示 total）
const currentPage = ref(1);
const pageSize = ref(10);

// 我的服务
const myCurrentPage = ref(1)
const myPageSize = ref(10)

// 详情 / 响应
const showDetailDialog = ref(false);
const showRespondDialog = ref(false);
const selectedRequest = ref(null);
const responseForm = ref({
  description: ""
});

// 服务类型过滤（列 filters）
const serviceTypeFilters = [
  {text: "管道维修", value: "管道维修"},
  {text: "助老服务", value: "助老服务"},
  {text: "保洁服务", value: "保洁服务"},
  {text: "就诊服务", value: "就诊服务"},
  {text: "营养餐服务", value: "营养餐服务"},
  {text: "定期接送服务", value: "定期接送服务"}
];
const filterServiceType = (value, row) => row.serviceType === value;

// 状态过滤
const statusFilters = [
  {text: "已接受", value: "已接受"},
  {text: "待服务", value: "待服务"},
  {text: "已取消", value: "已取消"}
];
const filterStatus = (value, row) => row.currentStatus === value;

// 标题搜索
const titleSearch = ref("");
// 发布者搜索
const publisherSearch = ref("");

// 地域级联选择的值：[省, 市, 区]
const regionValue = ref([]);

// 根据数据动态生成级联选项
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

// 统一处理：搜索/地域改变后，重置页码
const onFiltersChange = () => {
  currentPage.value = 1;
};

// 前端过滤：按标题搜索 / 发布者搜索 / 地域级联过滤
const filterTableData = computed(() =>
    requests.value.filter((row) => {
      // 标题搜索
      if (titleSearch.value) {
        const t = (row.title || "").toLowerCase();
        if (!t.includes(titleSearch.value.toLowerCase())) return false;
      }

      // 发布者搜索
      if (publisherSearch.value) {
        const n = (row.realName || "").toLowerCase();
        if (!n.includes(publisherSearch.value.toLowerCase())) return false;
      }

      // 地域过滤
      if (regionValue.value.length) {
        const [p, c, r] = regionValue.value;
        if (p && row.province !== p) return false;
        if (c && row.city !== c) return false;
        if (r && row.regionName !== r) return false;
      }

      return true;
    })
);

// 表格按分页切片
const pagedTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filterTableData.value.slice(start, end);
});

// 我的服务分页
const pagedMyResponses = computed(() => {
  const start = (myCurrentPage.value - 1) * myPageSize.value
  const end = start + myPageSize.value
  return filteredMyResponses.value.slice(start, end)
})


// 列表里的日期：只到 yyyy-MM-dd
const formatDate = (_row, _column, cellValue) => {
  if (!cellValue) return "";
  return String(cellValue).substring(0, 10);
};

// 详情里的时间：到秒 yyyy-MM-dd HH:mm:ss
const formatDateTime = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  return str.split(".")[0];
};

// 行点击 → 查看详情
const handleRowClick = (row) => {
  selectedRequest.value = row;
  showDetailDialog.value = true;
};

// 行点击 → 查看详情（我的服务）
const handleMyRowClick = (row) => {
  selectedRequest.value = row;
  showDetailDialog.value = true;
};


// “我服务”
const handleRespond = (row) => {
  selectedRequest.value = row;
  showRespondDialog.value = true;
  responseForm.value.description = "";
};

const handleSubmitResponse = async () => {
  try {
    const user = JSON.parse(localStorage.getItem("user") || "{}");
    const requestData = {
      requestId: selectedRequest.value.id,
      userId: user.id,
      description: responseForm.value.description,
      status: 0
    };

    const response = await axios.post("/service-responses", requestData);
    if (response.data.success) {
      ElMessage.success("提交成功");
      showRespondDialog.value = false;
      responseForm.value.description = "";
    } else {
      ElMessage.error(response.data.message);
    }
  } catch (error) {
    ElMessage.error(
        "提交失败：" + (error.response?.data?.message || error.message)
    );
  }
};

// 加载需求列表
const loadRequests = async () => {
  loading.value = true;
  try {
    const response = await axios.get("/service-requests");
    if (response.data.success) {
      requests.value = response.data.data;
    } else {
      ElMessage.error(response.data.message);
    }
  } catch (error) {
    ElMessage.error(
        "加载失败：" + (error.response?.data?.message || error.message)
    );
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadRequests();
  loadResponses();
  loadAcceptedServices();
});
</script>

<style scoped>
.service-requests {
  padding: 10px;
}

.header-filters {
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

.header-search-icon {
  cursor: pointer;
  font-size: 16px;
}

.header-search-input {
  max-width: 180px;
}

/* 地域级联，在表头里靠右一点 */
.region-cascader {
  min-width: 180px;
}

/* 整行可点击，光标变手型 */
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
