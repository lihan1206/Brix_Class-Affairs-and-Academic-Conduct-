<template>
  <div class="publish-transaction">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布新事务</span>
          <el-button type="primary" @click="handlePreview">预览效果</el-button>
        </div>
      </template>

      <el-steps :active="activeStep" finish-status="success" simple style="margin-bottom: 30px">
        <el-step title="基本信息" />
        <el-step title="内容编辑" />
        <el-step title="发布对象" />
      </el-steps>

      <el-form :model="form" label-width="100px" class="transaction-form">
        <!-- Step 1: Basic Info -->
        <div v-show="activeStep === 0">
          <el-form-item label="事务标题" required>
            <el-input v-model="form.title" placeholder="请输入事务标题" />
          </el-form-item>
          <el-form-item label="事务类型" required>
            <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
              <el-option label="会议通知" value="MEETING" />
              <el-option label="学业相关" value="ACADEMIC" />
              <el-option label="系统公告" value="SYSTEM" />
              <el-option label="校园活动" value="ACTIVITY" />
            </el-select>
          </el-form-item>
          <el-form-item label="截止时间">
            <el-date-picker
              v-model="form.deadline"
              type="datetime"
              placeholder="选择截止时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="重要程度">
            <el-switch
              v-model="form.isImportant"
              active-text="标记为重要"
              inactive-text="普通事务"
            />
          </el-form-item>
        </div>

        <!-- Step 2: Content -->
        <div v-show="activeStep === 1">
          <el-form-item label="事务内容" required>
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="12"
              placeholder="请输入事务详细内容（支持富文本，当前使用纯文本演示）"
            />
          </el-form-item>
          <el-form-item label="附件上传">
            <el-upload
              class="upload-demo"
              drag
              action="/api/files/upload"
              multiple
              :on-success="handleUploadSuccess"
            >
              <el-icon class="el-icon--upload"><upload-filled /></el-icon>
              <div class="el-upload__text">
                将文件拖到此处，或<em>点击上传</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">
                  支持任意格式文件，单个文件不超过 10MB
                </div>
              </template>
            </el-upload>
          </el-form-item>
        </div>

        <!-- Step 3: Target -->
        <div v-show="activeStep === 2">
          <el-form-item label="发布对象" required>
            <el-radio-group v-model="form.targetType" @change="handleTargetTypeChange">
              <el-radio label="ALL">全体成员</el-radio>
              <el-radio label="CLASS">指定班级</el-radio>
              <el-radio label="ROLE">指定角色</el-radio>
              <el-radio label="SPECIFIC_USERS">指定用户</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item v-if="form.targetType === 'CLASS'" label="选择班级">
            <el-select v-model="targetIds" multiple placeholder="请选择班级" style="width: 100%">
              <el-option
                v-for="c in classList"
                :key="c.id"
                :label="c.className"
                :value="c.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item v-if="form.targetType === 'ROLE'" label="选择角色">
            <el-select v-model="targetIds" multiple placeholder="请选择角色" style="width: 100%">
              <el-option label="教师" value="TEACHER" />
              <el-option label="学生" value="STUDENT" />
              <el-option label="管理员" value="ADMIN" />
            </el-select>
          </el-form-item>

          <el-form-item v-if="form.targetType === 'SPECIFIC_USERS'" label="选择用户">
            <el-select
              v-model="targetIds"
              multiple
              filterable
              remote
              placeholder="请输入姓名搜索"
              :remote-method="searchUsers"
              :loading="loading"
              style="width: 100%"
            >
              <el-option
                v-for="user in userList"
                :key="user.id"
                :label="user.fullName"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button v-if="activeStep > 0" @click="activeStep--">上一步</el-button>
          <el-button v-if="activeStep < 2" type="primary" @click="activeStep++">下一步</el-button>
          <el-button v-if="activeStep === 2" type="success" @click="handleSubmit">立即发布</el-button>
        </div>
      </el-form>
    </el-card>

    <!-- Preview Dialog -->
    <el-dialog v-model="previewVisible" title="事务预览" width="600px">
      <div class="preview-content">
        <h2 class="preview-title">
          <el-tag v-if="form.isImportant" type="danger" effect="dark" size="small">重要</el-tag>
          {{ form.title || '无标题' }}
        </h2>
        <div class="preview-meta">
          <span>类型: {{ formatType(form.type) }}</span>
          <span v-if="form.deadline"> | 截止: {{ formatDate(form.deadline) }}</span>
        </div>
        <el-divider />
        <div class="preview-body" v-html="form.content"></div>
        <div v-if="attachments.length > 0" class="preview-attachments">
          <p>附件列表：</p>
          <ul>
            <li v-for="file in attachments" :key="file.name">{{ file.name }}</li>
          </ul>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import dayjs from 'dayjs'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()
const activeStep = ref(0)
const previewVisible = ref(false)
const loading = ref(false)
const classList = ref<any[]>([])
const userList = ref<any[]>([])
const targetIds = ref<any[]>([])
const attachments = ref<any[]>([])

const form = reactive<any>({
  title: '',
  type: 'SYSTEM',
  content: '',
  deadline: '',
  isImportant: false,
  targetType: 'ALL',
  targetIds: '',
  creator: { id: userStore.user?.id }
})

const handleTargetTypeChange = () => {
  targetIds.value = []
}

const fetchClasses = async () => {
  try {
    const res = await request.get('/classes')
    classList.value = res as any[]
  } catch (error) {
    console.error(error)
  }
}

const searchUsers = async (query: string) => {
  if (query) {
    loading.value = true
    try {
      const res = await request.get('/users/search', { params: { name: query } })
      userList.value = res as any[]
    } catch (error) {
      console.error(error)
    } finally {
      loading.value = false
    }
  }
}

const handleUploadSuccess = (response: any, file: any) => {
  const url = typeof response === 'string' ? response : response.url
  attachments.value.push({ name: file.name, url: url })
}

const handlePreview = () => {
  previewVisible.value = true
}

const handleSubmit = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写完整事务信息')
    return
  }
  
  form.targetIds = targetIds.value.join(',')
  form.attachments = JSON.stringify(attachments.value)
  
  try {
    await request.post('/transactions', form)
    ElMessage.success('事务发布成功')
    router.push('/transactions')
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const formatType = (type: string) => {
  const map: Record<string, string> = {
    'MEETING': '会议通知',
    'ACADEMIC': '学业相关',
    'SYSTEM': '系统公告',
    'ACTIVITY': '校园活动'
  }
  return map[type] || type
}

const formatDate = (date: any) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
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
.publish-transaction {
  padding: 20px;
}
.transaction-form {
  max-width: 800px;
  margin: 0 auto;
}
.form-actions {
  margin-top: 40px;
  display: flex;
  justify-content: center;
  gap: 20px;
}
.preview-content {
  padding: 0 20px;
}
.preview-title {
  margin-top: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}
.preview-meta {
  font-size: 14px;
  color: #909399;
}
.preview-body {
  line-height: 1.6;
  min-height: 200px;
}
.preview-attachments {
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}
</style>
