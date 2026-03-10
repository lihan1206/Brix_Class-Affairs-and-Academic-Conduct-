<template>
  <div class="academic-warnings">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">{{ stat.label }}</div>
              <div class="stat-value">{{ stat.value }}</div>
            </div>
            <el-icon :size="40" :color="stat.color"><component :is="stat.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 过滤器 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filter" class="filter-form">
        <el-form-item label="预警类型">
          <el-select v-model="filter.type" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="考勤预警" value="ATTENDANCE" />
            <el-option label="成绩预警" value="GRADE" />
            <el-option label="作业预警" value="HOMEWORK" />
          </el-select>
        </el-form-item>
        <el-form-item label="预警级别">
          <el-select v-model="filter.level" placeholder="全部级别" clearable style="width: 150px">
            <el-option label="一般" value="GENERAL" />
            <el-option label="重要" value="IMPORTANT" />
            <el-option label="紧急" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="filter.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待处理" value="PENDING" />
            <el-option label="已处理" value="PROCESSED" />
            <el-option label="已忽略" value="IGNORED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchWarnings">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
          <el-button type="warning" @click="handleGenerate" v-if="isTeacherOrAdmin">刷新预警数据</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表数据 -->
    <el-card>
      <div class="table-header">
        <div class="batch-actions" v-if="isTeacherOrAdmin">
          <el-button type="danger" :disabled="!selectedWarnings.length" @click="handleBatchDelete" :icon="Delete">批量删除</el-button>
          <el-button type="warning" :disabled="!selectedWarnings.length" @click="handleBatchIgnore">批量忽略</el-button>
          <el-button type="success" :disabled="!selectedWarnings.length" @click="handleBatchProcess">批量处理</el-button>
        </div>
        <el-button type="info" @click="handleExport">导出报告</el-button>
      </div>

      <el-table 
        :data="filteredWarnings" 
        stripe 
        style="width: 100%" 
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column v-if="isTeacherOrAdmin" type="selection" width="55" />
        <el-table-column prop="student.fullName" label="学生姓名" width="120" />
        <el-table-column prop="warningRule.ruleType" label="预警类型" width="120">
          <template #default="scope">
            <el-tag>{{ formatType(scope.row.warningRule.ruleType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningDate" label="触发时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.warningDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="warningRule.level" label="级别" width="100">
          <template #default="scope">
            <el-tag :type="getLevelType(scope.row.warningRule.level)">{{ formatLevel(scope.row.warningRule.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ formatStatus(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="handleDetail(scope.row)">详情</el-button>
            <el-button size="small" type="warning" link @click="viewInterventions(scope.row)">干预记录</el-button>
            <template v-if="isTeacherOrAdmin && scope.row.status === 'PENDING'">
              <el-button 
                size="small" 
                type="success" 
                link 
                @click="handleUpdateStatus(scope.row, 'PROCESSED')"
              >处理</el-button>
              <el-button 
                size="small" 
                type="info" 
                link 
                @click="handleUpdateStatus(scope.row, 'IGNORED')"
              >忽略</el-button>
            </template>
            <el-button 
              v-if="isTeacherOrAdmin" 
              size="small" 
              type="danger" 
              link 
              @click="handleDelete(scope.row)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 预警详情弹窗 -->
    <el-dialog v-model="detailVisible" title="预警详情" width="600px">
      <div v-if="currentWarning" class="warning-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="学生姓名">{{ currentWarning.student.fullName }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ currentWarning.student.studentId }}</el-descriptions-item>
          <el-descriptions-item label="预警类型">{{ formatType(currentWarning.warningRule.ruleType) }}</el-descriptions-item>
          <el-descriptions-item label="预警级别">
            <el-tag :type="getLevelType(currentWarning.warningRule.level)">{{ formatLevel(currentWarning.warningRule.level) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="触发规则" :span="2">{{ currentWarning.warningRule.ruleName }}</el-descriptions-item>
          <el-descriptions-item label="预警原因" :span="2">
            <div class="reason-box">{{ currentWarning.reason }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 干预记录弹窗 -->
    <el-dialog v-model="interventionDialogVisible" title="干预与反馈记录" width="700px">
      <div style="margin-bottom: 20px;" v-if="isTeacherOrAdmin">
        <el-button type="primary" size="small" @click="showAddIntervention">添加干预记录</el-button>
      </div>
      
      <el-timeline v-if="interventions.length > 0">
        <el-timeline-item
          v-for="(activity, index) in interventions"
          :key="index"
          :timestamp="formatDate(activity.interventionTime)"
          placement="top"
        >
          <el-card shadow="never">
            <h4>{{ activity.method }} ({{ activity.result }})</h4>
            <p>{{ activity.content }}</p>
            <p v-if="activity.studentFeedback" style="color: #666; margin-top: 10px; font-size: 13px;">
              <strong>学生反馈:</strong> {{ activity.studentFeedback }}
            </p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无干预记录" />
    </el-dialog>

    <!-- 添加干预记录弹窗 -->
    <el-dialog v-model="addInterventionVisible" title="添加干预记录" width="500px">
      <el-form :model="interventionForm" label-width="100px">
        <el-form-item label="干预方式">
          <el-select v-model="interventionForm.method" style="width: 100%">
            <el-option label="面对面谈话" value="谈话" />
            <el-option label="电话通知家长" value="家长通知" />
            <el-option label="学业辅导" value="辅导" />
            <el-option label="心理疏导" value="心理疏导" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="interventionForm.content" type="textarea" :rows="3" placeholder="请输入干预过程及主要内容" />
        </el-form-item>
        <el-form-item label="效果评估">
          <el-select v-model="interventionForm.result" style="width: 100%">
            <el-option label="改善明显" value="有效" />
            <el-option label="暂无明显变化" value="待观察" />
            <el-option label="情况恶化" value="无效" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生反馈">
          <el-input v-model="interventionForm.studentFeedback" type="textarea" :rows="2" placeholder="学生对此事的反馈或承诺" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addInterventionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitIntervention">提交</el-button>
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
import { ref, computed, onMounted, reactive } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { Warning, Histogram, Timer, Finished, Delete } from '@element-plus/icons-vue'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const isTeacherOrAdmin = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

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
const warnings = ref<any[]>([])
const selectedWarnings = ref<any[]>([])
const detailVisible = ref(false)
const currentWarning = ref<any>(null)

const filter = ref({
  type: '',
  level: '',
  status: ''
})

const interventionDialogVisible = ref(false)
const interventions = ref<any[]>([])
const currentWarningId = ref<number | null>(null)

const addInterventionVisible = ref(false)
const interventionForm = reactive({
  method: '谈话',
  content: '',
  result: '待观察',
  studentFeedback: ''
})

const stats = computed(() => {
  const total = warnings.value.length
  const pending = warnings.value.filter(w => w.status === 'PENDING').length
  const urgent = warnings.value.filter(w => w.warningRule.level === 'URGENT').length
  const processed = warnings.value.filter(w => w.status === 'PROCESSED').length

  return [
    { label: '总预警数', value: total, icon: Warning, color: '#409EFF' },
    { label: '待处理', value: pending, icon: Timer, color: '#E6A23C' },
    { label: '紧急预警', value: urgent, icon: Histogram, color: '#F56C6C' },
    { label: '已处理', value: processed, icon: Finished, color: '#67C23A' }
  ]
})

const filteredWarnings = computed(() => {
  return warnings.value.filter(w => {
    return (!filter.value.type || w.warningRule.ruleType === filter.value.type) &&
           (!filter.value.level || w.warningRule.level === filter.value.level) &&
           (!filter.value.status || w.status === filter.value.status)
  })
})

const fetchWarnings = async () => {
  loading.value = true
  try {
    let url = '/academic-warnings'
    if (!isTeacherOrAdmin.value) {
      url = `/academic-warnings/student/${userStore.user?.id}`
    }
    const res = await request.get(url)
    warnings.value = res as any[]
  } catch (error) {
    ElMessage.error('获取预警列表失败')
  } finally {
    loading.value = false
  }
}

const handleGenerate = async () => {
  try {
    loading.value = true
    await request.post('/academic-warnings/generate')
    ElMessage.success('预警数据已刷新')
    fetchWarnings()
  } catch (error) {
    ElMessage.error('刷新预警数据失败')
  } finally {
    loading.value = false
  }
}

const handleUpdateStatus = async (row: any, status: string) => {
  try {
    await request.put(`/academic-warnings/${row.id}/status`, { status })
    ElMessage.success('状态更新成功')
    fetchWarnings()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleSelectionChange = (val: any[]) => {
  selectedWarnings.value = val
}

const handleBatchDelete = () => {
  if (!selectedWarnings.value.length) return
  showCustomConfirm('警告', `确定要删除选中的 ${selectedWarnings.value.length} 条预警吗？`, async () => {
    try {
      const ids = selectedWarnings.value.map(row => row.id)
      await request.delete('/academic-warnings/batch', { data: ids })
      ElMessage.success('批量删除成功')
      fetchWarnings()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const handleDelete = (row: any) => {
  showCustomConfirm('提示', '确定要删除该预警记录吗？', async () => {
    try {
      await request.delete(`/academic-warnings/${row.id}`)
      ElMessage.success('删除成功')
      fetchWarnings()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleBatchIgnore = () => {
  showCustomConfirm('批量操作', `确定要忽略选中的 ${selectedWarnings.value.length} 条预警吗？`, async () => {
    for (const w of selectedWarnings.value) {
      await request.put(`/academic-warnings/${w.id}/status`, { status: 'IGNORED' })
    }
    ElMessage.success('操作成功')
    fetchWarnings()
  })
}

const handleBatchProcess = () => {
  showCustomConfirm('批量操作', `确定要将选中的 ${selectedWarnings.value.length} 条预警标记为已处理吗？`, async () => {
    for (const w of selectedWarnings.value) {
      await request.put(`/academic-warnings/${w.id}/status`, { status: 'PROCESSED' })
    }
    ElMessage.success('操作成功')
    fetchWarnings()
  })
}

const handleDetail = (row: any) => {
  currentWarning.value = row
  detailVisible.value = true
}

const viewInterventions = async (row: any) => {
  currentWarningId.value = row.id
  try {
    const res = await request.get(`/academic-warnings/${row.id}/interventions`)
    interventions.value = res as any[]
    interventionDialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取干预记录失败')
  }
}

const showAddIntervention = () => {
  addInterventionVisible.value = true
  interventionForm.content = ''
  interventionForm.studentFeedback = ''
}

const submitIntervention = async () => {
  try {
    await request.post(`/academic-warnings/${currentWarningId.value}/interventions`, {
      ...interventionForm
    })
    addInterventionVisible.value = false
    const res = await request.get(`/academic-warnings/${currentWarningId.value}/interventions`)
    interventions.value = res as any[]
    ElMessage.success('干预记录添加成功')
  } catch (error) {
    ElMessage.error('添加干预记录失败')
  }
}

const handleExport = () => {
  request.get('/academic-warnings/export', { responseType: 'blob' }).then((res: any) => {
    const url = window.URL.createObjectURL(new Blob([res]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', '学业预警.xlsx')
    document.body.appendChild(link)
    link.click()
  }).catch(() => {
    ElMessage.error('导出失败')
  })
}

const resetFilter = () => {
  filter.value = { type: '', level: '', status: '' }
}

const formatType = (type: string) => {
  const map: any = { ATTENDANCE: '考勤预警', GRADE: '成绩预警', HOMEWORK: '作业预警' }
  return map[type] || type
}

const formatLevel = (level: string) => {
  const map: any = { GENERAL: '一般', IMPORTANT: '重要', URGENT: '紧急' }
  return map[level] || level
}

const formatStatus = (status: string) => {
  const map: any = { PENDING: '待处理', PROCESSED: '已处理', IGNORED: '已忽略' }
  return map[status] || status
}

const getLevelType = (level: string) => {
  const map: any = { GENERAL: 'info', IMPORTANT: 'warning', URGENT: 'danger' }
  return map[level] || 'info'
}

const getStatusType = (status: string) => {
  const map: any = { PENDING: 'warning', PROCESSED: 'success', IGNORED: 'info' }
  return map[status] || 'info'
}

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  fetchWarnings()
})
</script>

<style scoped>
.stat-cards {
  margin-bottom: 20px;
}
.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
}
.filter-card {
  margin-bottom: 20px;
}
.table-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
.reason-box {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #f56c6c;
  font-family: monospace;
  margin-top: 10px;
}
.warning-detail {
  padding: 10px 0;
}
</style>
