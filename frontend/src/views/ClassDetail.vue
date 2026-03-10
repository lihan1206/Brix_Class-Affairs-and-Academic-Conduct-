<template>
  <div class="class-detail">
    <!-- 顶部概览 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><InfoFilled /></el-icon> 班级基本信息</span>
              <el-button type="primary" size="small" @click="handleEditClass" v-if="isAdmin">编辑班级</el-button>
            </div>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="班级名称">{{ classInfo.className }}</el-descriptions-item>
            <el-descriptions-item label="专业">{{ classInfo.major }}</el-descriptions-item>
            <el-descriptions-item label="年级">{{ classInfo.gradeLevel }}</el-descriptions-item>
            <el-descriptions-item label="班主任">{{ classInfo.homeroomTeacher?.fullName }}</el-descriptions-item>
            <el-descriptions-item label="学生人数">{{ students.length }}</el-descriptions-item>
            <el-descriptions-item label="入学年份">{{ classInfo.enrollmentYear }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="committee-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><Avatar /></el-icon> 班委成员</span>
              <el-button type="primary" link @click="$router.push('/class-committee')">管理</el-button>
            </div>
          </template>
          <div class="committee-list">
            <div v-for="member in committees" :key="member.id" class="committee-item">
              <el-avatar :size="40" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <div class="member-info">
                <div class="member-name">{{ member.student?.fullName }}</div>
                <div class="member-position">{{ member.position }}</div>
              </div>
            </div>
            <el-empty v-if="committees.length === 0" description="暂无班委信息" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 成员列表与班会记录 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><User /></el-icon> 班级成员</span>
              <div class="search-bar">
                <el-input
                  v-model="studentSearch"
                  placeholder="搜索学生姓名/学号"
                  prefix-icon="Search"
                  clearable
                  style="width: 200px; margin-right: 10px;"
                />
                <el-button type="success" @click="exportAddressBook">导出通讯录</el-button>
              </div>
            </div>
          </template>
          <el-table :data="filteredStudents" stripe style="width: 100%">
            <el-table-column prop="studentId" label="学号" width="120" />
            <el-table-column prop="fullName" label="姓名" width="120" />
            <el-table-column prop="phoneNumber" label="手机号" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="dormitory" label="宿舍" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><Calendar /></el-icon> 班会记录</span>
              <el-button type="primary" link @click="$router.push('/class-meetings')">更多</el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="meeting in meetings"
              :key="meeting.id"
              :timestamp="formatDate(meeting.meetingTime)"
              placement="top"
            >
              <el-card shadow="hover" class="meeting-item" @click="viewMeeting(meeting)">
                <h4>{{ meeting.title }}</h4>
                <p>{{ meeting.location }}</p>
              </el-card>
            </el-timeline-item>
            <el-empty v-if="meetings.length === 0" description="暂无班会记录" :image-size="60" />
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑班级对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑班级信息">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="班级名称">
          <el-input v-model="editForm.className" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="editForm.major" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="editForm.gradeLevel" />
        </el-form-item>
        <el-form-item label="班主任">
          <el-select v-model="editForm.homeroomTeacher.id" placeholder="请选择班主任" filterable>
            <el-option v-for="teacher in teachers" :key="teacher.id" :label="teacher.fullName" :value="teacher.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveClassInfo">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { InfoFilled, Avatar, User, Calendar } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const classId = route.params.id
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const classInfo = ref<any>({})
const students = ref<any[]>([])
const committees = ref<any[]>([])
const meetings = ref<any[]>([])
const teachers = ref<any[]>([])
const studentSearch = ref('')
const editDialogVisible = ref(false)
const editForm = ref<any>({
  homeroomTeacher: { id: null }
})

const filteredStudents = computed(() => {
  if (!studentSearch.value) return students.value
  const search = studentSearch.value.toLowerCase()
  return students.value.filter(s => 
    s.fullName.toLowerCase().includes(search) || 
    s.studentId.toLowerCase().includes(search)
  )
})

const fetchData = async () => {
  try {
    const [info, studentsRes, committeesRes, meetingsRes] = await Promise.all([
      request.get(`/classes/${classId}`),
      request.get(`/users/class/${classId}`),
      request.get(`/class-committees/class/${classId}`),
      request.get(`/class-meetings/class/${classId}`)
    ])
    classInfo.value = info
    students.value = studentsRes as any[]
    committees.value = committeesRes as any[]
    meetings.value = meetingsRes as any[]
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const fetchTeachers = async () => {
  const res = await request.get('/users')
  teachers.value = (res as any).filter((u: any) => u.role === 'TEACHER' || u.role === 'ADMIN')
}

const handleEditClass = () => {
  editForm.value = JSON.parse(JSON.stringify(classInfo.value))
  if (!editForm.value.homeroomTeacher) editForm.value.homeroomTeacher = { id: null }
  editDialogVisible.value = true
}

const saveClassInfo = async () => {
  try {
    await request.put(`/classes/${classId}`, editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const exportAddressBook = () => {
  request.get(`/users/class/${classId}/export`, { responseType: 'blob' }).then((res: any) => {
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `${classInfo.value.className}通讯录.xlsx`)
    document.body.appendChild(link)
    link.click()
  }).catch(() => {
    ElMessage.error('导出失败')
  })
}

const viewMeeting = (_meeting: any) => {
  router.push('/class-meetings') // Simplified for now
}

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD')
}

onMounted(() => {
  fetchData()
  fetchTeachers()
})
</script>

<style scoped>
.class-detail {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.committee-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.committee-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  border-radius: 8px;
  transition: background-color 0.3s;
}
.committee-item:hover {
  background-color: #f5f7fa;
}
.member-info .member-name {
  font-weight: bold;
  font-size: 14px;
}
.member-info .member-position {
  font-size: 12px;
  color: #909399;
}
.search-bar {
  display: flex;
  align-items: center;
}
.meeting-item {
  cursor: pointer;
  margin-bottom: 10px;
}
.meeting-item h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
}
.meeting-item p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}
</style>
