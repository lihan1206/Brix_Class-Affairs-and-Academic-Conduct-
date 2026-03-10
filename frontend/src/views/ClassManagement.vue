<template>
  <div class="classes-container tab-content-padding">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title"><el-icon><Management /></el-icon> 班级管理</span>
          </div>
          <div class="header-actions">
            <el-upload
              v-if="isAdmin"
              action="/api/classes/import"
              :show-file-list="false"
              :on-success="handleImportSuccess"
              :on-error="handleImportError"
              style="display: inline-block;"
            >
              <el-button type="warning" :icon="Upload">导入</el-button>
            </el-upload>
            <el-button type="success" :icon="Download" @click="handleExport">导出</el-button>
            <el-button type="danger" :icon="Delete" @click="handleBatchDelete" :disabled="!selectedRows.length" v-if="isAdmin">批量删除</el-button>
            <el-button type="primary" :icon="Plus" @click="openDialog()" v-if="isAdmin">添加班级</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-section">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="班级名称">
            <el-input v-model="searchForm.className" placeholder="请输入班级名称" clearable @keyup.enter="fetchClasses" />
          </el-form-item>
          <el-form-item label="专业">
            <el-input v-model="searchForm.major" placeholder="请输入专业" clearable @keyup.enter="fetchClasses" />
          </el-form-item>
          <el-form-item label="年级">
            <el-input v-model="searchForm.gradeLevel" placeholder="请输入年级" clearable @keyup.enter="fetchClasses" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="fetchClasses">查询</el-button>
            <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格区域 -->
      <el-table
        v-loading="loading"
        :data="filteredClasses"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
        @row-click="goToDetail"
        row-class-name="clickable-row"
      >
        <el-table-column type="selection" width="55" v-if="isAdmin" />
        <el-table-column prop="className" label="班级名称" min-width="150" sortable />
        <el-table-column prop="major" label="专业" min-width="150" />
        <el-table-column prop="gradeLevel" label="年级" width="100" sortable />
        <el-table-column prop="homeroomTeacher.fullName" label="班主任" width="120" />
        <el-table-column prop="studentCount" label="学生数" width="100" sortable />
        <el-table-column label="操作" width="200" fixed="right" v-if="isAdmin">
          <template #default="scope">
            <el-button link type="primary" :icon="Edit" @click.stop="openDialog(scope.row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click.stop="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班级' : '添加班级'" width="500px">
      <el-form ref="classFormRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="form.major" placeholder="请输入专业" />
        </el-form-item>
        <el-form-item label="年级" prop="gradeLevel">
          <el-input v-model="form.gradeLevel" placeholder="请输入年级 (如: 2023)" />
        </el-form-item>
        <el-form-item label="入学年份" prop="enrollmentYear">
          <el-input-number v-model="form.enrollmentYear" :min="2000" :max="2100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="班主任" prop="homeroomTeacher.id">
          <el-select v-model="form.homeroomTeacher.id" placeholder="请选择班主任" filterable style="width: 100%">
            <el-option v-for="teacher in teachers" :key="teacher.id" :label="teacher.fullName" :value="teacher.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确认</el-button>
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
import { ref, onMounted, computed, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Search, Refresh, Edit, Delete, Download, Management, Upload } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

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

const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const loading = ref(false)
const classes = ref<any[]>([])
const teachers = ref<any[]>([])
const selectedRows = ref<any[]>([])
const dialogVisible = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = ref({
  className: '',
  major: '',
  gradeLevel: ''
})

const form = ref<any>({
  id: null,
  className: '',
  major: '',
  gradeLevel: '',
  enrollmentYear: new Date().getFullYear(),
  homeroomTeacher: { id: null }
})

const rules = {
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  gradeLevel: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

const filteredClasses = computed(() => {
  let result = classes.value
  if (searchForm.value.className) {
    result = result.filter(c => c.className.toLowerCase().includes(searchForm.value.className.toLowerCase()))
  }
  if (searchForm.value.major) {
    result = result.filter(c => c.major.toLowerCase().includes(searchForm.value.major.toLowerCase()))
  }
  if (searchForm.value.gradeLevel) {
    result = result.filter(c => c.gradeLevel.toLowerCase().includes(searchForm.value.gradeLevel.toLowerCase()))
  }
  total.value = result.length
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return result.slice(start, end)
})

const fetchClasses = async () => {
  loading.value = true
  try {
    const res = await request.get('/classes')
    // Here we assume the backend might not have studentCount yet, so we'll fetch it if needed or mock
    // For now, let's assume we'll fix the backend soon.
    classes.value = res as any[]
    total.value = classes.value.length
  } catch (error) {
    ElMessage.error('加载班级列表失败')
  } finally {
    loading.value = false
  }
}

const fetchTeachers = async () => {
  const res = await request.get('/users')
  teachers.value = (res as any).filter((u: any) => u.role === 'TEACHER' || u.role === 'ADMIN')
}

const resetSearch = () => {
  searchForm.value = {
    className: '',
    major: '',
    gradeLevel: ''
  }
  fetchClasses()
}

const handleSelectionChange = (val: any[]) => {
  selectedRows.value = val
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
}

const goToDetail = (row: any) => {
  router.push({ name: 'class-detail', params: { id: row.id } })
}

const openDialog = (row?: any) => {
  if (row) {
    form.value = JSON.parse(JSON.stringify(row))
    if (!form.value.homeroomTeacher) {
      form.value.homeroomTeacher = { id: null }
    }
  } else {
    form.value = {
      id: null,
      className: '',
      major: '',
      gradeLevel: '',
      enrollmentYear: new Date().getFullYear(),
      homeroomTeacher: { id: null }
    }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await request.put(`/classes/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/classes', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchClasses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row: any) => {
  showCustomConfirm(
    t('common.deleteConfirmation'),
    t('common.deleteClassConfirm', { className: row.className }),
    async () => {
      try {
        await request.delete(`/classes/${row.id}`)
        ElMessage.success(t('common.deleteSuccess'))
        fetchClasses()
      } catch (error) {
        ElMessage.error(t('common.deleteFailed'))
      }
    }
  )
}



const handleImportSuccess = () => {
  ElMessage.success('导入成功')
  fetchClasses()
}

const handleImportError = () => {
  ElMessage.error('导入失败，请检查文件格式')
}

const handleBatchDelete = () => {
  if (!selectedRows.value.length) return
  showCustomConfirm(
    t('common.deleteConfirmation'),
    t('common.batchDeleteClassesConfirm', { count: selectedRows.value.length }),
    async () => {
      try {
        await Promise.all(selectedRows.value.map(row => request.delete(`/classes/${row.id}`)))
        ElMessage.success(t('common.batchDeleteSuccess'))
        fetchClasses()
      } catch (error) {
        ElMessage.error(t('common.batchDeleteFailed'))
      }
    }
  )
}

const handleExport = () => {
  const token = userStore.token;
  const url = `${request.defaults.baseURL}/classes/export?token=${token}`;
  window.open(url, '_blank');
}

onMounted(() => {
  fetchClasses()
  fetchTeachers()
})
</script>

<style scoped>
.classes-container {
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.header-actions :deep(.el-button) {
  margin-left: 0;
}
.header-left .title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}
.search-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
}
.search-form {
  margin-bottom: -18px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
:deep(.clickable-row) {
  cursor: pointer;
}
:deep(.clickable-row:hover) {
  background-color: #f5f7fa !important;
}
</style>
