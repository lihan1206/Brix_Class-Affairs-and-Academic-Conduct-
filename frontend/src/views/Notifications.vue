<template>
  <div class="notifications">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>通知公告</span>
          <el-button type="primary" @click="showCreateDialog" v-if="canPublish">发布通知</el-button>
        </div>
      </template>
      
      <el-collapse v-model="activeNames">
        <el-collapse-item v-for="item in list" :key="item.id" :title="item.title" :name="item.id">
          <div>{{ item.content }}</div>
          <div class="meta">
             类型: {{ formatType(item.type) }} | 发布时间: {{ formatDate(item.createdAt) }}
             <span v-if="item.deadline"> | 截止时间: {{ formatDate(item.deadline) }}</span>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <el-dialog v-model="dialogVisible" title="发布通知" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" placeholder="请选择类型">
            <el-option label="公告" value="ANNOUNCEMENT" />
            <el-option label="活动" value="ACTIVITY" />
            <el-option label="缴费" value="PAYMENT" />
            <el-option label="评优" value="AWARD" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const canPublish = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const list = ref<any[]>([])
const activeNames = ref<any[]>([])
const dialogVisible = ref(false)

const form = reactive({
  title: '',
  type: 'ANNOUNCEMENT',
  content: '',
  deadline: ''
})

const fetchList = async () => {
  try {
    const res = await request.get('/notifications')
    list.value = res as any[]
  } catch (error) {
    console.error(error)
  }
}

const showCreateDialog = () => {
  form.title = ''
  form.type = 'ANNOUNCEMENT'
  form.content = ''
  form.deadline = ''
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    await request.post('/notifications', form)
    ElMessage.success('发布成功')
    dialogVisible.value = false
    fetchList()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const formatDate = (date: string) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const formatType = (type: string) => {
  const map: Record<string, string> = {
    'ANNOUNCEMENT': '公告',
    'ACTIVITY': '活动',
    'PAYMENT': '缴费',
    'AWARD': '评优'
  }
  return map[type] || type
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.meta {
  margin-top: 10px;
  font-size: 12px;
  color: #999;
}
</style>
