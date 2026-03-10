<template>
  <div class="class-committee">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>班委成员管理</span>
          <el-button type="primary" @click="handleAdd" v-if="canManage">添加班委</el-button>
        </div>
      </template>

      <div class="filter-container" style="margin-bottom: 20px;">
        <el-select v-model="selectedClassId" placeholder="请选择班级" @change="fetchCommittees" style="width: 200px; margin-right: 10px;" :disabled="!canManage">
          <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
        </el-select>
        <el-input v-model="searchPosition" placeholder="按职位搜索" style="width: 200px;" @input="filterCommittees" />
      </div>

      <el-table :data="filteredCommittees" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="classInfo.className" label="班级" width="150" />
        <el-table-column prop="student.fullName" label="姓名" width="120" />
        <el-table-column prop="student.studentId" label="学号" width="120" />
        <el-table-column prop="position" label="职位" width="120" />
        <el-table-column prop="responsibilities" label="职责" />
        <el-table-column prop="contactInfo" label="联系方式" width="150" />
        <el-table-column label="操作" width="180" v-if="canManage">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班委' : '添加班委'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="班级" required>
          <el-select v-model="form.classInfo.id" placeholder="请选择班级" :disabled="!!form.id" @change="handleClassChange">
            <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生" required>
          <el-select v-model="form.student.id" placeholder="请选择学生" filterable :loading="studentLoading">
             <el-option v-for="stu in students" :key="stu.id" :label="stu.fullName + ' (' + stu.studentId + ')'" :value="stu.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" required>
          <el-input v-model="form.position" placeholder="如：班长、团支书" />
        </el-form-item>
        <el-form-item label="职责">
          <el-input v-model="form.responsibilities" type="textarea" />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contactInfo" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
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
import { ElMessage } from 'element-plus'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue'

const userStore = useUserStore()
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const loading = ref(false)
const committees = ref<any[]>([])
const classes = ref<any[]>([])
const students = ref<any[]>([])
const selectedClassId = ref<number | null>(null)
const searchPosition = ref('')
const dialogVisible = ref(false)

const customConfirmDialog = ref({
  visible: false,
  title: '',
  message: '',
  onConfirm: () => {},
  onCancel: () => {}
})

const showCustomConfirm = (title: string, message: string, onConfirm: () => void, onCancel: () => void = () => {}) => {
  customConfirmDialog.value = {
    visible: true,
    title,
    message,
    onConfirm,
    onCancel
  }
}

const handleCustomConfirm = () => {
  customConfirmDialog.value.onConfirm()
  customConfirmDialog.value.visible = false
}

const handleCustomCancel = () => {
  customConfirmDialog.value.onCancel()
  customConfirmDialog.value.visible = false
}

const form = ref<any>({
  id: null,
  classInfo: { id: null },
  student: { id: null },
  position: '',
  responsibilities: '',
  contactInfo: ''
})

const fetchClasses = async () => {
  if (userStore.user?.role === 'STUDENT') {
    if (userStore.user.classInfo) {
      classes.value = [userStore.user.classInfo]
      selectedClassId.value = userStore.user.classInfo.id
      fetchCommittees()
    }
    return
  }

  try {
    const res = await request.get('/classes')
    classes.value = res as any[]
    if (classes.value.length > 0 && !selectedClassId.value) {
      selectedClassId.value = classes.value[0].id
      fetchCommittees()
    }
  } catch (error) {
    console.error(error)
  }
}

const studentLoading = ref(false)
const fetchStudents = async (classId?: number) => {
  const id = classId || form.value.classInfo.id
  if (!id) {
    students.value = []
    return
  }
  studentLoading.value = true
  try {
    const res = await request.get(`/users/class/${id}`)
    // Filter only students and ensure data is an array
    if (Array.isArray(res)) {
      students.value = res.filter((u: any) => u.role === 'STUDENT')
    } else {
      students.value = []
    }
  } catch (error) {
    console.error('Fetch students error:', error)
    ElMessage.error('获取学生列表失败')
    students.value = []
  } finally {
    studentLoading.value = false
  }
}

const handleClassChange = (val: number) => {
    fetchStudents(val)
    form.value.student.id = null // Reset selected student
}

const fetchCommittees = async () => {
  if (!selectedClassId.value) return
  loading.value = true
  try {
    const res = await request.get(`/class-committees/class/${selectedClassId.value}`)
    committees.value = res as any[]
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const filteredCommittees = computed(() => {
  return committees.value.filter(item => {
    return !searchPosition.value || item.position.includes(searchPosition.value)
  })
})

const filterCommittees = () => {
  // Triggered by input, handled by computed
}

const handleAdd = () => {
  form.value = {
    id: null,
    classInfo: { id: selectedClassId.value },
    student: { id: null },
    position: '',
    responsibilities: '',
    contactInfo: ''
  }
  if (selectedClassId.value) {
    fetchStudents(selectedClassId.value)
  }
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  form.value = JSON.parse(JSON.stringify(row))
  fetchStudents(row.classInfo.id) // Fetch students for the class being edited
  dialogVisible.value = true
}

const handleDelete = (row: any) => {
  showCustomConfirm('提示', '确定要删除该班委吗？', async () => {
    try {
      await request.delete(`/class-committees/${row.id}`)
      ElMessage.success('删除成功')
      fetchCommittees()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleSubmit = async () => {
  if (!form.value.classInfo.id || !form.value.student.id || !form.value.position) {
    ElMessage.warning('请填写必填项')
    return
  }
  
  try {
    if (form.value.id) {
      await request.put(`/class-committees/${form.value.id}`, form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/class-committees', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchCommittees()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchClasses()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
