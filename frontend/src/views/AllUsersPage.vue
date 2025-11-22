<!-- src/views/AllUsersPage.vue -->
<template>
  <div class="all-users-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>普通用户列表</h2>
        </div>
      </template>

      <el-table
          v-loading="loading"
          :data="users"
          border
          style="width: 100%;"
      >
        <!-- ✅ 不再显示 ID -->

        <el-table-column prop="username" label="用户名" width="140"/>

        <el-table-column prop="realName" label="姓名" width="120"/>

        <el-table-column prop="phone" label="手机号" width="150"/>

        <el-table-column
            prop="userProfile"
            label="个人简介"
            show-overflow-tooltip
        />

        <el-table-column
            prop="createTime"
            label="创建时间"
            width="180"
            :formatter="formatDatetime"
        />

        <el-table-column
            prop="updateTime"
            label="更新时间"
            width="180"
            :formatter="formatDatetime"
        />

        <!-- 操作列：编辑按钮 -->
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">
              编辑
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑用户弹窗 -->
    <el-dialog
        v-model="editDialogVisible"
        title="编辑用户"
        width="500px"
    >
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled/>
        </el-form-item>

        <el-form-item label="用户类型">
          <el-input :value="formatUserType(null, null, editForm.userType)" disabled/>
        </el-form-item>

        <el-form-item label="姓名">
          <el-input v-model="editForm.realName" placeholder="请输入姓名"/>
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号"/>
        </el-form-item>

        <el-form-item label="个人简介">
          <el-input
              v-model="editForm.userProfile"
              type="textarea"
              placeholder="请输入个人简介"
          />
        </el-form-item>

        <el-form-item label="新密码">
          <el-input
              v-model="editForm.password"
              type="password"
              placeholder="留空则不修改密码"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted} from "vue";
import axios from "../axios";
import {ElMessage} from "element-plus";

const users = ref([]);
const loading = ref(false);

const editDialogVisible = ref(false);
const editForm = ref({
  id: null,
  username: "",
  userType: "",
  realName: "",
  phone: "",
  userProfile: "",
  password: ""
});

const fetchUsers = async () => {
  loading.value = true;
  try {
    const res = await axios.get("/users/admins"); // GET /api/users/admins
    if (res.data.success) {
      users.value = res.data.data || [];
    } else {
      ElMessage.error(res.data.message || "获取用户列表失败");
    }
  } catch (e) {
    ElMessage.error("获取用户列表失败：" + (e.response?.data?.message || e.message));
  } finally {
    loading.value = false;
  }
};

const formatUserType = (_row, _col, value) => {
  if (!value) return "";
  if (value === "ADMIN" || value === "管理员" || value === "系统管理员") {
    return "系统管理员";
  }
  if (value === "USER" || value === "普通用户") {
    return "普通用户";
  }
  return value;
};

// 时间格式化：保留到天
const formatDatetime = (_row, _col, value) => {
  if (!value) return "";
  // value 可能是 "2025-10-27T16:11:20.360522"
  const str = String(value);
  // 取前 10 位：2025-10-27
  return str.substring(0, 10);
};


// 打开编辑弹窗
const openEdit = (row) => {
  editForm.value = {
    id: row.id,
    username: row.username,
    userType: row.userType,
    realName: row.realName || "",
    phone: row.phone || "",
    userProfile: row.userProfile || "",
    password: "" // 新密码留空
  };
  editDialogVisible.value = true;
};

// 保存编辑
const handleSaveEdit = async () => {
  try {
    const payload = {
      phone: editForm.value.phone,
      userProfile: editForm.value.userProfile,
      realName: editForm.value.realName
    };

    if (editForm.value.password) {
      payload.password = editForm.value.password;
    }

    const res = await axios.put(`/users/${editForm.value.id}`, payload);
    if (res.data.success) {
      ElMessage.success("用户信息已更新");
      editDialogVisible.value = false;
      await fetchUsers(); // 重新刷新列表
    } else {
      ElMessage.error(res.data.message || "更新失败");
    }
  } catch (e) {
    ElMessage.error("更新失败：" + (e.response?.data?.message || e.message));
  }
};

onMounted(() => {
  fetchUsers();
});
</script>

<style scoped>
.all-users-page {
  width: 100%;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

h2 {
  margin: 0;
}
</style>
