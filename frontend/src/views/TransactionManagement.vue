<template>
  <div class="transaction-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>事务管理</span>
            <el-radio-group v-model="filterType" size="small" style="margin-left: 20px" @change="fetchTransactions">
              <el-radio-button label="ALL">全部</el-radio-button>
              <el-radio-button label="MEETING">会议</el-radio-button>
              <el-radio-button label="ACADEMIC">学业</el-radio-button>
              <el-radio-button label="SYSTEM">系统</el-radio-button>
              <el-radio-button label="ACTIVITY">活动</el-radio-button>
            </el-radio-group>
          </div>
          <el-button type="primary" @click="$router.push('/publish-transaction')" v-if="canManage">发布事务</el-button>
        </div>
      </template>

      <el-table :data="filteredTransactions" style="width: 100%" v-loading="loading">
        <el-table-column label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-icon v-if="row.isImportant" color="#F56C6C" style="margin-right: 5px"><StarFilled /></el-icon>
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ formatType(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="截止时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.deadline) || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="阅读率" width="150">
          <template #default="{ row }">
            <div class="read-rate">
              <el-progress 
                type="circle" 
                :percentage="row.readRate * 100" 
                :width="40" 
                :stroke-width="4"
                :status="row.readRate >= 0.8 ? 'success' : ''"
              />
              <span class="rate-text">{{ (row.readRate * 100).toFixed(0) }}%</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="isExpired(row.deadline) ? 'info' : 'success'">
              {{ isExpired(row.deadline) ? '已截止' : '进行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetails(row)">详情</el-button>
            <el-button link type="primary" @click="viewStats(row)">阅读统计</el-button>
            <el-dropdown trigger="click">
              <el-button link type="primary" style="margin-left: 12px">更多</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleRepush(row)">重新推送</el-dropdown-item>
                  <el-dropdown-item @click="handleImportant(row)">{{ row.isImportant ? '取消标记' : '标记重要' }}</el-dropdown-item>
                  <el-dropdown-item divided @click="handleDelete(row)" style="color: #f56c6c">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Details Dialog -->
    <el-dialog v-model="detailsVisible" :title="currentTransaction?.title" width="700px">
      <div v-if="currentTransaction" class="transaction-details">
        <div class="details-header">
          <el-tag :type="getTypeTag(currentTransaction.type)">{{ formatType(currentTransaction.type) }}</el-tag>
          <span class="time">发布于: {{ formatDate(currentTransaction.createdAt) }}</span>
        </div>
        <div class="details-content" v-html="currentTransaction.content"></div>
        <div v-if="currentTransaction.attachments" class="details-attachments">
          <h4>附件列表</h4>
          <el-link 
            v-for="file in parseAttachments(currentTransaction.attachments)" 
            :key="file.name" 
            type="primary" 
            :href="file.url"
            style="margin-right: 20px"
          >
            <el-icon><Document /></el-icon> {{ file.name }}
          </el-link>
        </div>
      </div>
    </el-dialog>

    <!-- Stats Dialog -->
    <el-dialog v-model="statsVisible" title="阅读情况统计" width="800px">
      <div v-if="readStats" class="stats-container">
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="stats-overview">
              <el-progress type="dashboard" :percentage="readStats.readRate * 100" :color="colors" />
              <div class="overview-text">
                <p>总需阅: {{ readStats.total }} 人</p>
                <p>已阅读: {{ readStats.readCount }} 人</p>
                <p>未阅读: {{ readStats.total - readStats.readCount }} 人</p>
              </div>
            </div>
          </el-col>
          <el-col :span="16">
            <el-table :data="readStats.details" height="300" size="small">
              <el-table-column property="username" label="姓名" width="120" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.isRead ? 'success' : 'info'" size="small">
                    {{ row.isRead ? '已读' : '未读' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column property="readAt" label="阅读时间">
                <template #default="{ row }">
                  {{ row.readAt ? formatDate(row.readAt) : '-' }}
                </template>
              </el-table-column>
            </el-table>
          </el-col>
        </el-row>
      </div>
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
import { StarFilled, Document } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import dayjs from 'dayjs'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const loading = ref(false)
const filterType = ref('ALL')
const transactions = ref<any[]>([])
const detailsVisible = ref(false)
const statsVisible = ref(false)
const currentTransaction = ref<any>(null)
const readStats = ref<any>(null)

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

const colors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 },
]

const filteredTransactions = computed(() => {
  if (filterType.value === 'ALL') return transactions.value
  return transactions.value.filter(t => t.type === filterType.value)
})

const fetchTransactions = async () => {
  loading.value = true
  try {
    const res = await request.get('/transactions')
    const list = res as any[]
    
    // Fetch stats for each transaction to show read rate
    for (const item of list) {
      const statsRes: any = await request.get(`/transactions/${item.id}/stats`)
      item.readRate = statsRes.readRate || 0
    }
    
    transactions.value = list
  } catch (error) {
    ElMessage.error('获取事务列表失败')
  } finally {
    loading.value = false
  }
}

const viewDetails = (row: any) => {
  currentTransaction.value = row
  detailsVisible.value = true
}

const viewStats = async (row: any) => {
  try {
    const res = await request.get(`/transactions/${row.id}/stats`)
    readStats.value = res
    statsVisible.value = true
  } catch (error) {
    ElMessage.error('获取统计数据失败')
  }
}

const handleRepush = async (row: any) => {
  try {
    await request.post(`/transactions/${row.id}/repush`)
    ElMessage.success(`已为事务 "${row.title}" 重新推送提醒`)
    fetchTransactions()
  } catch (error) {
    ElMessage.error('重新推送失败')
  }
}

const handleImportant = async (row: any) => {
  try {
    await request.put(`/transactions/${row.id}/importance`, null, {
      params: { isImportant: !row.isImportant }
    })
    row.isImportant = !row.isImportant
    ElMessage.success(row.isImportant ? '已标记为重要' : '已取消重要标记')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row: any) => {
  showCustomConfirm('警告', '确定要删除该事务吗？删除后不可恢复。', async () => {
    try {
      await request.delete(`/transactions/${row.id}`)
      ElMessage.success('删除成功')
      fetchTransactions()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const getTypeTag = (type: string) => {
  const map: Record<string, string> = {
    'MEETING': 'warning',
    'ACADEMIC': 'primary',
    'SYSTEM': 'info',
    'ACTIVITY': 'success'
  }
  return map[type] || ''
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

const isExpired = (deadline: any) => {
  if (!deadline) return false
  return dayjs().isAfter(dayjs(deadline))
}

const parseAttachments = (json: string) => {
  try {
    return JSON.parse(json)
  } catch (e) {
    return []
  }
}

onMounted(() => {
  fetchTransactions()
})
</script>

<style scoped>
.transaction-management {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-left {
  display: flex;
  align-items: center;
}
.title-cell {
  display: flex;
  align-items: center;
}
.read-rate {
  display: flex;
  align-items: center;
  gap: 10px;
}
.rate-text {
  font-size: 12px;
  color: #606266;
}
.transaction-details {
  padding: 0 10px;
}
.details-header {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.details-header .time {
  font-size: 14px;
  color: #909399;
}
.details-content {
  line-height: 1.8;
  color: #303133;
  min-height: 150px;
}
.details-attachments {
  margin-top: 30px;
  border-top: 1px solid #ebeef5;
  padding-top: 20px;
}
.stats-overview {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.overview-text {
  margin-top: 20px;
}
.overview-text p {
  margin: 5px 0;
  font-size: 14px;
  color: #606266;
}
</style>
