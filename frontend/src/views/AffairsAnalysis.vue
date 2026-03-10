<template>
  <div class="affairs-analysis">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>事务分析与效率统计</span>
              <el-button type="primary" @click="exportReport">导出报表</el-button>
            </div>
          </template>

          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="事务总数" :value="statistics.total" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="平均响应时间 (小时)" :value="statistics.avgResponse" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="事务完成率" :value="statistics.completionRate">
                <template #suffix>%</template>
              </el-statistic>
            </el-col>
          </el-row>

          <el-divider />

          <el-row :gutter="20">
            <el-col :span="12">
              <div ref="typeChart" style="height: 400px;"></div>
            </el-col>
            <el-col :span="12">
              <div ref="efficiencyChart" style="height: 400px;"></div>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="24">
              <div ref="satisfactionChart" style="height: 400px;"></div>
            </el-col>
          </el-row>

          <div class="optimization-section" style="margin-top: 30px;">
            <h3>优化建议</h3>
            <el-alert
              title="事务处理建议"
              type="info"
              :closable="false"
              description="根据近期事务统计，通知类事务响应时间较长，建议增加自动化提醒功能以提高处理效率。学生对奖助学金公示的关注度最高，建议优化公示流程，提高透明度。"
              show-icon
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

const typeChart = ref<any>(null)
const efficiencyChart = ref<any>(null)
const satisfactionChart = ref<any>(null)

const statistics = ref({
  total: 128,
  avgResponse: 4.5,
  completionRate: 98.2
})

const initCharts = () => {
  if (typeChart.value) {
    const chart = echarts.init(typeChart.value)
    chart.setOption({
      title: { text: '事务类型分布', left: 'center' },
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 40, name: '通知公告' },
          { value: 25, name: '评奖评优' },
          { value: 20, name: '活动报名' },
          { value: 15, name: '材料收集' }
        ]
      }]
    })
  }

  if (efficiencyChart.value) {
    const chart = echarts.init(efficiencyChart.value)
    chart.setOption({
      title: { text: '事务处理效率分析', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['通知', '活动', '缴费', '评优'] },
      yAxis: { type: 'value', name: '平均完成时间 (h)' },
      series: [{
        data: [2, 12, 24, 48],
        type: 'line',
        smooth: true,
        areaStyle: {}
      }]
    })
  }

  if (satisfactionChart.value) {
    const chart = echarts.init(satisfactionChart.value)
    chart.setOption({
      title: { text: '事务处理满意度反馈', left: 'center' },
      radar: {
        indicator: [
          { name: '响应速度', max: 5 },
          { name: '准确性', max: 5 },
          { name: '便捷度', max: 5 },
          { name: '公开透明', max: 5 },
          { name: '服务态度', max: 5 }
        ]
      },
      series: [{
        type: 'radar',
        data: [
          {
            value: [4.2, 4.8, 4.5, 4.0, 4.6],
            name: '满意度评分'
          }
        ]
      }]
    })
  }
}

const exportReport = () => {
  ElMessage.success('事务分析报表已生成')
}

onMounted(async () => {
  await nextTick()
  initCharts()
})
</script>

<style scoped>
.affairs-analysis {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
