<template>
  <div class="service-requests">
    <el-card>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="需求列表" name="all-responses">
          <el-table
              :data="pagedTableData"
              v-loading="loading"
              @row-click="handleRowClick"
              @filter-change="handleFilterChange"
              style="width: 100%; margin: 0;"
          >
            <!-- 服务类型：列过滤 -->
            <el-table-column
                prop="serviceType"
                label="服务类型 "
                width="110"
                column-key="serviceType"
                :filters="serviceTypeFilters"
            />

            <!-- 标题：右侧搜索图标 + 输入框（只搜标题） -->
            <el-table-column prop="title" label="标题" width="230">
              <template #header>
                <div class="col-header-with-search">
                  <span>需求标题</span>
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

            <!-- 地域：下拉符号 + 选择器 -->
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

            <!-- 更新时间：只日期，可排序 -->
            <el-table-column
                prop="updateTime"
                label="更新时间"
                width="130"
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
                {{ scope.row.requiredTime ? formatTimeShort(scope.row.requiredTime) : '未设置' }}
              </template>
            </el-table-column>

            <!-- 状态列 -->
            <el-table-column
                prop="currentStatus"
                label="需求状态 "
                width="100"
                column-key="currentStatus"
                :filters="statusFilters"
            >
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.currentStatus)">
                  {{ scope.row.currentStatus }}
                </el-tag>
              </template>
            </el-table-column>


            <!-- 操作：保留“我服务”，并阻止冒泡 -->
            <el-table-column label="操作" width=120>
              <template #default="scope">
                <el-button
                    v-if="!isOwnRequest(scope.row)"
                    size="small"
                    type="primary"
                    plain
                    round
                    @click.stop="handleRespond(scope.row)"
                >
                  我服务
                </el-button>
                <span v-else class="own-request-tip">本人需求</span>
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
                :data="pagedMyTableData"
                v-loading="loading"
                @row-click="handleMyRowClick"
                @filter-change="handleMyFilterChange"
            >
              <!-- 服务类型：列过滤 -->
              <el-table-column
                  prop="serviceType"
                  label="服务类型 "
                  width="110"
                  column-key="serviceType"
                  :filters="serviceTypeFilters"
              />

              <!-- 标题：搜索图标 + 输入框 -->
              <el-table-column
                  prop="title"
                  label="需求标题"
                  width="230"
              >
                <template #header>
                  <div class="col-header-with-search">
                    <span>需求标题</span>
                    <ColumnSearch
                        v-model="myTitleSearch"
                        placeholder="搜索标题"
                        @input="onMyFiltersChange"
                    />
                  </div>
                </template>
              </el-table-column>

              <!-- 服务描述：可搜索 -->
              <el-table-column
                  prop="description"
                  label="服务描述"
                  show-overflow-tooltip
                  width="280"
              >
                <template #header>
                  <div class="col-header-with-search">
                    <span>服务描述</span>
                    <ColumnSearch
                        v-model="myDescriptionSearch"
                        placeholder="搜索描述"
                        @input="onMyFiltersChange"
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
              <!-- 需求时间 -->
            <el-table-column
                prop="requiredTime"
                label="需求时间"
                width="140"
                sortable
            >
              <template #default="scope">
                {{ scope.row.requiredTime ? formatTimeShort(scope.row.requiredTime) : '未设置' }}
              </template>
            </el-table-column>

              <!-- 状态 -->
              <el-table-column
                  prop="status"
                  label="服务状态 "
                  width="100"
                  column-key="status"
                  :filters="myStatusFilters"
              >
                <template #default="scope">
                  <el-tag :type="getMyStatusType(scope.row.status)">
                    {{ myStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>

              <!-- 操作：编辑该服务 -->
              <el-table-column
                  label="操作"
                  width="120"
              >
                <template #default="scope">
                  <el-button
                      size="small"
                      plain
                      @click.stop="handleEdit(scope.row)"
                  >
                    编辑
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 分页 -->
          <el-pagination
              v-model:current-page="myCurrentPage"
              v-model:page-size="myPageSize"
              :total="filterMyTableData.length"
              layout="total, prev, pager, next"
              style="margin-top: 13px; margin-left: 10px; text-align: right;"
          ></el-pagination>

        </el-tab-pane>

      </el-tabs>

      <!-- 需求详情框 -->
      <el-dialog
          v-model="showDialog"
          title="编辑服务响应"
          width="500px"
      >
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

            <!-- 右边：保存按钮 -->
            <div>
              <el-button
                  type="primary"
                  @click="handleSave"
              >
                保存
              </el-button>
            </div>
          </div>
        </template>

      </el-dialog>

    </el-card>

    <!-- 需求详情框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="selectedRequest?.title"
        width="800px"
        style="margin-top: 10px;"
    >
      <!-- 描述表格-->
      <el-descriptions
          :column="2"
          border
          v-if="selectedRequest"
      >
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
          {{ formatTime(selectedRequest.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatTime(selectedRequest.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="需求时间">
          {{ formatTime(selectedRequest.requiredTime) || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="需求状态">
          {{ selectedRequest.currentStatus }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 描述块 -->
      <h3 style="margin-top: 20px;">描述</h3>
      <!-- 文字 -->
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
        >
          您的浏览器不支持视频播放
        </video>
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
        
        <el-form-item label="图片文件">
          <el-upload
              class="upload-demo"
              :auto-upload="false"
              :on-change="handleRespondImageChange"
              :on-remove="handleRespondImageRemove"
              :file-list="respondImageFileList"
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
              :on-change="handleRespondVideoChange"
              :on-remove="handleRespondVideoRemove"
              :file-list="respondVideoFileList"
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
import {reactive, ref, computed, onMounted, watch} from "vue";
import axios from "../axios";
import {ElDialog, ElForm, ElFormItem, ElInput, ElMessage, ElMessageBox} from "element-plus";
import ColumnSearch from "@/components/ColumnSearch.vue";
import RegionFilter from "@/components/RegionFilter.vue";

const activeTab = ref('all-responses')

const requests = ref([]);
const loading = ref(false);

const responses = ref([])
const acceptedServices = ref([])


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

// 分页：需求列表
const currentPage = ref(1);
const pageSize = ref(10);
// 分页：我的服务
const myCurrentPage = ref(1)
const myPageSize = ref(10)

// 行点击 → 查看详情
const selectedRequest = ref(null); // 选中的行
const showDetailDialog = ref(false); // 显示需求详情
const handleRowClick = (row) => {
  selectedRequest.value = row;
  showDetailDialog.value = true;
};

// 服务类型过滤器
const serviceTypeFilters = [
  {text: "管道维修", value: "管道维修"},
  {text: "助老服务", value: "助老服务"},
  {text: "保洁服务", value: "保洁服务"},
  {text: "就诊服务", value: "就诊服务"},
  {text: "营养餐服务", value: "营养餐服务"},
  {text: "定期接送服务", value: "定期接送服务"}
];

// 状态过滤器：需求列表
const statusFilters = [
  {text: "待服务", value: "待服务"},
  {text: "已接受", value: "已接受"},
  //{text: "已取消", value: "已取消"}
];
// 状态过滤器：我的服务
const myStatusFilters = [
  {text: "待接受", value: 0},
  {text: "已同意", value: 1},
  {text: "已拒绝", value: 2},
  {text: "已取消", value: 3}
];
// 后端status字段映射表
const myStatusText = (status) => {
  const map = {
    0: '待接受',
    1: '已同意',
    2: '已拒绝',
    3: '已取消'
  }
  return map[status] ?? '未知'
}

// 需求状态类型映射（需求列表）
const getStatusType = (statusText) => {
  if (statusText === '已同意' || statusText === '已接受') {
    return 'success'
  }
  if (statusText === '待确认' || statusText === '待服务') {
    return 'warning'
  }
  // 已发布 或其他
  return 'success'
}

// 服务状态类型映射（我的服务）
const getMyStatusType = (status) => {
  const typeMap = {
    0: 'warning',  // 待接受
    1: 'success',  // 已同意
    2: 'danger',   // 已拒绝
    3: 'info'      // 已取消
  }
  return typeMap[status] || 'info'
}

// 需求列表变量
const titleSearch = ref(""); // 标题搜索
const publisherSearch = ref(""); // 发布者搜索
const regionValue = ref([]); // 地域级联选择的值：[省, 市, 区]
const selectedStatus = ref([]); // 选中的状态
const selectedServiceType = ref([]); // 选中的服务类型
// 我的服务变量
const myTitleSearch = ref(""); // 标题搜索
const myDescriptionSearch = ref(""); // 发布者搜索
const selectedMyStatus = ref([]);  // 选中的状态（Array）
const selectedMyServiceType = ref([]); // 选中的服务类型

// 筛选后的表格数据：需求列表
const filterTableData = computed(() => {
  let list = requests.value;

  // 标题
  if (titleSearch.value) {
    const kw = titleSearch.value.toLowerCase();
    list = list.filter(r => (r.title || "").toLowerCase().includes(kw));
  }

  // 发布者
  if (publisherSearch.value) {
    const kw = publisherSearch.value.toLowerCase();
    list = list.filter(r => (r.realName || "").toLowerCase().includes(kw));
  }

  // 地域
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
    list = list.filter(r => selectedStatus.value.includes(r.currentStatus));
  }

  // 按需求时间排序：今天和未来的优先，已过期的放最后
  list.sort((a, b) => {
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    
    // 获取需求时间，如果没有则使用一个很远的过去时间
    const timeA = a.requiredTime ? new Date(a.requiredTime) : new Date(0);
    const timeB = b.requiredTime ? new Date(b.requiredTime) : new Date(0);
    
    // 判断是否过期（需求时间在今天之前）
    const isExpiredA = timeA < today;
    const isExpiredB = timeB < today;
    
    // 如果一个过期一个未过期，未过期的排前面
    if (isExpiredA && !isExpiredB) return 1;
    if (!isExpiredA && isExpiredB) return -1;
    
    // 如果都未过期，按时间升序（最近的在前）
    if (!isExpiredA && !isExpiredB) {
      return timeA.getTime() - timeB.getTime();
    }
    
    // 如果都过期，按时间降序（最近过期的在前）
    return timeB.getTime() - timeA.getTime();
  });

  return list;
});
// 筛选后的表格数据：我的服务
const filterMyTableData = computed(() => {
  let list = responses.value;

  // 为每个响应补充 requiredTime（如果后端没有返回的话）
  list = list.map(response => {
    // 如果响应中已经有 requiredTime，直接使用
    if (response.requiredTime !== undefined) {
      return response;
    }
    
    // 否则，通过 requestId 从 requests 中查找
    const matchedRequest = requests.value.find(req => req.id === response.requestId);
    return {
      ...response,
      requiredTime: matchedRequest?.requiredTime || null
    };
  });

  // 标题搜索
  if (myTitleSearch.value) {
    const kw = myTitleSearch.value.toLowerCase()
    list = list.filter(item =>
        item.title?.toLowerCase().includes(kw)
    );
  }

  // 描述搜索
  if (myDescriptionSearch.value) {
    const kw = myDescriptionSearch.value.toLowerCase()
    list = list.filter(item =>
        item.description?.toLowerCase().includes(kw)
    );
  }

  // 服务类型过滤
  if (selectedMyServiceType.value.length) {
    list = list.filter(r => selectedMyServiceType.value.includes(r.serviceType));
  }

  // 状态过滤
  if (selectedMyStatus.value.length) {
    list = list.filter(item =>
        selectedMyStatus.value.includes(item.status)
    );
  }

  // 按需求时间排序：今天和未来的优先，已过期的放最后
  list.sort((a, b) => {
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    
    // 获取需求时间，如果没有则使用一个很远的过去时间
    const timeA = a.requiredTime ? new Date(a.requiredTime) : new Date(0);
    const timeB = b.requiredTime ? new Date(b.requiredTime) : new Date(0);
    
    // 判断是否过期（需求时间在今天之前）
    const isExpiredA = timeA < today;
    const isExpiredB = timeB < today;
    
    // 如果一个过期一个未过期，未过期的排前面
    if (isExpiredA && !isExpiredB) return 1;
    if (!isExpiredA && isExpiredB) return -1;
    
    // 如果都未过期，按时间升序（最近的在前）
    if (!isExpiredA && !isExpiredB) {
      return timeA.getTime() - timeB.getTime();
    }
    
    // 如果都过期，按时间降序（最近过期的在前）
    return timeB.getTime() - timeA.getTime();
  });

  return list;
});


// 提交筛选的服务类型和状态：需求列表
const handleFilterChange = (filters) => {
  selectedServiceType.value = filters.serviceType || [];
  selectedStatus.value = filters.currentStatus || [];
  currentPage.value = 1;
};
// 提交筛选的服务类型和状态：我的服务
const handleMyFilterChange = (filters) => {
  selectedMyServiceType.value = filters.serviceType || [];
  selectedMyStatus.value = filters.status || [];
  myCurrentPage.value = 1;
};


// 表格按分页切片：需求列表
const pagedTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filterTableData.value.slice(start, end);
});
// 表格按分页切片：我的服务
const pagedMyTableData = computed(() => {
  const start = (myCurrentPage.value - 1) * myPageSize.value
  const end = start + myPageSize.value
  return filterMyTableData.value.slice(start, end)
})


// 搜索/地域改变后，重置页码：需求列表
const onFiltersChange = () => {
  currentPage.value = 1;
};
// 搜索/地域改变后，重置页码：我的服务
const onMyFiltersChange = () => {
  myCurrentPage.value = 1;
};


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

// 日期格式化：yyyy-MM-dd
const formatDate = (_row, _column, cellValue) => {
  if (!cellValue) return "";
  return String(cellValue).substring(0, 10);
};

// 时间格式化：yyyy-MM-dd HH:mm:ss
const formatTime = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  return str.split(".")[0];
};

// 简短时间格式化：yyyy-MM-dd HH:mm（用于表格显示）
const formatTimeShort = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  const fullTime = str.split(".")[0];
  // 去掉秒数，只保留到分钟
  return fullTime.substring(0, 16);
};


// 我的服务的编辑详情
const showDialog = ref(false)
const editingId = ref(null)
const editingStatus = ref(0)
const form = reactive({
  description: '',
})
const imageFileList = ref([])
const videoFileList = ref([])

// 编辑按钮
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
  }).catch(() => {
    // 用户取消删除，不做任何操作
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

const getBase64 = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => resolve(reader.result)
    reader.onerror = error => reject(error)
  })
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
    ElMessage.success('视频上传成功')
  } else {
    form.videoFiles = null
  }
}

const handleVideoRemove = (file, fileList) => {
  videoFileList.value = fileList
  form.videoFiles = null
}


// 前端过滤：按标题搜索 / 发布者搜索 / 地域级联过滤


// 行点击 → 查看详情（我的服务）
const handleMyRowClick = (row) => {
  selectedRequest.value = row;
  showDetailDialog.value = true;
};


// “我服务”按钮
const showRespondDialog = ref(false);
const responseForm = ref({
  description: "",
  imageFiles: null,
  videoFiles: null
});
const respondImageFileList = ref([]);
const respondVideoFileList = ref([]);

// 判断是否是自己发布的需求
const isOwnRequest = (row) => {
  const user = JSON.parse(localStorage.getItem('user') || '{}');
  return row.userId === user.id;
};

const handleRespond = (row) => {
  selectedRequest.value = row;
  showRespondDialog.value = true;
  responseForm.value.description = "";
  responseForm.value.imageFiles = null;
  responseForm.value.videoFiles = null;
  respondImageFileList.value = [];
  respondVideoFileList.value = [];
};

// 处理"我服务"弹窗的图片上传
const handleRespondImageChange = async (file, fileList) => {
  respondImageFileList.value = fileList;
  if (file.raw) {
    responseForm.value.imageFiles = await getBase64(file.raw);
  } else {
    responseForm.value.imageFiles = null;
  }
};

const handleRespondImageRemove = (file, fileList) => {
  respondImageFileList.value = fileList;
  responseForm.value.imageFiles = null;
};

// 处理"我服务"弹窗的视频上传
const handleRespondVideoChange = async (file, fileList) => {
  respondVideoFileList.value = fileList;
  if (file.raw) {
    // 检查文件格式
    const allowedTypes = ['video/mp4', 'video/webm', 'video/ogg'];
    if (!allowedTypes.includes(file.raw.type)) {
      ElMessage.error(`不支持的视频格式: ${file.raw.type}。请使用MP4、WebM或Ogg格式`);
      respondVideoFileList.value = [];
      responseForm.value.videoFiles = null;
      return;
    }
    
    // 检查文件大小（限制为10MB）
    const maxSize = 10 * 1024 * 1024; // 10MB
    if (file.raw.size > maxSize) {
      ElMessage.error('视频文件大小不能超过10MB');
      respondVideoFileList.value = [];
      responseForm.value.videoFiles = null;
      return;
    }
    
    responseForm.value.videoFiles = await getBase64(file.raw);
    ElMessage.success('视频上传成功');
  } else {
    responseForm.value.videoFiles = null;
  }
};

const handleRespondVideoRemove = (file, fileList) => {
  respondVideoFileList.value = fileList;
  responseForm.value.videoFiles = null;
};

const handleSubmitResponse = async () => {
  try {
    const user = JSON.parse(localStorage.getItem("user") || "{}");
    const requestData = {
      requestId: selectedRequest.value.id,
      userId: user.id,
      description: responseForm.value.description,
      imageFiles: responseForm.value.imageFiles,
      videoFiles: responseForm.value.videoFiles,
      status: 0
    };

    const response = await axios.post("/service-responses", requestData);
    if (response.data.success) {
      ElMessage.success("提交成功");
      showRespondDialog.value = false;
      responseForm.value.description = "";
      responseForm.value.imageFiles = null;
      responseForm.value.videoFiles = null;
      respondImageFileList.value = [];
      respondVideoFileList.value = [];
    } else {
      ElMessage.error(response.data.message);
    }
  } catch (error) {
    ElMessage.error(
        "提交失败：" + (error.response?.data?.message || error.message)
    );
  }
};


// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'my-responses') {
    // 切换到"我的服务"标签页时，重新加载数据
    loadResponses();
    loadRequests(); // 也重新加载需求数据，确保需求时间是最新的
    loadAcceptedServices();
  }
  else if (newTab === 'all-responses') {
    loadResponses();
    loadRequests();
    loadAcceptedServices();
  }
});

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

/* 自己的需求提示 */
.own-request-tip {
  color: #909399;
  font-size: 12px;
}
</style>
