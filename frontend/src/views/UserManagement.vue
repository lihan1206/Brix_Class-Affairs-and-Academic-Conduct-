<template>
  <div class="user-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <div class="header-actions">
            <el-upload
              action="/api/users/import"
              :show-file-list="false"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              style="display: inline-block; margin-right: 12px;"
            >
              <el-button type="warning" :icon="Upload">导入</el-button>
            </el-upload>
            <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
            <el-button type="danger" :icon="Delete" @click="handleBatchDelete" :disabled="!selectedRows.length">批量删除</el-button>
            <el-button type="primary" :icon="Plus" @click="handleAdd" style="margin-left: 12px;">添加用户</el-button>
          </div>
        </div>
      </template>

      <el-table :data="users" stripe style="width: 100%" v-loading="loading" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" v-if="isAdmin" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="fullName" label="姓名" min-width="120" />
        <el-table-column prop="role" label="角色" width="100">
           <template #default="scope">
             <el-tag :type="getRoleType(scope.row.role)">{{ formatRole(scope.row.role) }}</el-tag>
           </template>
        </el-table-column>
        <el-table-column prop="studentId" label="学号" min-width="120" />
        <el-table-column prop="teacherId" label="工号" min-width="120" />
        <el-table-column label="操作" width="160" fixed="right" v-if="isAdmin">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-if="scope.row.username !== 'admin'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '添加用户'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" :required="!form.id">
          <el-input v-model="form.password" type="password" placeholder="若不修改请留空" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.fullName" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="学生" value="STUDENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="学号" v-if="form.role === 'STUDENT'">
          <el-input v-model="form.studentId" />
        </el-form-item>
        <el-form-item label="工号" v-if="form.role === 'TEACHER'">
          <el-input v-model="form.teacherId" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <CustomConfirmDialog
      :visible="customConfirmDialog.visible"
      :title="customConfirmDialog.title"
      :message="customConfirmDialog.message"
      @update:visible="customConfirmDialog.visible = $event"
      @confirm="handleCustomConfirm"
      @cancel="handleCustomCancel"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue'
import { Plus, Delete, Download, Upload } from '@element-plus/icons-vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const customConfirmDialog = reactive({
  visible: false,
  title: '',
  message: '',
  onConfirm: () => {},
  onCancel: () => {}
})

const showCustomConfirm = (title: string, message: string, onConfirm: () => void, onCancel: () => void = () => {}) => {
  customConfirmDialog.title = title
  customConfirmDialog.message = message
  customConfirmDialog.onConfirm = onConfirm
  customConfirmDialog.onCancel = onCancel
  customConfirmDialog.visible = true
}

const handleCustomConfirm = () => {
  customConfirmDialog.onConfirm()
  customConfirmDialog.visible = false
}

const handleCustomCancel = () => {
  customConfirmDialog.onCancel()
  customConfirmDialog.visible = false
}

const loading = ref(false)
const users = ref<any[]>([])
const selectedRows = ref<any[]>([])
const dialogVisible = ref(false)
const form = ref<any>({
  id: null,
  username: '',
  password: '',
  fullName: '',
  role: 'STUDENT',
  studentId: '',
  teacherId: ''
})

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/users')
    users.value = res as any[]
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (val: any[]) => {
  selectedRows.value = val
}

const handleBatchDelete = () => {
  if (!selectedRows.value.length) return
  showCustomConfirm('警告', `确定要删除选中的 ${selectedRows.value.length} 个用户吗？`, async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      await request.delete('/users/batch', { data: ids })
      ElMessage.success('批量删除成功')
      fetchUsers()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const handleImportSuccess = () => {
  ElMessage.success('导入成功')
  fetchUsers()
}

const handleImportError = () => {
  ElMessage.error('导入失败，请检查文件格式')
}

const handleExport = () => {
  const token = userStore.token;
  const url = `${request.defaults.baseURL}/users/export?token=${token}`;
  window.open(url, '_blank');
}

const handleAdd = () => {
  form.value = {
    id: null,
    username: '',
    password: '',
    fullName: '',
    role: 'STUDENT',
    studentId: '',
    teacherId: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  form.value = { ...row, password: '' } // Don't show password
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  showCustomConfirm('提示', '确定要删除该用户吗？', async () => {
    try {
      await request.delete(`/users/${row.id}`)
      ElMessage.success('删除成功')
      fetchUsers()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  if (!form.value.username || !form.value.fullName || !form.value.role) {
    ElMessage.warning('请填写必填项')
    return
  }
  if (!form.value.id && !form.value.password) {
     ElMessage.warning('新建用户必须设置密码')
     return
  }

  try {
    if (form.value.id) {
      await request.put(`/users/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/users', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchUsers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const formatRole = (role: string) => {
  const map: Record<string, string> = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return map[role] || role
}

const getRoleType = (role: string) => {
  const map: Record<string, string> = {
    'ADMIN': 'danger',
    'TEACHER': 'warning',
    'STUDENT': 'success'
  }
  return map[role] || 'info'
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
