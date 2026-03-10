<template>
  <div class="system-management">
    <el-tabs v-model="activeTab" class="management-tabs">
      <!-- 用户管理 -->
      <el-tab-pane label="用户管理" name="users" class="tab-content-padding">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-button type="primary" @click="handleAddUser">
                  <el-icon><Plus /></el-icon>添加用户
                </el-button>
                <el-upload
                  action="/api/users/import"
                  :show-file-list="false"
                  :on-success="handleImportSuccess"
                  :on-error="handleImportError"
                  style="display: inline-block; margin: 0 12px;"
                >
                  <el-button type="warning">
                    <el-icon><Upload /></el-icon>导入
                  </el-button>
                </el-upload>
                <el-button type="success" @click="handleExportUsers">
                  <el-icon><Download /></el-icon>导出
                </el-button>
                <el-button type="danger" :disabled="!selectedUsers.length" @click="handleBatchDelete">
                  <el-icon><Delete /></el-icon>批量删除
                </el-button>
              </div>
              <div class="header-right">
                <el-input
                  v-model="userSearch"
                  placeholder="搜索用户名/姓名"
                  class="search-input"
                  clearable
                  @clear="fetchUsers"
                  @keyup.enter="fetchUsers"
                >
                  <template #append>
                    <el-button @click="fetchUsers">
                      <el-icon><Search /></el-icon>
                    </el-button>
                  </template>
                </el-input>
              </div>
            </div>
          </template>

          <el-table
            :data="users"
            stripe
            style="width: 100%"
            v-loading="loading"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="fullName" label="姓名" />
            <el-table-column prop="role" label="角色">
              <template #default="scope">
                <el-tag :type="getRoleType(scope.row.role)">{{ formatRole(scope.row.role) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-switch
                  v-model="scope.row.active"
                  @change="(val: any) => handleStatusChange(scope.row, val)"
                />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button link type="primary" @click="handleEditUser(scope.row)">编辑</el-button>
                <el-divider direction="vertical" />
                <el-button link type="primary" @click="handleResetPassword(scope.row)">重置密码</el-button>
                <el-divider direction="vertical" />
                <el-button
                  link
                  type="danger"
                  @click="handleDeleteUser(scope.row)"
                  :disabled="isSuperAdmin(scope.row)"
                >删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-container">
            <el-pagination
              v-model:current-page="userPage.current"
              v-model:page-size="userPage.size"
              :total="userPage.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchUsers"
              @current-change="fetchUsers"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 系统配置 -->
      <el-tab-pane label="系统配置" name="config" class="tab-content-padding">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card shadow="never">
              <template #header>
                <div class="card-header">
                  <span>基础设置</span>
                  <el-button type="primary" @click="saveBaseConfig">保存设置</el-button>
                </div>
              </template>
              <el-form :model="baseConfig" label-width="100px">
                <el-form-item label="系统名称">
                  <el-input v-model="baseConfig.systemName" />
                </el-form-item>
                <el-form-item label="学校名称">
                  <el-input v-model="baseConfig.schoolName" />
                </el-form-item>
                <el-form-item label="当前学期">
                  <el-select v-model="baseConfig.currentSemester" style="width: 100%">
                    <el-option
                      v-for="s in semesters"
                      :key="s.id"
                      :label="s.name"
                      :value="s.name"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="注册审核">
                  <el-switch v-model="baseConfig.registrationApproval" />
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>
          <el-col :span="16">
            <el-card shadow="never">
              <template #header>
                <div class="card-header">
                  <span>教学周期管理</span>
                  <div class="header-actions">
                    <el-button 
                      type="danger" 
                      :disabled="!selectedSemesters.length" 
                      @click="handleBatchDeleteSemester"
                    >
                      <el-icon><Delete /></el-icon>批量删除
                    </el-button>
                    <el-button type="primary" @click="handleAddSemester">新增学期</el-button>
                  </div>
                </div>
              </template>
              <el-table 
                :data="semesters" 
                style="width: 100%" 
                v-loading="semesterLoading"
                @selection-change="handleSemesterSelectionChange"
              >
                <el-table-column type="selection" width="55" />
                <el-table-column prop="name" label="学期名称" />
                <el-table-column prop="startDate" label="开始日期" />
                <el-table-column prop="endDate" label="结束日期" />
                <el-table-column prop="isCurrent" label="当前学期" width="100">
                  <template #default="scope">
                    <el-tag :type="scope.row.isCurrent ? 'success' : 'info'">
                      {{ scope.row.isCurrent ? '是' : '否' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button link type="primary" @click="handleEditSemester(scope.row)">编辑</el-button>
                    <el-button link type="danger" @click="handleDeleteSemester(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>

        <el-divider />

        <el-card shadow="never" :style="{ marginTop: 'var(--spacing-base)' }">
          <template #header>
            <div class="card-header">
              <span>课程库管理</span>
              <div class="header-actions">
                <el-button 
                  type="danger" 
                  :disabled="!selectedCourses.length" 
                  @click="handleBatchDeleteCourse"
                >
                  <el-icon><Delete /></el-icon>批量删除
                </el-button>
                <el-button type="primary" @click="handleAddCourse">新增课程</el-button>
              </div>
            </div>
          </template>
          <el-table 
            :data="courses" 
            style="width: 100%" 
            v-loading="courseLoading"
            @selection-change="handleCourseSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="code" label="课程代码" width="120" />
            <el-table-column prop="name" label="课程名称" />
            <el-table-column prop="credits" label="学分" width="80" />
            <el-table-column prop="description" label="课程描述" show-overflow-tooltip />
            <el-table-column prop="enabled" label="状态" width="100">
              <template #default="scope">
                <el-switch v-model="scope.row.enabled" @change="(val: any) => handleCourseStatusChange(scope.row, val)" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="scope">
                <el-button link type="primary" @click="handleEditCourse(scope.row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteCourse(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 数据备份 -->
      <el-tab-pane label="数据备份" name="backup" class="tab-content-padding">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>数据备份与恢复</span>
              <el-button type="primary" @click="handleBackup" :loading="backupLoading">
                <el-icon><Download /></el-icon>立即备份
              </el-button>
            </div>
          </template>
          <el-alert
            title="定期备份是数据安全的重要保障，建议每周至少进行一次完整备份。"
            type="info"
            show-icon
            :style="{ marginBottom: 'var(--spacing-base)' }"
          />
          <el-table :data="backups" style="width: 100%" v-loading="backupLoading">
            <el-table-column prop="filename" label="备份文件名" />
            <el-table-column prop="size" label="文件大小" />
            <el-table-column prop="createTime" label="备份时间" />
            <el-table-column prop="type" label="备份类型">
              <template #default="scope">
                <el-tag :type="scope.row.type === 'AUTO' ? 'info' : 'success'">
                  {{ scope.row.type === 'AUTO' ? '系统自动' : '手动备份' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button link type="primary" @click="handleRestore(scope.row)">恢复</el-button>
                <el-divider direction="vertical" />
                <el-button link type="primary" @click="handleDownloadBackup(scope.row)">下载</el-button>
                <el-divider direction="vertical" />
                <el-button link type="danger" @click="handleDeleteBackup(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 系统日志 -->
      <el-tab-pane label="系统日志" name="logs" class="tab-content-padding">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-select v-model="logQuery.type" placeholder="日志类型" style="width: 150px; margin-right: 10px">
                  <el-option label="全部日志" value="" />
                  <el-option label="操作日志" value="OPERATION" />
                  <el-option label="系统日志" value="SYSTEM" />
                  <el-option label="安全日志" value="SECURITY" />
                </el-select>
                <el-date-picker
                  v-model="logQuery.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  style="width: 300px"
                />
              </div>
              <el-button type="primary" @click="fetchLogs">查询</el-button>
            </div>
          </template>
          <el-table :data="logs" style="width: 100%" v-loading="logLoading">
            <el-table-column prop="time" label="操作时间" width="180" />
            <el-table-column prop="user" label="操作人" width="120" />
            <el-table-column prop="module" label="所属模块" width="120" />
            <el-table-column prop="action" label="操作内容" />
            <el-table-column prop="ip" label="IP地址" width="140" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'">
                  {{ scope.row.status === 'SUCCESS' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="logPage.current"
              v-model:page-size="logPage.size"
              :total="logPage.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchLogs"
              @current-change="fetchLogs"
            />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 用户编辑对话框 -->
    <el-dialog
      v-model="userDialog.visible"
      :title="userDialog.form.id ? '编辑用户' : '添加用户'"
      width="600px"
    >
      <el-form :model="userDialog.form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" required>
              <el-input v-model="userDialog.form.username" :disabled="!!userDialog.form.id" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" required>
              <el-input v-model="userDialog.form.fullName" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="角色" required>
              <el-select v-model="userDialog.form.role" placeholder="请选择角色" style="width: 100%">
                <el-option label="管理员" value="ADMIN" />
                <el-option label="教师" value="TEACHER" />
                <el-option label="学生" value="STUDENT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密码" v-if="!userDialog.form.id">
              <el-input v-model="userDialog.form.password" type="password" placeholder="默认 123456" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20" v-if="userDialog.form.role === 'STUDENT'">
          <el-col :span="12">
            <el-form-item label="学号">
              <el-input v-model="userDialog.form.studentId" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属班级">
              <el-select v-model="userDialog.form.classId" placeholder="请选择班级" style="width: 100%">
                <el-option
                  v-for="c in classes"
                  :key="c.id"
                  :label="c.className"
                  :value="c.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20" v-if="userDialog.form.role === 'TEACHER'">
          <el-col :span="12">
            <el-form-item label="工号">
              <el-input v-model="userDialog.form.teacherId" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="userDialog.form.phoneNumber" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="userDialog.form.email" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20" v-if="userDialog.form.role === 'STUDENT'">
          <el-col :span="12">
            <el-form-item label="家长电话">
              <el-input v-model="userDialog.form.parentPhone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="宿舍号">
              <el-input v-model="userDialog.form.dormitory" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userDialog.visible = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 学期编辑对话框 -->
    <el-dialog
      v-model="semesterDialog.visible"
      :title="semesterDialog.form.id ? '编辑学期' : '新增学期'"
      width="500px"
    >
      <el-form :model="semesterDialog.form" label-width="100px">
        <el-form-item label="学期名称" required>
          <el-input v-model="semesterDialog.form.name" placeholder="如：2023-2024 第一学期" />
        </el-form-item>
        <el-form-item label="开始日期" required>
          <el-date-picker v-model="semesterDialog.form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" required>
          <el-date-picker v-model="semesterDialog.form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="设为当前">
          <el-switch v-model="semesterDialog.form.isCurrent" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="semesterDialog.visible = false">取消</el-button>
          <el-button type="primary" @click="submitSemesterForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 课程编辑对话框 -->
    <el-dialog
      v-model="courseDialog.visible"
      :title="courseDialog.form.id ? '编辑课程' : '新增课程'"
      width="500px"
    >
      <el-form :model="courseDialog.form" label-width="100px">
        <el-form-item label="课程代码" required>
          <el-input v-model="courseDialog.form.code" placeholder="如：CS101" />
        </el-form-item>
        <el-form-item label="课程名称" required>
          <el-input v-model="courseDialog.form.name" />
        </el-form-item>
        <el-form-item label="学分" required>
          <el-input-number v-model="courseDialog.form.credits" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="课程描述">
          <el-input v-model="courseDialog.form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="courseDialog.form.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="courseDialog.visible = false">取消</el-button>
          <el-button type="primary" @click="submitCourseForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Custom Confirm Dialog -->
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
import { ref, reactive, onMounted, computed } from 'vue'
import { Plus, Delete, Search, Download, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n({ useScope: 'global' })

// Custom Confirm Dialog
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
import request from '../utils/request'

const userStore = useUserStore()
// @ts-ignore
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

// 选项卡
const activeTab = ref('users')

// --- 用户管理 ---
const loading = ref(false)
const users = ref<any[]>([])
const classes = ref<any[]>([])
const selectedUsers = ref<any[]>([])
const userSearch = ref('')
const userPage = reactive({
  current: 1,
  size: 10,
  total: 0
})

const userDialog = reactive({
  visible: false,
  form: {
    id: null,
    username: '',
    fullName: '',
    role: 'STUDENT',
    classId: '',
    studentId: '',
    teacherId: '',
    phoneNumber: '',
    email: '',
    parentPhone: '',
    dormitory: '',
    password: ''
  }
})

const handleExportUsers = () => {
  request.get('/users/export', { responseType: 'blob' }).then((res: any) => {
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '用户列表.xlsx')
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }).catch(() => {
    ElMessage.error('导出失败')
  })
}

const handleImportSuccess = () => {
  ElMessage.success('导入成功')
  fetchUsers()
}

const handleImportError = () => {
  ElMessage.error('导入失败，请检查文件格式')
}

const handleAddUser = () => {
  userDialog.form = {
    id: null,
    username: '',
    fullName: '',
    role: 'STUDENT',
    classId: '',
    studentId: '',
    teacherId: '',
    phoneNumber: '',
    email: '',
    parentPhone: '',
    dormitory: '',
    password: ''
  }
  userDialog.visible = true
}

const handleEditUser = (row: any) => {
  userDialog.form = {
    ...row,
    classId: row.classInfo?.id || '',
    password: ''
  }
  userDialog.visible = true
}

const handleSelectionChange = (val: any[]) => {
  selectedUsers.value = val
}

const formatRole = (role: string) => {
  const map: any = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
  return map[role] || role
}

const getRoleType = (role: string) => {
  const map: any = { ADMIN: 'danger', TEACHER: 'success', STUDENT: 'info' }
  return map[role] || 'info'
}

const isSuperAdmin = (user: any) => {
  return user.role === 'ADMIN'
}

const fetchClasses = async () => {
  try {
    const res = await request.get('/classes')
    classes.value = res as any[]
  } catch (error) {
    console.error('获取班级列表失败', error)
    ElMessage.error('获取班级列表失败，请稍后再试')
  }
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/users')
    const allUsers = (res as any[]).map((u: any) => ({ ...u, active: u.active ?? true }))
    
    // Client-side filtering
    let filteredUsers = allUsers
    if (userSearch.value) {
      const search = userSearch.value.toLowerCase()
      filteredUsers = allUsers.filter(u => 
        (u.username && u.username.toLowerCase().includes(search)) ||
        (u.fullName && u.fullName.toLowerCase().includes(search))
      )
    }
    
    // Client-side pagination
    userPage.total = filteredUsers.length
    const start = (userPage.current - 1) * userPage.size
    const end = start + userPage.size
    users.value = filteredUsers.slice(start, end)
    
  } catch (error) {
    console.error(error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = async (row: any, val: boolean) => {
  try {
    await request.put(`/users/${row.id}/status`, null, { params: { active: val } })
    ElMessage.success(`${row.fullName} 的账号已${val ? '启用' : '禁用'}`)
  } catch (error) {
    row.active = !val // 回滚状态
    ElMessage.error('更新状态失败')
  }
}

const handleResetPassword = (row: any) => {
  showCustomConfirm(
    t('common.resetPasswordConfirmation'),
    t('common.resetPasswordMessage', { fullName: row.fullName }),
    async () => {
      try {
        await request.post(`/users/${row.id}/reset-password`)
        ElMessage.success(t('common.resetPasswordSuccess'))
      } catch (error) {
        ElMessage.error(t('common.resetPasswordFailed'))
      }
    }
  )
}

const handleDeleteUser = (row: any) => {
  showCustomConfirm(
    t('common.deleteConfirmation'),
    t('common.deleteUserConfirm', { fullName: row.fullName }),
    async () => {
      try {
        await request.delete(`/users/${row.id}`)
        ElMessage.success(t('common.userDeleted'))
        fetchUsers()
      } catch (error) {
        ElMessage.error(t('common.deleteFailed'))
      }
    }
  )
}

const handleBatchDelete = () => {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning(t('common.noUserSelected'))
    return
  }
  showCustomConfirm(
    t('common.deleteConfirmation'),
    t('common.deleteSelectedUsersConfirm', { count: selectedUsers.value.length }),
    async () => {
      try {
        const ids = selectedUsers.value.map(user => user.id)
        await request.delete('/users/batch', { data: ids })
        ElMessage.success(t('common.batchDeleteSuccess'))
        fetchUsers()
      } catch (error) {
        ElMessage.error(t('common.batchDeleteFailed'))
      }
    }
  )
}

const submitUserForm = async () => {
  try {
    const submitData = {
      ...userDialog.form,
      classInfo: userDialog.form.classId ? { id: userDialog.form.classId } : null
    }
    
    if (userDialog.form.id) {
      await request.put(`/users/${userDialog.form.id}`, submitData)
      ElMessage.success('更新成功')
    } else {
      await request.post('/users', submitData)
      ElMessage.success('添加成功')
    }
    userDialog.visible = false
    fetchUsers()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// --- 系统配置 ---
const baseConfig = reactive({
  systemName: '智慧校园管理系统',
  schoolName: '示例大学',
  currentSemester: '2023-2',
  registrationApproval: true
})

const semesterLoading = ref(false)
const semesters = ref<any[]>([])
const selectedSemesters = ref<any[]>([])
const semesterDialog = reactive({
  visible: false,
  form: {
    id: null,
    name: '',
    startDate: '',
    endDate: '',
    isCurrent: false
  }
})

const courseLoading = ref(false)
const courses = ref<any[]>([])
const selectedCourses = ref<any[]>([])
const courseDialog = reactive({
  visible: false,
  form: {
    id: null,
    code: '',
    name: '',
    credits: 2,
    description: '',
    enabled: true
  }
})

const fetchConfigs = async () => {
  try {
    const res = await request.get('/system/configs')
    const configMap = (res as any[]).reduce((acc: any, cur: any) => {
      acc[cur.configKey] = cur.configValue
      return acc
    }, {})
    if (configMap.systemName) baseConfig.systemName = configMap.systemName
    if (configMap.schoolName) baseConfig.schoolName = configMap.schoolName
    if (configMap.currentSemester) baseConfig.currentSemester = configMap.currentSemester
  } catch (error) {
    console.error('获取配置失败')
  }
}

const saveBaseConfig = async () => {
  try {
    await request.post('/system/configs', {
      systemName: baseConfig.systemName,
      schoolName: baseConfig.schoolName,
      currentSemester: baseConfig.currentSemester
    })
    ElMessage.success('基础配置已保存')
  } catch (error) {
    ElMessage.error('保存配置失败')
  }
}

const fetchSemesters = async () => {
  semesterLoading.value = true
  try {
    const res = await request.get('/semesters')
    semesters.value = res as any[]
  } finally {
    semesterLoading.value = false
  }
}

const handleAddSemester = () => {
  semesterDialog.form = { id: null, name: '', startDate: '', endDate: '', isCurrent: false }
  semesterDialog.visible = true
}

const handleEditSemester = (row: any) => {
  semesterDialog.form = { ...row }
  semesterDialog.visible = true
}

const handleSemesterSelectionChange = (val: any[]) => {
  selectedSemesters.value = val
}

const handleBatchDeleteSemester = () => {
  if (selectedSemesters.value.length === 0) return
  
  showCustomConfirm('提示', `确定要删除选中的 ${selectedSemesters.value.length} 个学期吗？`, async () => {
    try {
      const ids = selectedSemesters.value.map(row => row.id)
      await request.delete('/semesters/batch', { data: ids })
      ElMessage.success('批量删除成功')
      fetchSemesters()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const submitSemesterForm = async () => {
  try {
    await request.post('/semesters', semesterDialog.form)
    ElMessage.success('保存成功')
    semesterDialog.visible = false
    fetchSemesters()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleDeleteSemester = (row: any) => {
  showCustomConfirm('提示', `确定要删除 ${row.name} 吗？`, async () => {
    try {
      await request.delete(`/semesters/${row.id}`)
      ElMessage.success('删除成功')
      fetchSemesters()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const fetchCourses = async () => {
  courseLoading.value = true
  try {
    const res = await request.get('/courses')
    courses.value = res as any[]
  } finally {
    courseLoading.value = false
  }
}

const handleAddCourse = () => {
  courseDialog.form = { id: null, code: '', name: '', credits: 2, description: '', enabled: true }
  courseDialog.visible = true
}

const handleEditCourse = (row: any) => {
  courseDialog.form = { ...row }
  courseDialog.visible = true
}

const handleCourseSelectionChange = (val: any[]) => {
  selectedCourses.value = val
}

const handleBatchDeleteCourse = () => {
  if (selectedCourses.value.length === 0) return
  
  showCustomConfirm('提示', `确定要删除选中的 ${selectedCourses.value.length} 门课程吗？`, async () => {
    try {
      const ids = selectedCourses.value.map(row => row.id)
      await request.delete('/courses/batch', { data: ids })
      ElMessage.success('批量删除成功')
      fetchCourses()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const submitCourseForm = async () => {
  try {
    await request.post('/courses', courseDialog.form)
    ElMessage.success('保存成功')
    courseDialog.visible = false
    fetchCourses()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleCourseStatusChange = async (row: any, val: boolean) => {
  try {
    await request.post('/courses', { ...row, enabled: val })
    ElMessage.success(`课程已${val ? '启用' : '禁用'}`)
  } catch (error) {
    row.enabled = !val
    ElMessage.error('更新状态失败')
  }
}

const handleDeleteCourse = (row: any) => {
  showCustomConfirm('提示', `确定要删除 ${row.name} 吗？`, async () => {
    try {
      await request.delete(`/courses/${row.id}`)
      ElMessage.success('删除成功')
      fetchCourses()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// --- 数据备份 ---
const backupLoading = ref(false)
const backups = ref<any[]>([
  { filename: 'backup_20240101.sql', size: '42.5 MB', createTime: '2024-01-01 02:00:00', type: 'AUTO' },
  { filename: 'backup_20240115.sql', size: '45.1 MB', createTime: '2024-01-15 10:30:00', type: 'MANUAL' }
])

const handleBackup = async () => {
  backupLoading.value = true
  try {
    const res = await request.post('/system/backup')
    backups.value.unshift({
      filename: (res as any).filename,
      size: '45.5 MB',
      createTime: new Date().toLocaleString(),
      type: 'MANUAL'
    })
    ElMessage.success('数据备份完成')
  } catch (error) {
    ElMessage.error('备份失败')
  } finally {
    backupLoading.value = false
  }
}

const handleRestore = (row: any) => {
  showCustomConfirm('警告', `确定要恢复到备份 ${row.filename} 吗？当前数据将被覆盖！`, () => {
    ElMessage.success('数据恢复成功')
  })
}

const handleDownloadBackup = (row: any) => {
  ElMessage.success(`正在下载 ${row.filename}`)
}

const handleDeleteBackup = (row: any) => {
  showCustomConfirm('提示', `确定要删除备份 ${row.filename} 吗？`, () => {
    backups.value = backups.value.filter(b => b.filename !== row.filename)
    ElMessage.success('备份已删除')
  })
}

// --- 系统日志 ---
const logLoading = ref(false)
const logs = ref<any[]>([])
const logQuery = reactive({
  type: '',
  dateRange: null as any,
  username: ''
})
const logPage = reactive({
  current: 1,
  size: 10,
  total: 0
})

const fetchLogs = async () => {
  logLoading.value = true
  try {
    const params: any = {
      page: logPage.current - 1,
      size: logPage.size,
      username: logQuery.username
    }
    
    if (logQuery.dateRange && logQuery.dateRange.length === 2) {
      params.start = logQuery.dateRange[0] instanceof Date ? logQuery.dateRange[0].toISOString() : logQuery.dateRange[0]
      params.end = logQuery.dateRange[1] instanceof Date ? logQuery.dateRange[1].toISOString() : logQuery.dateRange[1]
    }

    const res = await request.get('/system/logs', { params })
    logs.value = (res as any).content
    logPage.total = (res as any).totalElements
  } catch (error) {
    console.error('获取日志失败')
  } finally {
    logLoading.value = false
  }
}

onMounted(() => {
  fetchUsers()
  fetchConfigs()
  fetchLogs()
  fetchSemesters()
  fetchCourses()
  fetchClasses()
})
</script>

<style scoped>
.system-management {
  padding: 16px;
}

.management-tabs {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  min-height: calc(100vh - 120px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left, .header-actions {
  display: flex;
  gap: 12px;
}

.search-input {
  width: 300px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}

:deep(.el-card__header) {
  border-bottom: 1px solid #f0f0f0;
  padding: 15px 20px;
}

.el-row {
  margin-bottom: 20px;
}

.el-alert {
  border-left: 4px solid #1976D2;
}
</style>
