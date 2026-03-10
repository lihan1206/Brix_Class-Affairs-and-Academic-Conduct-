<template>
  <div class="academic-analysis">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>学风分析报告</span>
              <div class="header-actions">
                <el-select v-model="selectedClassId" placeholder="选择班级" @change="fetchData" style="width: 200px; margin-right: 10px;">
                  <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
                </el-select>
                <el-button type="primary" @click="exportReport">导出报告</el-button>
              </div>
            </div>
          </template>

          <el-row :gutter="20">
            <el-col :span="12">
              <div ref="attendanceChart" style="height: 400px;"></div>
            </el-col>
            <el-col :span="12">
              <div ref="gradeChart" style="height: 400px;"></div>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="24">
              <div ref="trendChart" style="height: 400px;"></div>
            </el-col>
          </el-row>

          <div class="assessment-section" style="margin-top: 30px;">
            <h3>学风评估</h3>
            <el-descriptions border :column="2">
              <el-descriptions-item label="出勤率评估">{{ assessment.attendanceLevel }}</el-descriptions-item>
              <el-descriptions-item label="作业完成评估">{{ assessment.homeworkLevel }}</el-descriptions-item>
              <el-descriptions-item label="平均成绩评估">{{ assessment.gradeLevel }}</el-descriptions-item>
              <el-descriptions-item label="综合学风等级">
                <el-tag :type="assessment.overallType">{{ assessment.overallLevel }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const classes = ref<any[]>([])
const selectedClassId = ref<number | null>(null)
const attendanceChart = ref<any>(null)
const gradeChart = ref<any>(null)
const trendChart = ref<any>(null)

const assessment = ref({
  attendanceLevel: '优秀',
  homeworkLevel: '良好',
  gradeLevel: '优秀',
  overallLevel: 'A级 (优秀)',
  overallType: 'success'
})

const fetchClasses = async () => {
  try {
    const res = await request.get('/classes')
    classes.value = res as any[]
    if (classes.value.length > 0) {
      selectedClassId.value = classes.value[0].id
      fetchData()
    }
  } catch (error) {
    console.error(error)
  }
}

const fetchData = async () => {
  await nextTick()
  initCharts()
}

const initCharts = () => {
  if (attendanceChart.value) {
    const chart = echarts.init(attendanceChart.value)
    chart.setOption({
      title: { text: '班级出勤率分布', left: 'center' },
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [{
        name: '出勤状态',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 95, name: '正常' },
          { value: 2, name: '迟到' },
          { value: 1, name: '早退' },
          { value: 2, name: '旷课' }
        ]
      }]
    })
  }

  if (gradeChart.value) {
    const chart = echarts.init(gradeChart.value)
    chart.setOption({
      title: { text: '成绩分布分析', left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { 
        type: 'category', 
        data: ['优秀', '良好', '中等', '及格', '不及格'],
        axisLabel: {
          interval: 0,
          rotate: 0 
        }
      },
      yAxis: { type: 'value' },
      series: [{
        data: [15, 20, 10, 5, 2],
        type: 'bar',
        itemStyle: { color: '#409EFF' }
      }]
    })
  }

  if (trendChart.value) {
    const chart = echarts.init(trendChart.value)
    chart.setOption({
      title: { text: '学风指标趋势图', left: 'center' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['出勤率', '作业完成率', '平均分'], top: 30 },
      xAxis: { type: 'category', data: ['第1周', '第2周', '第3周', '第4周', '第5周', '第6周', '第7周', '第8周'] },
      yAxis: { type: 'value', max: 100 },
      series: [
        { name: '出勤率', type: 'line', data: [98, 97, 95, 96, 94, 95, 97, 98] },
        { name: '作业完成率', type: 'line', data: [90, 92, 88, 85, 87, 89, 91, 93] },
        { name: '平均分', type: 'line', data: [82, 83, 81, 80, 82, 84, 85, 86] }
      ]
    })
  }
}

const exportReport = () => {
  ElMessage.success('正在生成并导出学风报告...')
}

onMounted(() => {
  fetchClasses()
})
</script>

<style scoped>
.academic-analysis {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
