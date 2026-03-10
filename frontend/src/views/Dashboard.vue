<template>
  <div class="dashboard-container">
    <!-- 数据概览卡片 -->
    <el-row :gutter="20" class="summary-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="summary-card">
          <div class="card-content">
            <div class="card-icon blue">
              <el-icon><Management /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-label">管理班级</div>
              <div class="card-value">{{ stats.classCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="summary-card">
          <div class="card-content">
            <div class="card-icon green">
              <el-icon><User /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-label">学生总数</div>
              <div class="card-value">{{ stats.studentCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="summary-card">
          <div class="card-content">
            <div class="card-icon orange">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-label">待处理预警</div>
              <div class="card-value">{{ stats.pendingWarnings }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="summary-card">
          <div class="card-content">
            <div class="card-icon purple">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-label">未读通知</div>
              <div class="card-value">{{ stats.unreadNotifications }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="main-content">
      <!-- 左侧：图表分析 -->
      <el-col :xs="24" :lg="16">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="hover" class="chart-card">
              <template #header>
                <div class="card-header">
                  <span><el-icon><TrendCharts /></el-icon> 考勤趋势 (近7天)</span>
                  <el-button link type="primary" @click="refreshData">刷新</el-button>
                </div>
              </template>
              <div ref="attendanceChartRef" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card shadow="hover" class="chart-card">
              <template #header>
                <div class="card-header">
                  <span><el-icon><PieChart /></el-icon> 成绩分布分析</span>
                </div>
              </template>
              <div ref="gradeChartRef" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 快捷操作 -->
        <el-card shadow="hover" class="quick-actions" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span><el-icon><Operation /></el-icon> 快捷操作</span>
            </div>
          </template>
          <div class="action-buttons">
            <el-button type="primary" plain @click="$router.push('/attendance')" v-if="canManage">
              <el-icon><Checked /></el-icon> 考勤录入
            </el-button>
            <el-button type="success" plain @click="$router.push('/notifications')" v-if="canManage">
              <el-icon><Message /></el-icon> 发布通知
            </el-button>
            <el-button type="warning" plain @click="$router.push('/warning-rules')" v-if="canManage">
              <el-icon><Setting /></el-icon> 预警设置
            </el-button>
            <el-button type="info" plain @click="$router.push('/academic-analysis')" v-if="canManage">
              <el-icon><Histogram /></el-icon> 学风报告
            </el-button>
            <el-empty v-if="!canManage" description="学生端暂无快捷操作" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：待办与通知 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover" class="todo-card">
          <template #header>
            <div class="card-header">
              <span><el-icon><List /></el-icon> 今日待办</span>
              <el-tag size="small" type="danger">{{ notifications.length }}</el-tag>
            </div>
          </template>
          <div class="todo-list" v-if="notifications.length > 0">
            <div v-for="(item, index) in notifications" :key="index" class="todo-item">
              <div class="todo-status">
                <el-checkbox />
              </div>
              <div class="todo-info">
                <div class="todo-title">{{ item.title }}</div>
                <div class="todo-time">{{ item.createdAt }}</div>
              </div>
              <el-tag size="small" :type="item.type === 'REMINDER' ? 'warning' : 'info'">{{ formatNotificationType(item.type) }}</el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无待办事项" />
        </el-card>

        <el-card shadow="hover" class="activity-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span><el-icon><Calendar /></el-icon> 近期活动</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item timestamp="2026-02-05" type="primary" hollow>
              期中考试安排公示
            </el-timeline-item>
            <el-timeline-item timestamp="2026-02-03" type="success">
              计算机1班 主题班会
            </el-timeline-item>
            <el-timeline-item timestamp="2026-02-01" color="#0bbd87">
              寒假作业提交截止
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, reactive, computed } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import * as echarts from 'echarts'
import { 
  Management, User, Warning, Bell, TrendCharts, PieChart, 
  Operation, Checked, Message, Setting, Histogram, List, Calendar
} from '@element-plus/icons-vue'
import { NOTIFICATION_TYPE_MAP } from '../utils/constants'

const notifications = ref<any[]>([])
const attendanceChartRef = ref<any>(null)
const gradeChartRef = ref<any>(null)

const userStore = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const attendanceTrendData = ref<{ dates: string[], rates: number[] }>({ dates: [], rates: [] })
const gradeDistributionData = ref<{ value: number, name: string }[]>([])

const stats = reactive({
  classCount: 12,
  studentCount: 450,
  pendingWarnings: 8,
  unreadNotifications: 5
})

const formatNotificationType = (type: string) => {
  return NOTIFICATION_TYPE_MAP[type] || type
}

const fetchNotifications = async () => {
  try {
    const res = await request.get('/notifications')
    notifications.value = (res as any).slice(0, 5) // 只取前5条作为待办
  } catch (error) {
    console.error(error)
  }
}

const fetchAttendanceTrend = async () => {
  try {
    const res = await request.get('/attendance/trend') // 假设后端提供此接口
    if (res) {
      attendanceTrendData.value = res as { dates: string[], rates: number[] }
    } else {
      throw new Error('No data')
    }
  } catch (error) {
    console.warn('Using mock data for attendance trend due to API error')
    // Mock data
    attendanceTrendData.value = {
      dates: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      rates: [98, 97, 99, 95, 96, 92, 98]
    }
  }
}

const fetchGradeDistribution = async () => {
  try {
    const res = await request.get('/grades/distribution') // 假设后端提供此接口
    if (res) {
      gradeDistributionData.value = res as { value: number, name: string }[]
    } else {
      throw new Error('No data')
    }
  } catch (error) {
    console.warn('Using mock data for grade distribution due to API error')
    // Mock data
    gradeDistributionData.value = [
      { value: 15, name: '优秀 (90-100)' },
      { value: 25, name: '良好 (80-89)' },
      { value: 35, name: '中等 (70-79)' },
      { value: 20, name: '及格 (60-69)' },
      { value: 5, name: '不及格 (<60)' }
    ]
  }
}

const refreshData = async () => {
  await fetchAttendanceTrend()
  await fetchGradeDistribution()
  initCharts()
}

const initCharts = () => {
  if (attendanceChartRef.value) {
    const chart = echarts.init(attendanceChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: attendanceTrendData.value.dates, boundaryGap: false },
      yAxis: { type: 'value', max: 100 },
      series: [{ 
        name: '出勤率', 
        type: 'line', 
        data: attendanceTrendData.value.rates, 
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0)' }
          ])
        },
        itemStyle: { color: '#409EFF' }
      }]
    })
  }
  if (gradeChartRef.value) {
    const chart = echarts.init(gradeChartRef.value)
      chart.setOption({
        tooltip: { trigger: 'item' },
        legend: { bottom: '0%', left: 'center' },
        series: [{
          name: '成绩分布',
          type: 'pie',
          center: ['50%', '45%'],
          radius: ['40%', '60%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
          label: { show: false, position: 'center' },
          emphasis: { label: { show: true, fontSize: '18', fontWeight: 'bold' } },
          labelLine: { show: false },
          data: gradeDistributionData.value
        }]
      })
  }
}

onMounted(async () => {
  await fetchNotifications()
  await fetchAttendanceTrend()
  await fetchGradeDistribution()
  setTimeout(() => {
    initCharts()
  }, 100)
  
  window.addEventListener('resize', resizeHandler)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeHandler)
})

const resizeHandler = () => {
  const attChart = echarts.getInstanceByDom(attendanceChartRef.value!)
  const grdChart = echarts.getInstanceByDom(gradeChartRef.value!)
  attChart?.resize()
  grdChart?.resize()
}
</script>

<style scoped>
.dashboard-container {
  padding: 10px;
}

.summary-cards {
  margin-bottom: 20px;
}

.summary-card {
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.summary-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 24px;
  margin-right: 15px;
}

.card-icon.blue { background-color: var(--dashboard-icon-blue-bg); color: var(--dashboard-icon-blue-color); }
.card-icon.green { background-color: var(--dashboard-icon-green-bg); color: var(--dashboard-icon-green-color); }
.card-icon.orange { background-color: var(--dashboard-icon-orange-bg); color: var(--dashboard-icon-orange-color); }
.card-icon.purple { background-color: var(--dashboard-icon-purple-bg); color: var(--dashboard-icon-purple-color); }

.card-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.card-header .el-icon {
  margin-right: 5px;
  vertical-align: middle;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.todo-list {
  display: flex;
  flex-direction: column;
}

.todo-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-status {
  margin-right: 12px;
}

.todo-info {
  flex: 1;
}

.todo-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.todo-time {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .chart-card {
    margin-bottom: 20px;
  }
}
</style>
