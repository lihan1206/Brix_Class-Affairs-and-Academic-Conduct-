<template>
  <div class="comprehensive-reports">
    <el-row :gutter="20">
      <!-- Left: Sidebar Controls -->
      <el-col :xs="24" :sm="6">
        <el-card class="control-card">
          <template #header>
            <div class="card-header">
              <span>报表配置</span>
            </div>
          </template>
          <el-form :model="reportConfig" label-position="top">
            <el-form-item label="报表类型">
              <el-select v-model="reportConfig.type" style="width: 100%" @change="handleTypeChange">
                <el-option label="学风报表" value="ACADEMIC" />
                <el-option label="事务报表" value="AFFAIRS" />
                <el-option label="综合报表" value="COMPREHENSIVE" />
              </el-select>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="reportConfig.dateRange"
                type="daterange"
                range-separator="-"
                start-placeholder="开始"
                end-placeholder="结束"
                style="width: 100%"
                @change="updateData"
              />
            </el-form-item>
            <el-form-item label="目标对象">
              <el-select v-model="reportConfig.targetId" style="width: 100%" placeholder="选择班级/个人" @change="updateData">
                <el-option label="全校汇总" value="ALL" />
                <el-option v-for="c in classList" :key="c.id" :label="c.className" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="报表模板">
              <el-select v-model="reportConfig.templateId" style="width: 100%">
                <el-option label="默认标准模板" value="DEFAULT" />
                <el-option label="精简汇总模板" value="COMPACT" />
                <el-option label="详细分析模板" value="DETAILED" />
              </el-select>
            </el-form-item>
            <div class="action-buttons">
              <el-button type="primary" style="width: 100%; margin-bottom: 10px" @click="saveTemplate">保存为模板</el-button>
              <el-dropdown style="width: 100%">
                <el-button type="success" style="width: 100%">
                  导出报表<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="exportReport('excel')">导出为 Excel</el-dropdown-item>
                    <el-dropdown-item @click="exportReport('pdf')">导出为 PDF</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </el-form>
        </el-card>
      </el-col>

      <!-- Right: Report Preview -->
      <el-col :xs="24" :sm="18">
        <el-card class="preview-card" v-loading="loading">
          <template #header>
            <div class="card-header">
              <h3 class="report-title">{{ getReportTitle() }}</h3>
              <el-tag :type="reportConfig.type === 'COMPREHENSIVE' ? 'danger' : 'primary'">
                {{ reportConfig.type === 'COMPREHENSIVE' ? '高优先级' : '标准' }}
              </el-tag>
            </div>
          </template>

          <div class="report-content">
            <!-- Key Metrics Summary -->
            <el-row :gutter="20" class="metrics-row">
              <el-col :span="6" v-for="metric in metrics" :key="metric.label">
                <div class="metric-item">
                  <div class="metric-label">{{ metric.label }}</div>
                  <div class="metric-value" :style="{ color: metric.color }">{{ metric.value }}</div>
                  <div class="metric-trend" :class="metric.trendType">
                    {{ metric.trend }} <el-icon><component :is="metric.trendIcon" /></el-icon>
                  </div>
                </div>
              </el-col>
            </el-row>

            <!-- Charts Section -->
            <el-row :gutter="20" class="charts-row">
              <el-col :span="12">
                <div ref="mainChartRef" class="chart-container"></div>
              </el-col>
              <el-col :span="12">
                <div ref="secondaryChartRef" class="chart-container"></div>
              </el-col>
            </el-row>

            <!-- Data Table Section -->
            <div class="table-section">
              <h4>详细数据明细</h4>
              <el-table :data="tableData" stripe style="width: 100%" border>
                <el-table-column v-for="col in tableCols" :key="col.prop" :prop="col.prop" :label="col.label" min-width="120" />
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
                  </template>
                </el-table-column>
              </el-table>
              <div class="pagination">
                <el-pagination layout="prev, pager, next" :total="100" />
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Save Template Dialog -->
    <el-dialog v-model="templateDialogVisible" title="保存报表模板" width="400px">
      <el-form label-width="80px">
        <el-form-item label="模板名称">
          <el-input v-model="newTemplateName" placeholder="如：每月学风汇总模板" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="newTemplateDesc" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="templateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSaveTemplate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ArrowDown, CaretTop, CaretBottom } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import dayjs from 'dayjs'

const loading = ref(false)
const mainChartRef = ref<HTMLElement | null>(null)
const secondaryChartRef = ref<HTMLElement | null>(null)
let mainChart: any = null
let secondaryChart: any = null

const classList = ref<any[]>([])
const templateDialogVisible = ref(false)
const newTemplateName = ref('')
const newTemplateDesc = ref('')

const reportConfig = reactive({
  type: 'ACADEMIC',
  dateRange: [dayjs().subtract(1, 'month').toDate(), dayjs().toDate()],
  targetId: 'ALL',
  templateId: 'DEFAULT'
})

const metrics = ref([
  { label: '平均出勤率', value: '98.5%', trend: '2.1%', trendType: 'up', trendIcon: CaretTop, color: '#4CAF50' },
  { label: '作业提交率', value: '94.2%', trend: '1.5%', trendType: 'up', trendIcon: CaretTop, color: '#1976D2' },
  { label: '事务处理率', value: '88.7%', trend: '0.8%', trendType: 'down', trendIcon: CaretBottom, color: '#FF9800' },
  { label: '学业预警数', value: '12', trend: '3', trendType: 'down', trendIcon: CaretBottom, color: '#F44336' }
])

const tableCols = ref([
  { prop: 'name', label: '对象名称' },
  { prop: 'attendance', label: '出勤情况' },
  { prop: 'homework', label: '作业完成' },
  { prop: 'score', label: '平均成绩' }
])

const tableData = ref([
  { name: '计算机2101班', attendance: '99%', homework: '98%', score: '88.5', status: '优秀' },
  { name: '计算机2102班', attendance: '97%', homework: '92%', score: '85.2', status: '良好' },
  { name: '计算机2103班', attendance: '96%', homework: '90%', score: '82.1', status: '及格' },
  { name: '计算机2104班', attendance: '98%', homework: '95%', score: '86.4', status: '优秀' },
])

const handleTypeChange = () => {
  if (reportConfig.type === 'ACADEMIC') {
    tableCols.value = [
      { prop: 'name', label: '班级名称' },
      { prop: 'attendance', label: '出勤率' },
      { prop: 'homework', label: '作业提交率' },
      { prop: 'score', label: '平均分' }
    ]
  } else if (reportConfig.type === 'AFFAIRS') {
    tableCols.value = [
      { prop: 'name', label: '事务名称' },
      { prop: 'readRate', label: '阅读率' },
      { prop: 'handleRate', label: '反馈率' },
      { prop: 'avgTime', label: '平均耗时' }
    ]
    tableData.value = [
      { name: '学费缴纳通知', readRate: '100%', handleRate: '95%', avgTime: '2.5天', status: '已完成' } as any,
      { name: '奖学金评定', readRate: '98%', handleRate: '90%', avgTime: '4.2天', status: '进行中' } as any
    ]
  }
  updateData()
}

const updateData = async () => {
  if (!reportConfig.dateRange || reportConfig.dateRange.length < 2) {
    ElMessage.warning('请选择时间范围')
    return
  }
  loading.value = true
  try {
    const params = {
      startDate: dayjs(reportConfig.dateRange[0]).format('YYYY-MM-DD'),
      endDate: dayjs(reportConfig.dateRange[1]).format('YYYY-MM-DD'),
      classId: reportConfig.targetId === 'ALL' ? null : reportConfig.targetId
    }

    let res: any
    if (reportConfig.type === 'ACADEMIC') {
      res = await request.get('/reports/academic', { params })
      if (res) {
        if (metrics.value[0]) metrics.value[0].value = (res.attendanceRate * 100).toFixed(1) + '%'
        if (metrics.value[1]) metrics.value[1].value = (res.homeworkCompletionRate * 100).toFixed(1) + '%'
        if (metrics.value[3]) metrics.value[3].value = res.averageScore?.toString() || '0'
        // 更新图表数据
        updateCharts(res.trends || [])
      }
    } else if (reportConfig.type === 'AFFAIRS') {
      res = await request.get('/reports/affairs', { params })
      if (res && metrics.value[2]) {
        metrics.value[2].value = (res.averageReadRate * 100).toFixed(1) + '%'
        tableData.value = (res.details || []).map((d: any) => ({
          ...d,
          readRate: (d.readRate * 100).toFixed(1) + '%',
          handleRate: (d.handleRate * 100).toFixed(1) + '%',
          status: d.handleRate > 0.9 ? '已完成' : '进行中'
        }))
      }
    } else {
      res = await request.get('/reports/comprehensive', { params })
      // 综合逻辑...
    }
  } catch (error) {
    console.error('获取报表数据失败', error)
    ElMessage.error('获取报表数据失败')
  } finally {
    loading.value = false
  }
}

const updateCharts = (trends: any[]) => {
  if (mainChart) {
    mainChart.setOption({
      xAxis: { data: trends.map(t => t.date) },
      series: [{ data: trends.map(t => t.value) }]
    })
  }
}

const initCharts = () => {
  if (mainChartRef.value) {
    mainChart = echarts.init(mainChartRef.value)
    mainChart.setOption({
      title: { text: '数据趋势分析' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['第一周', '第二周', '第三周', '第四周'] },
      yAxis: { type: 'value' },
      series: [{ data: [820, 932, 901, 934], type: 'line', smooth: true, color: '#1976D2' }]
    })
  }
  if (secondaryChartRef.value) {
    secondaryChart = echarts.init(secondaryChartRef.value)
    secondaryChart.setOption({
      title: { text: '数据分布比例' },
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: '50%',
        data: [
          { value: 1048, name: '优秀' },
          { value: 735, name: '良好' },
          { value: 580, name: '中等' },
          { value: 484, name: '及格' }
        ],
        emphasis: {
          itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
        }
      }]
    })
  }
}

const getReportTitle = () => {
  const typeMap: any = { 'ACADEMIC': '学风分析报表', 'AFFAIRS': '事务处理报表', 'COMPREHENSIVE': '综合发展报告' }
  const start = reportConfig.dateRange?.[0] ? dayjs(reportConfig.dateRange[0]).format('YYYY/MM/DD') : ''
  const end = reportConfig.dateRange?.[1] ? dayjs(reportConfig.dateRange[1]).format('YYYY/MM/DD') : ''
  return `${start}-${end} ${typeMap[reportConfig.type]}`
}

const getStatusType = (status: string) => {
  const map: any = { '优秀': 'success', '良好': 'primary', '及格': 'warning', '已完成': 'success', '进行中': 'info' }
  return map[status] || 'info'
}

const saveTemplate = () => {
  templateDialogVisible.value = true
}

const confirmSaveTemplate = () => {
  ElMessage.success('模板保存成功')
  templateDialogVisible.value = false
}

const exportReport = (format: string) => {
  if (format === 'excel') {
    const userStore = useUserStore()
    const params = new URLSearchParams({
      startDate: dayjs(reportConfig.dateRange[0]).format('YYYY-MM-DD'),
      endDate: dayjs(reportConfig.dateRange[1]).format('YYYY-MM-DD'),
      type: reportConfig.type,
      token: userStore.token
    })
    
    if (reportConfig.targetId !== 'ALL') {
      params.append('classId', reportConfig.targetId)
    }
    
    window.open(`${request.defaults.baseURL}/reports/export?${params.toString()}`)
    ElMessage.success('正在下载报表...')
  } else {
    ElMessage.warning('暂不支持 PDF 导出')
  }
}

const fetchClasses = async () => {
  try {
    const res = await request.get('/classes')
    classList.value = res as any[]
  } catch (error) {}
}

onMounted(() => {
  fetchClasses()
  initCharts()
  window.addEventListener('resize', () => {
    mainChart?.resize()
    secondaryChart?.resize()
  })
})
</script>

<style scoped>
.comprehensive-reports {
  padding: 20px;
}
.control-card {
  height: fit-content;
}
.action-buttons {
  margin-top: 20px;
}
.preview-card {
  min-height: 800px;
}
.report-title {
  margin: 0;
  font-size: var(--font-size-large);
  color: var(--text-color-primary);
}
.metrics-row {
  margin-bottom: 30px;
}
.metric-item {
  background: #f8f9fb;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  border: 1px solid #ebeef5;
}
.metric-label {
  font-size: var(--font-size-base);
  color: var(--text-color-secondary);
  margin-bottom: 10px;
}
.metric-value {
  font-size: var(--font-size-large);
  font-weight: bold;
  margin-bottom: 5px;
}
.metric-trend {
  font-size: var(--font-size-small);
}
.metric-trend.up { color: var(--el-color-danger); }
.metric-trend.down { color: var(--el-color-success); }

.chart-container {
  height: 350px;
  margin-bottom: 30px;
}
.table-section {
  margin-top: 20px;
}
.table-section h4 {
  margin-bottom: 15px;
  color: var(--text-color-primary);
  font-size: var(--font-size-medium);
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
