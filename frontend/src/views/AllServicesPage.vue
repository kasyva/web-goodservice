<template>
  <div class="service-responses">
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

        <!-- 需求标题：搜索图标 + 输入框 -->
        <el-table-column
            prop="title"
            label="需求标题"
            width="230"
        >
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
        </el-table-column>

        <!-- 服务描述：搜索 -->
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
                  v-model="descriptionSearch"
                  placeholder="搜索描述"
                  @input="onFiltersChange"
              />
            </div>
          </template>
        </el-table-column>

        <!-- 服务者：右侧搜索图标 + 输入框 -->
        <el-table-column
            prop="username"
            label="服务者"
            width="90"
        >
          <template #header>
            <div class="col-header-with-search">
              <span>服务者</span>
              <ColumnSearch
                  v-model="providerSearch"
                  placeholder="搜索服务者"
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

        <!-- 状态列 -->
        <el-table-column
            prop="status"
            label="服务状态 "
            width="100"
            column-key="status"
            :filters="statusFilters"
        >
          <template #default="scope">
            {{ statusText(scope.row.status) }}
          </template>
        </el-table-column>

        <!-- 操作：删除该服务 -->
        <el-table-column
            label="操作"
            width="120"
        >
          <template #default="scope">
            <el-button
                size="small"
                type="danger"
                plain round
                @click.stop="handleDeleteResponse(scope.row)"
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

    <!-- 服务详情框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="selectedResponse?.title"
        width="800px"
        style="margin-top: 10px;"
    >
      <!-- 描述表格-->
      <el-descriptions
          :column="2"
          border
          v-if="selectedResponse">
        <el-descriptions-item label="服务类型">
          {{ selectedResponse.serviceType }}
        </el-descriptions-item>
        <el-descriptions-item label="服务者">
          {{ selectedResponse.username }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ selectedResponse.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="需求标题">
          {{ selectedResponse.title }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(selectedResponse.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatTime(selectedResponse.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="服务状态">
          {{ statusText(selectedResponse.status) }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 描述块 -->
      <h3 style="margin-top: 20px;">服务描述</h3>
      <!-- 文字 -->
      <div class="description-text">
        {{ selectedResponse?.description }}
      </div>

      <!-- 图片 -->
      <h3 v-if="selectedResponse?.imageFiles"
          style="margin-top: 20px;">图片</h3>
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
        <el-button @click="showDetailDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, computed, onMounted} from "vue";
import axios from "../axios";
import {ElDialog, ElMessage, ElMessageBox} from "element-plus";
import ColumnSearch from "@/components/ColumnSearch.vue";

const responses = ref([]);
const loading = ref(false);

const loadResponses = async () => {
  loading.value = true;
  try {
    const response = await axios.get("/service-responses");
    if (response.data.success) {
      responses.value = response.data.data;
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

// 分页
const currentPage = ref(1);
const pageSize = ref(10);

// 行点击 → 查看详情
const selectedResponse = ref(null); // 选中的行
const showDetailDialog = ref(false);
const handleRowClick = (row) => {
  selectedResponse.value = row;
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
  {text: "待接受", value: 0},
  {text: "已同意", value: 1},
  {text: "已拒绝", value: 2},
 // {text: "已取消", value: 3}
];

// 状态文本映射
const statusText = (status) => {
  const map = {
    0: '待接受',
    1: '已同意',
    2: '已拒绝',
  //  3: '已取消'
  }
  return map[status] ?? '未知'
}

// 按标题搜索 / 描述搜索 / 服务者搜索 / 服务类型过滤 / 状态过滤
const titleSearch = ref(""); // 标题搜索
const descriptionSearch = ref(""); // 描述搜索
const providerSearch = ref(""); // 服务者搜索
const selectedStatus = ref([]); // 选中的状态
const selectedServiceType = ref([]);   // 选中的服务类型

// 筛选后的表格数据
const filterTableData = computed(() => {
  let list = responses.value;

  // 标题
  if (titleSearch.value) {
    const kw = titleSearch.value.toLowerCase();
    list = list.filter(r => (r.title || "").toLowerCase().includes(kw));
  }

  // 描述
  if (descriptionSearch.value) {
    const kw = descriptionSearch.value.toLowerCase();
    list = list.filter(r => (r.description || "").toLowerCase().includes(kw));
  }

  // 服务者
  if (providerSearch.value) {
    const kw = providerSearch.value.toLowerCase();
    list = list.filter(r => (r.username || "").toLowerCase().includes(kw));
  }

  // 服务类型
  if (selectedServiceType.value.length) {
    list = list.filter(r => selectedServiceType.value.includes(r.serviceType));
  }

  // 状态
  if (selectedStatus.value.length) {
    list = list.filter(r => selectedStatus.value.includes(r.status));
  }

  return list;
});

// 提交筛选的服务类型和状态
const handleFilterChange = (filters) => {
  selectedServiceType.value = filters.serviceType || [];
  selectedStatus.value = filters.status || [];
  currentPage.value = 1;
};

// 表格按分页切片
const pagedTableData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filterTableData.value.slice(start, end);
});

// 搜索改变后，重置页码
const onFiltersChange = () => {
  currentPage.value = 1;
};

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

// 删除按钮
const handleDeleteResponse = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除服务响应吗？`,
        "提示",
        {
          confirmButtonText: "删除",
          cancelButtonText: "取消",
          type: "warning",
        }
    );

    // 点击了删除
    const res = await axios.delete(`/service-responses/${row.id}`);
    if (res.data.success) {
      ElMessage.success("删除成功");
      loadResponses();
    } else {
      ElMessage.error(res.data.message || "删除失败");
    }

  } catch (e) {
    // 用户点了取消，不提示、不报错
    console.log("用户取消删除操作");
  }
};

onMounted(() => {
  loadResponses();
});
</script>

<style scoped>
.service-responses {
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
