<template>
  <div class="attendance-container">
    <el-row :gutter="20">
      <!-- 左侧：统计图表 -->
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><PieChart /></el-icon> 今日考勤概览</span>
            </div>
          </template>
          <div ref="statusPieRef" style="height: 300px;"></div>
          <div class="stats-summary">
            <div class="stat-item">
              <span class="label">应到人数</span>
              <span class="value">{{ totalStudents }}</span>
            </div>
            <div class="stat-item">
              <span class="label">实到人数</span>
              <span class="value green">{{ normalCount }}</span>
            </div>
            <div class="stat-item">
              <span class="label">缺勤人数</span>
              <span class="value red">{{ absentCount }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：考勤录入/列表 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <span><el-icon><Checked /></el-icon> 考勤管理</span>
              </div>
              <div class="header-actions">
                <el-button type="success" :icon="Download" @click="handleExport">导出数据</el-button>
                <el-button type="primary" :icon="Check" @click="handleBatchSubmit" v-if="isTeacherOrAdmin">保存考勤</el-button>
              </div>
            </div>
          </template>

          <!-- 筛选栏 -->
          <div class="filter-section">
            <el-form :inline="true" class="filter-form">
              <el-form-item label="课程">
                <el-select v-model="filter.subject" placeholder="请选择课程" style="width: 180px;">
                  <el-option label="全部课程" value="" />
                  <el-option v-for="s in subjects" :key="s" :label="s" :value="s" />
                </el-select>
              </el-form-item>
              <el-form-item label="日期">
                <el-date-picker
                  v-model="filter.date"
                  type="date"
                  placeholder="选择日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 160px;"
                />
              </el-form-item>
              <el-form-item label="班级" v-if="isAdmin">
                <el-select v-model="filter.classId" placeholder="选择班级" @change="handleClassChange" style="width: 180px;">
                  <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>

          <!-- 批量设置 -->
          <div class="batch-actions" v-if="isTeacherOrAdmin">
            <span class="label">批量设置状态：</span>
            <el-button-group>
              <el-button size="small" type="success" @click="batchSetStatus('NORMAL')">正常</el-button>
              <el-button size="small" type="warning" @click="batchSetStatus('LATE')">迟到</el-button>
              <el-button size="small" type="warning" plain @click="batchSetStatus('LEAVE_EARLY')">早退</el-button>
              <el-button size="small" type="primary" @click="batchSetStatus('LEAVE')">请假</el-button>
              <el-button size="small" type="danger" @click="batchSetStatus('ABSENT')">旷课</el-button>
            </el-button-group>
          </div>

          <!-- 考勤表格 -->
          <el-table
            ref="attendanceTableRef"
            :data="attendanceData"
            stripe
            style="width: 100%"
            height="400"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="studentId" label="学号" min-width="120" />
            <el-table-column prop="fullName" label="姓名" min-width="120" />
            <el-table-column label="考勤状态">
              <template #default="scope">
                <el-radio-group v-model="scope.row.status" size="small" @change="updateStats">
                  <el-radio-button label="NORMAL">正常</el-radio-button>
                  <el-radio-button label="LATE">迟到</el-radio-button>
                  <el-radio-button label="LEAVE_EARLY">早退</el-radio-button>
                  <el-radio-button label="LEAVE">请假</el-radio-button>
                  <el-radio-button label="ABSENT">旷课</el-radio-button>
                </el-radio-group>
              </template>
            </el-table-column>
            <el-table-column label="标志" width="80" align="center">
              <template #default="scope">
                <div :class="['status-dot', scope.row.status.toLowerCase()]"></div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { PieChart, Checked, Download, Check } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const userStore = useUserStore()
const isTeacherOrAdmin = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))
const isAdmin = computed(() => userStore.user?.role === 'ADMIN')

const filter = ref({
  subject: 'Java程序设计',
  date: dayjs().format('YYYY-MM-DD'),
  classId: null as number | null
})

const subjects = ['Java程序设计', '数据库原理', '操作系统', '计算机网络', '数据结构', '班会']
const classes = ref<any[]>([])
const attendanceData = ref<any[]>([])
const selectedRows = ref<any[]>([])
const statusPieRef = ref<any>(null)
let pieChart: any = null

// 统计数据
const totalStudents = computed(() => attendanceData.value.length)
const normalCount = computed(() => attendanceData.value.filter(d => d.status === 'NORMAL').length)
const absentCount = computed(() => attendanceData.value.filter(d => d.status === 'ABSENT').length)

const fetchClasses = async () => {
  if (isAdmin.value) {
    const res = await request.get('/classes')
    classes.value = res as any[]
    if (classes.value.length > 0) {
      filter.value.classId = classes.value[0].id
      fetchStudents()
    }
  } else if (userStore.user?.classInfo) {
    filter.value.classId = userStore.user.classInfo.id
    fetchStudents()
  }
}

const fetchStudents = async () => {
  if (!filter.value.classId) return
  try {
    const studentsRes = await request.get(`/users/class/${filter.value.classId}`)
    // Fetch existing attendance for this date and subject
    const attendanceRes = await request.get(`/attendance?date=${filter.value.date}&subject=${filter.value.subject}`)
    const existingMap = new Map((attendanceRes as any[]).map(a => [a.student.id, a.status]))

    attendanceData.value = (studentsRes as any[]).map(s => ({
      studentId: s.studentId,
      fullName: s.fullName,
      id: s.id, // User ID
      status: existingMap.get(s.id) || 'NORMAL'
    }))
    updateStats()
  } catch (error) {
    ElMessage.error('获取学生列表失败')
  }
}

const handleClassChange = () => {
  fetchStudents()
}

const handleSelectionChange = (val: any[]) => {
  selectedRows.value = val
}

const batchSetStatus = (status: string) => {
  if (selectedRows.value.length === 0) {
    attendanceData.value.forEach(d => d.status = status)
  } else {
    selectedRows.value.forEach(row => {
      const target = attendanceData.value.find(d => d.id === row.id)
      if (target) target.status = status
    })
  }
  updateStats()
}

const handleBatchSubmit = async () => {
  try {
    const payloads = attendanceData.value.map(d => ({
      student: { id: d.id },
      classInfo: { id: filter.value.classId },
      subject: filter.value.subject,
      date: filter.value.date,
      status: d.status
    }))
    // Assuming a batch save or sequential
    await Promise.all(payloads.map(p => request.post('/attendance', p)))
    ElMessage.success('保存考勤成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

const updateStats = () => {
  if (!statusPieRef.value) return
  
  const counts = {
    'NORMAL': 0, 'LATE': 0, 'LEAVE_EARLY': 0, 'LEAVE': 0, 'ABSENT': 0
  }
  attendanceData.value.forEach(d => {
    counts[d.status as keyof typeof counts]++
  })

  const data = [
    { value: counts.NORMAL, name: '正常', itemStyle: { color: '#67C23A' } },
    { value: counts.LATE, name: '迟到', itemStyle: { color: '#E6A23C' } },
    { value: counts.LEAVE_EARLY, name: '早退', itemStyle: { color: '#E6A23C', opacity: 0.7 } },
    { value: counts.LEAVE, name: '请假', itemStyle: { color: '#409EFF' } },
    { value: counts.ABSENT, name: '旷课', itemStyle: { color: '#F56C6C' } }
  ]

  if (!pieChart) {
    pieChart = echarts.init(statusPieRef.value)
  }
  
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: '0', left: 'center' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: data
    }]
  })
}

watch([() => filter.value.date, () => filter.value.subject], () => {
  fetchStudents()
})

onMounted(() => {
  fetchClasses()
  window.addEventListener('resize', () => pieChart?.resize())
})
</script>

<style scoped>
.attendance-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-section {
  background-color: #f8f9fa;
  padding: 15px 15px 0 15px;
  border-radius: 8px;
  margin-bottom: 15px;
}
.batch-actions {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
}
.batch-actions .label {
  font-size: 14px;
  color: #606266;
  margin-right: 10px;
}
.chart-card {
  height: 100%;
}
.stats-summary {
  margin-top: 20px;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  text-align: center;
}
.stat-item {
  display: flex;
  flex-direction: column;
}
.stat-item .label {
  font-size: 12px;
  color: #909399;
}
.stat-item .value {
  font-size: 20px;
  font-weight: bold;
}
.stat-item .green { color: #67C23A; }
.stat-item .red { color: #F56C6C; }

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin: 0 auto;
}
.status-dot.normal { background-color: #67C23A; }
.status-dot.late { background-color: #E6A23C; }
.status-dot.leave_early { background-color: #E6A23C; opacity: 0.7; }
.status-dot.leave { background-color: #409EFF; }
.status-dot.absent { background-color: #F56C6C; }
</style>
