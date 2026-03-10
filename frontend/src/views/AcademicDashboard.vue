<template>
  <div class="academic-dashboard">
    <!-- 顶部核心指标 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="metric in metrics" :key="metric.title">
        <el-card shadow="hover" class="metric-card">
          <div class="metric-content">
            <div class="metric-info">
              <div class="metric-title">{{ metric.title }}</div>
              <div class="metric-value">{{ metric.value }}</div>
              <div class="metric-trend" :class="metric.trend >= 0 ? 'up' : 'down'">
                {{ metric.trend >= 0 ? '↑' : '↓' }} {{ Math.abs(metric.trend) }}% <span>较上周</span>
              </div>
            </div>
            <div class="metric-icon" :style="{ backgroundColor: metric.color }">
              <el-icon><component :is="metric.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span><el-icon><TrendCharts /></el-icon> 考勤与学风趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
                <el-radio-button label="semester">本学期</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChart" class="chart-container-large"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span><el-icon><PieChart /></el-icon> 作业完成情况</span>
          </template>
          <div ref="homeworkChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span><el-icon><Odometer /></el-icon> 综合素质雷达图</span>
          </template>
          <div ref="radarChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span><el-icon><BarChart /></el-icon> 成绩分布直方图</span>
          </template>
          <div ref="gradeDistChart" class="chart-container-large"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { TrendCharts, PieChart, Odometer, Histogram as BarChart, Calendar, Checked, Star, Reading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const timeRange = ref('week')
const trendChart = ref<any>(null)
const homeworkChart = ref<any>(null)
const radarChart = ref<any>(null)
const gradeDistChart = ref<any>(null)

const metrics = ref([
  { title: '出勤率', value: '98.5%', trend: 1.2, color: '#409EFF', icon: Calendar },
  { title: '作业完成率', value: '94.2%', trend: -0.5, color: '#67C23A', icon: Checked },
  { title: '平均成绩', value: '85.6', trend: 2.4, color: '#E6A23C', icon: Star },
  { title: '学习活跃度', value: '92', trend: 5.1, color: '#F56C6C', icon: Reading }
])

const initCharts = () => {
  if (trendChart.value) {
    const chart = echarts.init(trendChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
      yAxis: { type: 'value', max: 100 },
      series: [
        {
          name: '出勤率',
          type: 'line',
          smooth: true,
          data: [98, 97, 99, 98, 96, 99, 98],
          itemStyle: { color: '#409EFF' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0)' }
            ])
          }
        },
        {
          name: '作业完成率',
          type: 'line',
          smooth: true,
          data: [92, 94, 95, 93, 91, 96, 94],
          itemStyle: { color: '#67C23A' }
        }
      ]
    })
  }

  if (homeworkChart.value) {
    const chart = echarts.init(homeworkChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: [
          { value: 85, name: '已按时提交' },
          { value: 10, name: '逾期提交' },
          { value: 5, name: '未提交' }
        ]
      }]
    })
  }

  if (radarChart.value) {
    const chart = echarts.init(radarChart.value)
    chart.setOption({
      radar: {
        indicator: [
          { name: '出勤', max: 100 },
          { name: '成绩', max: 100 },
          { name: '作业', max: 100 },
          { name: '活动', max: 100 },
          { name: '纪律', max: 100 }
        ]
      },
      series: [{
        type: 'radar',
        data: [
          {
            value: [98, 85, 94, 80, 95],
            name: '当前班级',
            areaStyle: { color: 'rgba(64, 158, 255, 0.3)' }
          },
          {
            value: [95, 80, 90, 75, 92],
            name: '全校平均',
            lineStyle: { type: 'dashed' }
          }
        ]
      }]
    })
  }

  if (gradeDistChart.value) {
    const chart = echarts.init(gradeDistChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['<60', '60-70', '70-80', '80-90', '90-100'] },
      yAxis: { type: 'value' },
      series: [{
        data: [5, 12, 25, 38, 20],
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#2378f7' },
              { offset: 0.7, color: '#2378f7' },
              { offset: 1, color: '#83bff6' }
            ])
          }
        }
      }]
    })
  }
}

onMounted(() => {
  nextTick(() => {
    initCharts()
  })
  window.addEventListener('resize', () => {
    echarts.getInstanceByDom(trendChart.value!)?.resize()
    echarts.getInstanceByDom(homeworkChart.value!)?.resize()
    echarts.getInstanceByDom(radarChart.value!)?.resize()
    echarts.getInstanceByDom(gradeDistChart.value!)?.resize()
  })
})
</script>

<style scoped>
.academic-dashboard {
  padding: 20px;
}
.metric-card {
  border-radius: 12px;
}
.metric-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.metric-title {
  font-size: 14px;
  color: #909399;
}
.metric-value {
  font-size: 24px;
  font-weight: bold;
  margin: 5px 0;
}
.metric-trend {
  font-size: 12px;
}
.metric-trend.up { color: #67C23A; }
.metric-trend.down { color: #F56C6C; }
.metric-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  font-size: 24px;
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
.chart-container-large {
  height: 350px;
  width: 100%;
}
</style>
