<template>
  <div class="grade-management">
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="课程">
          <el-select v-model="filters.subject" placeholder="选择课程" clearable @change="fetchData">
            <el-option v-for="item in subjects" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-select v-model="filters.semester" placeholder="选择学期" clearable @change="fetchData">
            <el-option v-for="item in semesters" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="fetchData">查询</el-button>
          <el-button type="success" :icon="Upload" @click="uploadDialogVisible = true" v-if="isAdminOrTeacher">批量导入</el-button>
          <el-button type="warning" :icon="Download" @click="handleExport" v-if="isAdminOrTeacher">导出成绩</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span><el-icon><List /></el-icon> {{ isAdminOrTeacher ? '成绩录入与管理' : '我的成绩' }}</span>
              <el-tag type="info">共 {{ grades.length }} 条记录</el-tag>
            </div>
          </template>
          <el-table :data="grades" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="student.fullName" label="学生姓名" width="120" fixed />
            <el-table-column prop="student.studentId" label="学号" width="120" />
            <el-table-column label="平时成绩 (30%)" min-width="180">
              <template #default="scope">
                <el-input-number 
                  v-if="isAdminOrTeacher"
                  v-model="scope.row.regularScore" 
                  :min="0" :max="100" 
                  size="small"
                  @change="handleGradeChange(scope.row)"
                />
                <span v-else>{{ scope.row.regularScore || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="期中成绩 (30%)" min-width="180">
              <template #default="scope">
                <el-input-number 
                  v-if="isAdminOrTeacher"
                  v-model="scope.row.midtermScore" 
                  :min="0" :max="100" 
                  size="small"
                  @change="handleGradeChange(scope.row)"
                />
                <span v-else>{{ scope.row.midtermScore || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="期末成绩 (40%)" min-width="180">
              <template #default="scope">
                <el-input-number 
                  v-if="isAdminOrTeacher"
                  v-model="scope.row.finalScore" 
                  :min="0" :max="100" 
                  size="small"
                  @change="handleGradeChange(scope.row)"
                />
                <span v-else>{{ scope.row.finalScore || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="总评成绩" width="100">
              <template #default="scope">
                <span :class="{'text-danger': scope.row.totalScore < 60, 'text-success': scope.row.totalScore >= 90}">
                  {{ scope.row.totalScore?.toFixed(1) || '-' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right" v-if="isAdminOrTeacher">
              <template #default="scope">
                <el-button link type="primary" @click="saveGrade(scope.row)">保存</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;" v-if="isAdminOrTeacher">
      <el-col :span="12">
        <el-card class="analysis-card">
          <template #header>
            <span><el-icon><PieChart /></el-icon> 成绩分布分析</span>
          </template>
          <div ref="distributionChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="analysis-card">
          <template #header>
            <span><el-icon><TrendCharts /></el-icon> 成绩趋势</span>
          </template>
          <div ref="trendChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 导入对话框 -->
    <el-dialog v-model="uploadDialogVisible" title="批量导入成绩" width="400px">
      <el-upload
        class="upload-demo"
        drag
        action="#"
        :http-request="uploadGrades"
        :show-file-list="false"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            请上传 .xlsx 格式文件
          </div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, nextTick } from 'vue'
import { Search, Upload, Download, List, PieChart, TrendCharts, UploadFilled } from '@element-plus/icons-vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const userStore = useUserStore()
const isAdminOrTeacher = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const loading = ref(false)
const uploadDialogVisible = ref(false)
const filters = ref({
  subject: '',
  semester: '2023-2024 第一学期'
})

const subjects = ref(['高等数学', '大学物理', '计算机组成原理', '数据结构', '操作系统', '软件工程'])
const semesters = ref(['2023-2024 第一学期', '2023-2024 第二学期', '2024-2025 第一学期'])

const grades = ref<any[]>([])
const distributionChart = ref<any>(null)
const trendChart = ref<any>(null)
let distChartInstance: any = null
let trendChartInstance: any = null

const fetchData = async () => {
  loading.value = true
  try {
    let url = '/grades'
    let params: any = { ...filters.value }
    
    if (userStore.user?.role === 'STUDENT') {
      url = `/grades`
      params.studentId = userStore.user.id
    }
    
    const res = await request.get(url, { params })
    grades.value = res as any[]
    
    if (isAdminOrTeacher.value) {
      nextTick(() => {
        updateCharts()
      })
    }
  } catch (error) {
    ElMessage.error('获取成绩数据失败')
  } finally {
    loading.value = false
  }
}

const handleGradeChange = (row: any) => {
  row.totalScore = (row.regularScore || 0) * 0.3 + (row.midtermScore || 0) * 0.3 + (row.finalScore || 0) * 0.4
}

const saveGrade = async (row: any) => {
  try {
    await request.put(`/grades/${row.id}`, row)
    ElMessage.success('保存成功')
    updateCharts()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleExport = () => {
  const url = `/api/grades/export?subject=${filters.value.subject}&semester=${filters.value.semester}`
  window.open(url)
}

const uploadGrades = async (param: any) => {
  const formData = new FormData()
  formData.append('file', param.file)
  try {
    await request.post('/grades/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    ElMessage.success('导入成功')
    uploadDialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('导入失败，请检查文件格式')
  }
}


const updateCharts = () => {
  if (!distChartInstance || !trendChartInstance) return

  // 成绩分布
  const distData = [
    { name: '优秀(90-100)', value: grades.value.filter(g => g.totalScore >= 90).length },
    { name: '良好(80-89)', value: grades.value.filter(g => g.totalScore >= 80 && g.totalScore < 90).length },
    { name: '中等(70-79)', value: grades.value.filter(g => g.totalScore >= 70 && g.totalScore < 80).length },
    { name: '及格(60-69)', value: grades.value.filter(g => g.totalScore >= 60 && g.totalScore < 70).length },
    { name: '不及格(<60)', value: grades.value.filter(g => g.totalScore < 60).length }
  ]

  distChartInstance.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0%' },
    series: [{
      type: 'pie',
      center: ['50%', '45%'],
      radius: ['40%', '60%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      data: distData
    }]
  })

  // 成绩趋势
  trendChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['平时', '期中', '期末', '总评'] },
    yAxis: { type: 'value', max: 100 },
    series: [{
      data: [
        grades.value.reduce((acc, g) => acc + (g.regularScore || 0), 0) / (grades.value.length || 1),
        grades.value.reduce((acc, g) => acc + (g.midtermScore || 0), 0) / (grades.value.length || 1),
        grades.value.reduce((acc, g) => acc + (g.finalScore || 0), 0) / (grades.value.length || 1),
        grades.value.reduce((acc, g) => acc + (g.totalScore || 0), 0) / (grades.value.length || 1)
      ],
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0)' }
        ])
      }
    }]
  })
}

onMounted(() => {
  fetchData()
  if (isAdminOrTeacher.value) {
    if (distributionChart.value) {
      distChartInstance = echarts.init(distributionChart.value)
    }
    if (trendChart.value) {
      trendChartInstance = echarts.init(trendChart.value)
    }
    window.addEventListener('resize', () => {
      distChartInstance?.resize()
      trendChartInstance?.resize()
    })
  }
})
</script>

<style scoped>
.grade-management {
  padding: 20px;
}
.filter-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chart-container {
  height: 300px;
  width: 100%;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
.text-success {
  color: #67c23a;
  font-weight: bold;
}
.analysis-card {
  border-radius: 12px;
}
</style>
