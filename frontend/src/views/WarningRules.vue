<template>
  <div class="warning-rules">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预警规则设置</span>
          <div class="header-actions">
            <el-button 
              type="danger" 
              :disabled="!selectedRows.length" 
              @click="handleBatchDelete"
              :icon="Delete"
              v-if="isTeacherOrAdmin"
            >批量删除</el-button>
            <el-button type="primary" @click="handleAdd" v-if="isTeacherOrAdmin">添加规则</el-button>
          </div>
        </div>
      </template>

      <el-table 
        :data="rules" 
        stripe 
        style="width: 100%" 
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" v-if="isTeacherOrAdmin" />
        <el-table-column prop="ruleName" label="规则名称" />
        <el-table-column prop="ruleType" label="规则类型" width="120">
          <template #default="scope">
            <el-tag>{{ formatType(scope.row.ruleType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="threshold" label="阈值" width="100" />
        <el-table-column prop="level" label="预警级别" width="100">
          <template #default="scope">
            <el-tag :type="getLevelType(scope.row.level)">{{ formatLevel(scope.row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enabled" label="启用状态" width="100">
          <template #default="scope">
            <el-switch v-model="scope.row.enabled" @change="handleStatusChange(scope.row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" v-if="isTeacherOrAdmin">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑规则' : '添加规则'" width="600px">
      <el-steps :active="activeStep" finish-status="success" simple style="margin-bottom: 20px">
        <el-step title="基本信息" />
        <el-step title="规则配置" />
        <el-step title="确认并测试" />
      </el-steps>

      <el-form :model="form" label-width="100px" v-if="activeStep === 0">
        <el-form-item label="规则名称" required>
          <el-input v-model="form.ruleName" placeholder="如：缺勤率预警" />
        </el-form-item>
        <el-form-item label="规则类型" required>
          <el-select v-model="form.ruleType" placeholder="请选择类型" style="width: 100%">
            <el-option label="考勤预警" value="ATTENDANCE" />
            <el-option label="作业预警" value="HOMEWORK" />
            <el-option label="成绩预警" value="GRADE" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则描述">
          <el-input type="textarea" v-model="form.description" placeholder="请输入规则详细描述" />
        </el-form-item>
      </el-form>

      <el-form :model="form" label-width="100px" v-if="activeStep === 1">
        <el-form-item label="阈值" required>
          <el-input-number v-model="form.threshold" :precision="2" :step="0.1" style="width: 200px" />
          <span style="margin-left: 10px; font-size: 12px; color: #999;">
            {{ form.ruleType === 'GRADE' ? '(低于该分数触发)' : '(达到该次数触发)' }}
          </span>
        </el-form-item>
        <el-form-item label="预警级别" required>
          <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%">
            <el-option label="一般" value="GENERAL" />
            <el-option label="重要" value="IMPORTANT" />
            <el-option label="紧急" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="form.enabled" />
        </el-form-item>
      </el-form>

      <div v-if="activeStep === 2" class="rule-preview">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="规则名称">{{ form.ruleName }}</el-descriptions-item>
          <el-descriptions-item label="规则类型">{{ formatType(form.ruleType) }}</el-descriptions-item>
          <el-descriptions-item label="预警阈值">{{ form.threshold }}</el-descriptions-item>
          <el-descriptions-item label="预警级别">
            <el-tag :type="getLevelType(form.level)">{{ formatLevel(form.level) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="规则描述">{{ form.description || '无' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 20px; text-align: center;">
          <el-button type="warning" @click="handleTestRule" :loading="testing">模拟触发测试</el-button>
          <p style="font-size: 12px; color: #999; margin-top: 10px;">* 点击按钮将模拟当前规则是否能正确识别风险学生</p>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button v-if="activeStep > 0" @click="activeStep--">上一步</el-button>
          <el-button v-if="activeStep < 2" type="primary" @click="activeStep++">下一步</el-button>
          <el-button v-if="activeStep === 2" type="primary" @click="handleSubmit">完成并保存</el-button>
        </span>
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
import { ref, onMounted, computed } from 'vue'
import request from '../utils/request'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const isTeacherOrAdmin = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const loading = ref(false)
const testing = ref(false)
const activeStep = ref(0)
const rules = ref<any[]>([])
const selectedRows = ref<any[]>([])
const dialogVisible = ref(false)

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

const form = ref<any>({
  id: null,
  ruleName: '',
  ruleType: '',
  description: '',
  threshold: 0,
  level: '',
  enabled: true
})

const formatType = (type: string) => {
  const map: Record<string, string> = {
    'ATTENDANCE': '考勤预警',
    'HOMEWORK': '作业预警',
    'GRADE': '成绩预警'
  }
  return map[type] || type
}

const formatLevel = (level: string) => {
  const map: Record<string, string> = {
    'GENERAL': '一般',
    'IMPORTANT': '重要',
    'URGENT': '紧急'
  }
  return map[level] || level
}

const getLevelType = (level: string) => {
  const map: Record<string, string> = {
    'GENERAL': 'info',
    'IMPORTANT': 'warning',
    'URGENT': 'danger'
  }
  return map[level] || 'info'
}

const fetchRules = async () => {
  loading.value = true
  try {
    const res = await request.get('/warning-rules')
    rules.value = res as any[]
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (val: any[]) => {
  selectedRows.value = val
}

const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) return
  
  showCustomConfirm('提示', `确定要删除选中的 ${selectedRows.value.length} 条规则吗？`, async () => {
    try {
      const ids = selectedRows.value.map(row => row.id)
      await request.delete('/warning-rules/batch', { data: ids })
      ElMessage.success('批量删除成功')
      fetchRules()
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  })
}

const handleStatusChange = async (row: any) => {
  try {
    await request.put(`/warning-rules/${row.id}`, row)
    ElMessage.success('状态更新成功')
  } catch (error) {
    ElMessage.error('状态更新失败')
    row.enabled = !row.enabled // Revert on error
  }
}

const handleTestRule = async () => {
  testing.value = true
  try {
    // 模拟后端测试接口
    const res = await request.post('/warning-rules/test', form.value)
    const matchCount = (res as any).matchCount || 0
    
    ElMessageBox.alert(
      `测试完成！根据当前规则，系统识别出 ${matchCount} 名学生符合预警条件。`, 
      '测试结果', 
      {
        confirmButtonText: '确定',
        type: matchCount > 0 ? 'warning' : 'success'
      }
    )
  } catch (error) {
    ElMessage.error('测试执行失败')
  } finally {
    testing.value = false
  }
}

const handleAdd = () => {
  form.value = {
    id: null,
    ruleName: '',
    ruleType: 'ATTENDANCE',
    description: '',
    threshold: 0,
    level: 'GENERAL',
    enabled: true
  }
  activeStep.value = 0
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  form.value = JSON.parse(JSON.stringify(row))
  activeStep.value = 0
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  showCustomConfirm('提示', '确定要删除该规则吗？', async () => {
    try {
      await request.delete(`/warning-rules/${row.id}`)
      ElMessage.success('删除成功')
      fetchRules()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  if (!form.value.ruleName || !form.value.ruleType || !form.value.level) {
    ElMessage.warning('请填写必填项')
    return
  }
  
  try {
    if (form.value.id) {
      await request.put(`/warning-rules/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/warning-rules', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchRules()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchRules()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
  display: flex;
  gap: 10px;
}
</style>
