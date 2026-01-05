<template>
  <div class="service-requests">
    <el-card>
      <el-table
          :data="pagedTableData"
          v-loading="loading"
          @row-click="handleRowClick"
          @filter-change="handleFilterChange"
          style="width: 100%; margin-top: 10px;"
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
              <span>标题</span>
              <ColumnSearch
                  v-model="titleSearch"
                  placeholder="搜索标题"
                  @input="onFiltersChange"
              />
            </div>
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

        <!-- 发布者：右侧搜索图标 + 输入框 -->
        <el-table-column
            prop="realName"
            label="发布者"
            width="90"
        >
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
        </el-table-column>

        <!-- 发布时间：精确到日，可排序 -->
        <el-table-column
            prop="createTime"
            label="发布时间"
            width="130"
            sortable
            :formatter="formatDate"
        />

        <!-- 更新时间：精确到日，可排序 -->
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
            label="需求状态"
            width="100"
            column-key="currentStatus"
            :filters="statusFilters"
        />

        <!-- 操作：删除该需求 -->
        <el-table-column
            label="操作"
            width="120"
        >
          <template #default="scope">
            <el-button
                size="small"
                type="danger"
                plain round
                @click.stop="handleDeleteRequest(scope.row)"
            >
              删除
            </el-button>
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
          v-if="selectedRequest">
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
        <el-descriptions-item label="状态 ">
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
      <h3 v-if="selectedRequest?.imageFiles"
          style="margin-top: 20px;">图片</h3>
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
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from "vue";
import { useStore } from 'vuex'
import axios from "../axios";
import {ElDialog, ElMessage, ElMessageBox} from "element-plus";
import ColumnSearch from "@/components/ColumnSearch.vue";
import RegionFilter from "@/components/RegionFilter.vue";

const store = useStore()
const userId = computed(() => store.getters.userId)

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
    const response = await axios.get(`/service-responses/user/${userId.value}`)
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
    const response = await axios.get(`/service-responses/user/${userId.value}`)
    if (response.data.success) {
      acceptedServices.value = response.data.data.filter(item => item.status === 1)
    }
  } catch (error) {
    console.error('加载已接受服务失败', error)
  }
}

// 分页
const currentPage = ref(1);
const pageSize = ref(10);

// 行点击 → 查看详情
const selectedRequest = ref(null); // 选中的行
const showDetailDialog = ref(false);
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

// 状态过滤器
const statusFilters = [
  {text: "已接受", value: "已接受"},
  {text: "待服务", value: "待服务"}
];

// 按标题搜索 / 发布者搜索 / 地域级联过滤 / 服务类型过滤 / 状态过滤
const titleSearch = ref(""); // 标题搜索
const publisherSearch = ref(""); // 发布者搜索
const regionValue = ref([]); // 地域级联选择的值：[省, 市, 区]
const selectedStatus = ref([]); // 选中的状态
const selectedServiceType = ref([]);   // 选中的服务类型

// 筛选后的表格数据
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

  // 服务类型
  if (selectedServiceType.value.length) {
    list = list.filter(r => selectedServiceType.value.includes(r.serviceType));
  }

  // 状态
  if (selectedStatus.value.length) {
    list = list.filter(r => selectedStatus.value.includes(r.currentStatus));
  }

  return list;
});

// 提交筛选的服务类型和状态
const handleFilterChange = (filters) => {
  selectedServiceType.value = filters.serviceType || [];
  selectedStatus.value = filters.currentStatus || [];
  currentPage.value = 1;
};


// 表格按分页切片
const pagedTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filterTableData.value.slice(start, end);
});


// 搜索/地域改变后，重置页码
const onFiltersChange = () => {
  currentPage.value = 1;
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


// 删除按钮
const handleDeleteRequest = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除需求「${row.title}」吗？`,
        "提示",
        {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning",
        }
    );

    // 点击了删除
    const res = await axios.delete(`/service-requests/${row.id}`);
    if (res.data.success) {
      ElMessage.success("删除成功");
      loadRequests();
    } else {
      ElMessage.error(res.data.message || "删除失败");
    }

  } catch (e) {
    // 用户点了取消，不提示、不报错
    console.log("用户取消删除操作");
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

h2 {
  margin: 0;
}

/* 表头：文字 + 图标/输入框 布局 */
.col-header-with-search {
  display: flex;
  align-items: center;
  gap: 6px;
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
