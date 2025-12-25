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

        <el-divider content-position="left">修改密码</el-divider>

        <el-form-item label="旧密码">
          <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="修改密码时必填"
              show-password
          />
        </el-form-item>

        <el-form-item label="新密码">
          <el-input
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="留空则不修改密码"
              show-password
              :disabled="!passwordForm.oldPassword"
          />
        </el-form-item>

        <el-form-item label="确认新密码">
          <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
              :disabled="!passwordForm.newPassword"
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
import {ref, reactive, onMounted} from "vue";
import axios from "../axios";
import {ElMessage, ElMessageBox} from "element-plus";

const users = ref([]);
const loading = ref(false);

const editDialogVisible = ref(false);
const editForm = ref({
  id: null,
  username: "",
  userType: "",
  realName: "",
  phone: "",
  userProfile: ""
});

const originalEditForm = ref({});

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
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
    userProfile: row.userProfile || ""
  };
  originalEditForm.value = { ...editForm.value };
  passwordForm.oldPassword = '';
  passwordForm.newPassword = '';
  passwordForm.confirmPassword = '';
  editDialogVisible.value = true;
};

// 验证旧密码
const verifyOldPassword = async () => {
  try {
    const res = await axios.post(`/users/${editForm.value.id}/verify-password`, {
      oldPassword: passwordForm.oldPassword
    });
    return res.data.success;
  } catch (err) {
    return false;
  }
};

const hasPasswordChanges = () => {
  return passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword;
};

const validatePhone = (phone) => {
  if (phone && !/^1[3-9]\d{9}$/.test(phone)) {
    return false;
  }
  return true;
};

// 保存编辑
const handleSaveEdit = async () => {
  // 验证手机号格式
  if (!validatePhone(editForm.value.phone)) {
    ElMessage.error('请输入正确的手机号格式');
    return;
  }

  // 检查是否有密码修改
  if (hasPasswordChanges()) {
    if (!passwordForm.oldPassword) {
      ElMessage.error('请输入旧密码');
      return;
    }
    
    if (!passwordForm.newPassword) {
      ElMessage.error('请输入新密码');
      return;
    }
    
    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
      ElMessage.error('两次输入的新密码不一致');
      return;
    }

    const isOldPasswordValid = await verifyOldPassword();
    if (!isOldPasswordValid) {
      ElMessage.error('旧密码不正确');
      return;
    }
  }

  // 构建确认信息
  let confirmMessage = '确认要保存以下修改吗？\n';
  const changes = [];
  
  if (editForm.value.realName !== originalEditForm.value.realName) {
    changes.push(`姓名: ${originalEditForm.value.realName || '(空)'} → ${editForm.value.realName || '(空)'}`);
  }
  if (editForm.value.phone !== originalEditForm.value.phone) {
    changes.push(`手机号: ${originalEditForm.value.phone || '(空)'} → ${editForm.value.phone || '(空)'}`);
  }
  if (editForm.value.userProfile !== originalEditForm.value.userProfile) {
    changes.push('个人简介: 已修改');
  }
  if (passwordForm.newPassword) {
    changes.push('密码: 将被修改');
  }

  if (changes.length === 0) {
    ElMessage.info('没有需要保存的修改');
    return;
  }

  confirmMessage += changes.join('\n');

  // 弹窗确认
  try {
    await ElMessageBox.confirm(confirmMessage, '确认修改', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    });
  } catch {
    return;
  }

  try {
    const payload = {
      phone: editForm.value.phone,
      userProfile: editForm.value.userProfile,
      realName: editForm.value.realName
    };

    if (passwordForm.newPassword) {
      payload.password = passwordForm.newPassword;
    }

    const res = await axios.put(`/users/${editForm.value.id}`, payload);
    if (res.data.success) {
      ElMessage.success("用户信息已更新");
      editDialogVisible.value = false;
      await fetchUsers();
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
