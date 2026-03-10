<template>
  <div class="class-meetings">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>班会记录管理</span>
          <el-button type="primary" @click="handleAdd" v-if="canManage">新建班会</el-button>
        </div>
      </template>

      <div class="filter-container" style="margin-bottom: 20px;">
        <el-select v-model="selectedClassId" placeholder="请选择班级" @change="fetchMeetings" style="width: 200px; margin-right: 10px;" :disabled="userStore.user?.role === 'STUDENT' || !canManage">
          <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="filterMeetings"
        />
      </div>

      <el-table :data="filteredMeetings" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="meetingTime" label="时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.meetingTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="主题">
          <template #default="scope">
            <span v-if="scope.row.isImportant" style="color: red; font-weight: bold;">[重要] </span>
            {{ scope.row.title }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="150" />
        <el-table-column prop="host" label="主持人" width="120" />
        <el-table-column label="操作" width="180" v-if="canManage">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班会' : '新建班会'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="班级" required>
          <el-select v-model="form.classInfo.id" placeholder="请选择班级" :disabled="!!form.id">
            <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题" required>
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="时间" required>
          <el-date-picker v-model="form.meetingTime" type="datetime" placeholder="选择日期时间" value-format="YYYY-MM-DDTHH:mm:ss" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="主持人">
          <el-input v-model="form.host" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="重要事项">
          <el-switch v-model="form.isImportant" />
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
import { ref, onMounted, computed } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || '') || (userStore.user?.role === 'STUDENT' && userStore.user?.committeeMember))

const customConfirmDialog = ref({
  visible: false,
  title: '',
  message: ''
})

let confirmCallback: (() => void) | null = null
let cancelCallback: (() => void) | null = null

const showCustomConfirm = (title: string, message: string, onConfirm: () => void, onCancel: () => void = () => {}) => {
  customConfirmDialog.value = {
    visible: true,
    title,
    message
  }
  confirmCallback = onConfirm
  cancelCallback = onCancel
}

const handleCustomConfirm = () => {
  if (confirmCallback) confirmCallback()
  customConfirmDialog.value.visible = false
}

const handleCustomCancel = () => {
  if (cancelCallback) cancelCallback()
  customConfirmDialog.value.visible = false
}

const loading = ref(false)
const meetings = ref<any[]>([])
const classes = ref<any[]>([])
const selectedClassId = ref<number | null>(null)
const dateRange = ref<any>(null)
const dialogVisible = ref(false)

const form = ref<any>({
  id: null,
  classInfo: { id: null },
  title: '',
  meetingTime: '',
  location: '',
  host: '',
  content: '',
  isImportant: false
})

const fetchClasses = async () => {
  if (userStore.user?.role === 'STUDENT') {
    if (userStore.user.classInfo) {
      classes.value = [userStore.user.classInfo]
      selectedClassId.value = userStore.user.classInfo.id
      fetchMeetings()
    }
    return
  }

  try {
    const res = await request.get('/classes')
    classes.value = res as any[]
    if (classes.value.length > 0 && !selectedClassId.value) {
      selectedClassId.value = classes.value[0].id
      fetchMeetings()
    }
  } catch (error) {
    console.error(error)
  }
}

const fetchMeetings = async () => {
  if (!selectedClassId.value) return
  loading.value = true
  try {
    const res = await request.get(`/class-meetings/class/${selectedClassId.value}`)
    meetings.value = res as any[]
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const filteredMeetings = computed(() => {
  let data = meetings.value
  if (dateRange.value && dateRange.value.length === 2) {
    const start = dayjs(dateRange.value[0])
    const end = dayjs(dateRange.value[1])
    data = data.filter(item => {
      const time = dayjs(item.meetingTime)
      return time.isAfter(start) && time.isBefore(end.add(1, 'day'))
    })
  }
  return data
})

const filterMeetings = () => {
  // Triggered by date picker
}

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const handleAdd = () => {
  form.value = {
    id: null,
    classInfo: { id: selectedClassId.value },
    title: '',
    meetingTime: '',
    location: '',
    host: '',
    content: '',
    isImportant: false
  }
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  form.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  showCustomConfirm('提示', '确定要删除该会议记录吗？', async () => {
    try {
      await request.delete(`/class-meetings/${row.id}`)
      ElMessage.success('删除成功')
      fetchMeetings()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  if (!form.value.classInfo.id || !form.value.title || !form.value.meetingTime) {
    ElMessage.warning('请填写必填项')
    return
  }
  
  try {
    if (form.value.id) {
      await request.put(`/class-meetings/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/class-meetings', form.value)
      ElMessage.success('新建成功')
    }
    dialogVisible.value = false
    fetchMeetings()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchClasses()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
