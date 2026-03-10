<template>
  <div class="homework-container">
    <!-- 作业列表视图 -->
    <div v-if="!showDetail" class="list-view">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="header-left">
              <span class="title"><el-icon><Notebook /></el-icon> 作业管理</span>
            </div>
            <div class="header-actions">
              <el-button type="primary" :icon="Plus" @click="openCreateDialog" v-if="isTeacherOrAdmin">新建作业</el-button>
            </div>
          </div>
        </template>

        <!-- 筛选与搜索 -->
        <div class="filter-section">
          <el-form :inline="true" :model="listFilter" class="filter-form">
            <el-form-item label="班级">
              <el-select v-model="selectedClassId" placeholder="选择班级" @change="fetchHomework" style="width: 180px;">
                <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-radio-group v-model="listFilter.status" @change="fetchHomework">
                <el-radio-button label="ALL">全部</el-radio-button>
                <el-radio-button label="ONGOING">进行中</el-radio-button>
                <el-radio-button label="CLOSED">已截止</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-input v-model="listFilter.search" placeholder="搜索作业标题" prefix-icon="Search" clearable />
            </el-form-item>
          </el-form>
        </div>

        <!-- 作业列表表格 -->
        <el-table :data="filteredHomework" stripe style="width: 100%" v-loading="loading">
          <el-table-column prop="title" label="作业标题" min-width="200" />
          <el-table-column prop="subject" label="科目" min-width="120" />
          <el-table-column prop="deadline" label="截止日期" min-width="180">
            <template #default="scope">
              <span :class="{ 'text-danger': isOverdue(scope.row.deadline) }">
                {{ formatDate(scope.row.deadline) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="提交率" min-width="150">
            <template #default="scope">
              <div class="submission-rate">
                <el-progress 
                  :percentage="getSubmissionRate(scope.row)" 
                  :status="getSubmissionRate(scope.row) === 100 ? 'success' : ''"
                  :stroke-width="10"
                />
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusTag(scope.row)">{{ getStatusText(scope.row) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="我的提交" width="120" v-if="isStudent">
             <template #default="scope">
               <el-tag :type="getMySubmissionStatus(scope.row.id) === 'SUBMITTED' ? 'success' : 'info'">
                 {{ getMySubmissionStatus(scope.row.id) === 'SUBMITTED' ? '已提交' : '未提交' }}
               </el-tag>
             </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
              <el-button link type="primary" @click="viewHomeworkDetail(scope.row)" v-if="isTeacherOrAdmin">详情与批改</el-button>
              <el-button link type="primary" @click="openSubmissionDialog(scope.row)" v-if="isStudent" :disabled="isOverdue(scope.row.deadline)">
                 {{ getMySubmissionStatus(scope.row.id) === 'SUBMITTED' ? '修改提交' : '上传作业' }}
              </el-button>
              <el-button link type="danger" @click="handleDelete(scope.row)" v-if="isTeacherOrAdmin">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 作业详情与批改视图 -->
    <div v-else class="detail-view">
      <div class="page-header">
        <el-button :icon="ArrowLeft" @click="showDetail = false">返回列表</el-button>
        <h2 class="detail-title">{{ currentHomework.title }}</h2>
      </div>

      <el-row :gutter="20">
        <!-- 左侧：作业信息与学生列表 -->
        <el-col :span="10">
          <el-card shadow="hover" class="info-card">
            <template #header>
              <div class="card-header">
                <span><el-icon><InfoFilled /></el-icon> 作业信息</span>
                <el-tag :type="getStatusTag(currentHomework)">{{ getStatusText(currentHomework) }}</el-tag>
              </div>
            </template>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="科目">{{ currentHomework.subject }}</el-descriptions-item>
              <el-descriptions-item label="截止时间">{{ formatDate(currentHomework.deadline) }}</el-descriptions-item>
              <el-descriptions-item label="总分">{{ currentHomework.maxScore || 100 }}</el-descriptions-item>
              <el-descriptions-item label="描述">{{ currentHomework.description }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <el-card shadow="hover" style="margin-top: 20px;">
            <template #header>
              <div class="card-header">
                <span><el-icon><User /></el-icon> 学生提交列表</span>
                <el-input v-model="studentSearch" placeholder="搜索姓名/学号" size="small" style="width: 150px;" />
              </div>
            </template>
            <el-table 
              :data="filteredSubmissions" 
              stripe 
              highlight-current-row 
              @current-change="handleStudentSelect"
              max-height="500"
            >
              <el-table-column prop="fullName" label="姓名" width="100" />
              <el-table-column label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.submitted ? 'success' : 'info'" size="small">
                    {{ scope.row.submitted ? '已提交' : '未提交' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="score" label="分数" width="80">
                <template #default="scope">
                  <span :class="{ 'text-primary': scope.row.graded }">{{ scope.row.graded ? scope.row.score : '-' }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>

        <!-- 右侧：批改区域 -->
        <el-col :span="14">
          <el-card shadow="hover" class="grading-card" v-if="selectedStudent">
            <template #header>
              <div class="card-header">
                <span><el-icon><EditPen /></el-icon> 批改详情：{{ selectedStudent.fullName }}</span>
                <el-button type="primary" @click="saveGrade" :disabled="!selectedStudent.submitted">保存评分</el-button>
              </div>
            </template>
            
            <div v-if="selectedStudent.submitted" class="submission-content">
              <div class="content-section">
                <h4>提交内容：</h4>
                <div class="content-box">{{ selectedStudent.content || '无文字内容' }}</div>
              </div>
              <div class="file-section" v-if="selectedStudent.fileUrls">
                <h4>附件：</h4>
                <div v-for="(url, index) in selectedStudent.fileUrls.split(',')" :key="index" class="file-item">
                  <el-link type="primary" :href="url" target="_blank" :icon="Download">
                    下载附件 {{ Number(index) + 1 }}
                  </el-link>
                </div>
              </div>
              
              <el-divider />
              
              <div class="grading-form">
                <el-form label-position="top">
                  <el-form-item label="评分 (满分 {{ currentHomework.maxScore || 100 }})">
                    <el-input-number v-model="gradingForm.score" :min="0" :max="currentHomework.maxScore || 100" />
                  </el-form-item>
                  <el-form-item label="评语">
                    <el-input v-model="gradingForm.comment" type="textarea" :rows="4" placeholder="请输入评语..." />
                  </el-form-item>
                </el-form>
              </div>
            </div>
            <el-empty v-else description="该学生尚未提交作业" />
          </el-card>
          <el-card shadow="hover" v-else class="empty-grading">
            <el-empty description="请从左侧选择学生进行批改" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 发布/编辑作业弹窗 -->
    <el-dialog v-model="dialogVisible" :title="homeworkForm.id ? '编辑作业' : '发布新作业'" width="600px">
      <el-form :model="homeworkForm" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="homeworkForm.title" placeholder="如：Java集合框架练习" />
        </el-form-item>
        <el-form-item label="对应科目" prop="subject">
          <el-input v-model="homeworkForm.subject" placeholder="如：Java程序设计" />
        </el-form-item>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker
            v-model="homeworkForm.deadline"
            type="datetime"
            placeholder="选择日期时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="作业分值" prop="maxScore">
          <el-input-number v-model="homeworkForm.maxScore" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="作业描述" prop="description">
          <el-input v-model="homeworkForm.description" type="textarea" :rows="4" placeholder="请输入作业要求和描述..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确认发布</el-button>
      </template>
    </el-dialog>

    <!-- 学生提交作业弹窗 -->
    <el-dialog v-model="submissionDialogVisible" title="提交作业" width="600px">
      <div class="homework-info" style="margin-bottom: 20px; padding: 15px; background: #f5f7fa; border-radius: 4px;">
        <h4 style="margin-top: 0;">{{ currentHomework.title }}</h4>
        <p style="color: #666; font-size: 14px;">{{ currentHomework.description }}</p>
        <div style="font-size: 13px; color: #999; margin-top: 10px;">
          截止时间: {{ formatDate(currentHomework.deadline) }}
        </div>
      </div>
      
      <el-form :model="submissionForm" label-width="80px">
        <el-form-item label="作业内容" required>
          <el-input 
            v-model="submissionForm.content" 
            type="textarea" 
            :rows="6" 
            placeholder="请输入作业内容或答案..." 
          />
        </el-form-item>
        <el-form-item label="附件上传">
           <el-upload
             v-model:file-list="fileList"
             action="/api/files/upload"
             :headers="uploadHeaders"
             :on-success="handleUploadSuccess"
             :on-remove="handleUploadRemove"
             :before-remove="beforeRemove"
             :limit="3"
             :on-exceed="handleExceed"
             name="file"
           >
             <el-button type="primary">点击上传附件</el-button>
             <template #tip>
               <div class="el-upload__tip">
                 支持任意文件，单个文件不超过 10MB，最多上传 3 个文件
               </div>
             </template>
           </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHomework">提交</el-button>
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
import { Plus, Notebook, InfoFilled, User, ArrowLeft, EditPen, Download } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const isTeacherOrAdmin = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))
const isStudent = computed(() => userStore.user?.role === 'STUDENT')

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
const showDetail = ref(false)
const classes = ref<any[]>([])
const selectedClassId = ref<number | null>(null)
const homeworkList = ref<any[]>([])
const currentHomework = ref<any>(null)
const studentsSubmissions = ref<any[]>([])
const selectedStudent = ref<any>(null)
const studentSearch = ref('')
const mySubmissions = ref<Record<number, any>>({})

const listFilter = reactive({
  status: 'ALL',
  search: ''
})

const gradingForm = reactive({
  score: 0,
  comment: ''
})

const dialogVisible = ref(false)
const submissionDialogVisible = ref(false)
const homeworkForm = reactive({
  id: null,
  title: '',
  subject: '',
  deadline: '',
  maxScore: 100,
  description: '',
  classInfo: { id: null }
})

const submissionForm = reactive({
  content: '',
  fileUrls: ''
})

const fileList = ref<any[]>([])

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

const handleUploadSuccess = (response: any, uploadFile: any) => {
  // response is the URL string from backend
  if (typeof response === 'string') {
    // Update the file object with the returned URL
    uploadFile.url = response
    updateFileUrls()
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败，服务器响应格式错误')
  }
}

const handleUploadRemove = (_file: any) => {
  updateFileUrls()
}

const updateFileUrls = () => {
  // Extract URLs from fileList and join them
  const urls = fileList.value
    .map((f: any) => f.response || f.url) // f.response for new uploads, f.url for existing
    .filter((url: string) => url)
  submissionForm.fileUrls = urls.join(',')
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传 3 个文件')
}

const beforeRemove = (_uploadFile: any) => {
  return true // Can add confirmation dialog here if needed
}

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  subject: [{ required: true, message: '请输入科目', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

const filteredHomework = computed(() => {
  let list = homeworkList.value
  if (listFilter.status === 'ONGOING') {
    list = list.filter(h => dayjs(h.deadline).isAfter(dayjs()))
  } else if (listFilter.status === 'CLOSED') {
    list = list.filter(h => dayjs(h.deadline).isBefore(dayjs()))
  }
  if (listFilter.search) {
    list = list.filter(h => h.title.toLowerCase().includes(listFilter.search.toLowerCase()))
  }
  return list
})

const filteredSubmissions = computed(() => {
  if (!studentSearch.value) return studentsSubmissions.value
  const search = studentSearch.value.toLowerCase()
  return studentsSubmissions.value.filter(s => 
    s.fullName.toLowerCase().includes(search) || 
    s.studentId.toLowerCase().includes(search)
  )
})

const fetchClasses = async () => {
  const res = await request.get('/classes')
  classes.value = res as any[]
  if (classes.value.length > 0) {
    selectedClassId.value = classes.value[0].id
    fetchHomework()
  }
}

const fetchHomework = async () => {
  if (!selectedClassId.value && isTeacherOrAdmin.value) return
  loading.value = true
  try {
    // Teacher fetches by selected class, Student fetches by their own class
    const classId = isTeacherOrAdmin.value ? selectedClassId.value : userStore.user?.classInfo?.id
    if (!classId) {
       loading.value = false
       return
    }
    
    const res = await request.get(`/homework/class/${classId}`)
    homeworkList.value = res as any[]
    
    if (isStudent.value) {
      await fetchMySubmissions()
    }
  } catch (error) {
    ElMessage.error('获取作业列表失败')
  } finally {
    loading.value = false
  }
}

const fetchMySubmissions = async () => {
  try {
    const res = await request.get(`/homework/student/${userStore.user.id}/submissions`)
    const subs = res as any[]
    mySubmissions.value = {}
    subs.forEach(sub => {
      mySubmissions.value[sub.homework.id] = sub
    })
  } catch (error) {
    console.error('Fetch submissions failed', error)
  }
}

const getMySubmissionStatus = (homeworkId: number) => {
  return mySubmissions.value[homeworkId] ? 'SUBMITTED' : 'PENDING'
}

const openSubmissionDialog = (homework: any) => {
  currentHomework.value = homework
  const existing = mySubmissions.value[homework.id]
  submissionForm.content = existing ? existing.content : ''
  submissionForm.fileUrls = existing ? existing.fileUrls : ''
  
  // Initialize fileList from existing URLs
  fileList.value = []
  if (submissionForm.fileUrls) {
    const urls = submissionForm.fileUrls.split(',')
    fileList.value = urls.map((url: string) => {
      // Extract filename from URL for display
      let name = 'Unknown File'
      if (url.includes('/')) {
        const parts = url.split('/')
        const fileNameWithUuid = parts[parts.length - 1]
        // Try to remove UUID prefix if present (assuming format uuid_filename)
        if (fileNameWithUuid) {
            const underscoreIndex = fileNameWithUuid.indexOf('_')
            if (underscoreIndex > -1 && underscoreIndex < 37) { // UUID is usually 36 chars
                 name = fileNameWithUuid.substring(underscoreIndex + 1)
            } else {
                 name = fileNameWithUuid
            }
        }
      }
      return {
        name: name,
        url: url
      }
    })
  }
  
  submissionDialogVisible.value = true
}

const submitHomework = async () => {
  if (!submissionForm.content) {
    ElMessage.warning('请输入作业内容')
    return
  }
  try {
    await request.post(`/homework/${currentHomework.value.id}/submit`, {
      studentId: userStore.user.id,
      content: submissionForm.content,
      fileUrls: submissionForm.fileUrls
    })
    ElMessage.success('作业提交成功')
    submissionDialogVisible.value = false
    fetchMySubmissions()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const viewHomeworkDetail = async (homework: any) => {
  currentHomework.value = homework
  showDetail.value = true
  selectedStudent.value = null
  // Fetch submissions for this homework
  try {
    // We need both the class students and their submissions
    const [students, submissions] = await Promise.all([
      request.get(`/users/class/${selectedClassId.value}`),
      request.get(`/homework/submissions/${homework.id}`)
    ])
    
    const subMap = new Map((submissions as any[]).map(s => [s.student.id, s]))
    
    studentsSubmissions.value = (students as any[]).map(s => {
      const sub = subMap.get(s.id)
      return {
        ...s,
        submitted: !!sub,
        graded: sub ? sub.score !== null : false,
        score: sub ? sub.score : null,
        comment: sub ? sub.comment : '',
        content: sub ? sub.content : '',
        fileUrls: sub ? sub.fileUrls : '',
        submissionId: sub ? sub.id : null
      }
    })
  } catch (error) {
    ElMessage.error('加载提交数据失败')
  }
}

const handleStudentSelect = (student: any) => {
  selectedStudent.value = student
  if (student && student.submitted) {
    gradingForm.score = student.score || 0
    gradingForm.comment = student.comment || ''
  }
}

const saveGrade = async () => {
  if (!selectedStudent.value || !selectedStudent.value.submissionId) return
  try {
    await request.post(`/homework/submission/${selectedStudent.value.submissionId}/grade`, {
      score: gradingForm.score,
      comment: gradingForm.comment
    })
    ElMessage.success('评分保存成功')
    // Update local data
    selectedStudent.value.graded = true
    selectedStudent.value.score = gradingForm.score
    selectedStudent.value.comment = gradingForm.comment
  } catch (error) {
    ElMessage.error('评分失败')
  }
}

const openCreateDialog = () => {
  Object.assign(homeworkForm, {
    id: null,
    title: '',
    subject: '',
    deadline: '',
    maxScore: 100,
    description: '',
    classInfo: { id: selectedClassId.value }
  })
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await request.post('/homework', homeworkForm)
    ElMessage.success('发布成功')
    dialogVisible.value = false
    fetchHomework()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleDelete = (row: any) => {
  showCustomConfirm('警告', '确定要删除该作业吗？', async () => {
    await request.delete(`/homework/${row.id}`)
    ElMessage.success('删除成功')
    fetchHomework()
  })
}

const formatDate = (date: string) => dayjs(date).format('YYYY-MM-DD HH:mm')
const isOverdue = (date: string) => dayjs().isAfter(dayjs(date))

const getSubmissionRate = (_homework: any) => {
  // Mocking for now, in real app this should come from backend or calculated
  return 75 // Example
}

const getStatusTag = (h: any) => {
  if (isOverdue(h.deadline)) return 'info'
  return 'success'
}

const getStatusText = (h: any) => {
  if (isOverdue(h.deadline)) return '已截止'
  return '进行中'
}

onMounted(() => {
  fetchClasses()
})
</script>

<style scoped>
.file-item {
  margin-bottom: 8px;
}
.file-item:last-child {
  margin-bottom: 0;
}
.homework-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}
.filter-section {
  background-color: #f8f9fa;
  padding: 15px 15px 0 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}
.submission-rate {
  width: 100%;
}
.text-danger {
  color: #F56C6C;
}
.detail-view {
  animation: fadeIn 0.3s;
}
.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}
.detail-title {
  margin: 0;
  font-size: 20px;
}
.content-box {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  white-space: pre-wrap;
  min-height: 100px;
}
.grading-card {
  height: 100%;
}
.empty-grading {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
