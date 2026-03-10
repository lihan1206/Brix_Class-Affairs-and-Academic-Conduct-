<template>
  <div class="class-address-book">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>班级通讯录</span>
          <div class="header-actions">
            <el-select v-model="selectedClassId" placeholder="选择班级" @change="fetchStudents" style="width: 200px; margin-right: 10px;" :disabled="userStore.user?.role === 'STUDENT' || !canManage">
              <el-option v-for="cls in classes" :key="cls.id" :label="cls.className" :value="cls.id" />
            </el-select>
            <el-button type="success" @click="exportToExcel" :icon="Download">导出通讯录</el-button>
            <el-button type="primary" @click="handleAdd" :icon="Plus" v-if="canManage">添加学生</el-button>
          </div>
        </div>
      </template>
      
      <div style="margin-bottom: 20px;">
        <el-input v-model="searchQuery" placeholder="搜索姓名/学号" style="width: 300px;" :prefix-icon="Search" />
      </div>

      <el-table :data="filteredStudents" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="fullName" label="姓名" min-width="100" fixed="left" />
        <el-table-column prop="studentId" label="学号" min-width="120" />
        <el-table-column prop="phoneNumber" label="联系电话" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="dormitory" label="宿舍/分组" min-width="120" />
        <el-table-column label="家庭电话" min-width="130" v-if="canViewSensitiveInfo">
            <template #default="scope">
                {{ scope.row.parentPhone || '***' }}
            </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" v-if="canManage">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)" :icon="Edit" circle />
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" :icon="Delete" circle />
          </template>
        </el-table-column>
      </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '添加学生'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username" required>
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" :required="!form.id">
          <el-input v-model="form.password" type="password" placeholder="若不修改请留空" show-password />
        </el-form-item>
        <el-form-item label="姓名" prop="fullName" required>
          <el-input v-model="form.fullName" />
        </el-form-item>
        <el-form-item label="学号" prop="studentId" required>
          <el-input v-model="form.studentId" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phoneNumber">
          <el-input v-model="form.phoneNumber" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="宿舍/分组" prop="dormitory">
          <el-input v-model="form.dormitory" />
        </el-form-item>
        <el-form-item label="家庭电话" prop="parentPhone">
          <el-input v-model="form.parentPhone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    </el-card>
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
import { ref, onMounted, computed, reactive } from 'vue';
import request from '../utils/request';
import { useUserStore } from '../stores/user';
import { ElMessage } from 'element-plus';
import { Search, Plus, Edit, Delete, Download } from '@element-plus/icons-vue';
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue';

const userStore = useUserStore();
const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || '') || (userStore.user?.role === 'STUDENT' && userStore.user?.committeeMember));
const canViewSensitiveInfo = computed(() => {
    return ['ADMIN', 'TEACHER'].includes(userStore.user?.role || '') || (userStore.user?.role === 'STUDENT' && userStore.user?.committeeMember);
});
const classes = ref<any[]>([]);
const selectedClassId = ref<number | null>(null);
const students = ref<any[]>([]);
const loading = ref(false);
const searchQuery = ref('');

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

// Dialog & Form
const dialogVisible = ref(false);
const formRef = ref();
const form = reactive({
    id: null,
    username: '',
    password: '',
    fullName: '',
    studentId: '',
    phoneNumber: '',
    email: '',
    dormitory: '',
    parentPhone: '',
    role: 'STUDENT',
    classInfo: { id: null as number | null }
});

const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    fullName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
    studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
};

onMounted(async () => {
    await fetchClasses();
});

const fetchClasses = async () => {
    if (userStore.user?.role === 'STUDENT') {
        if (userStore.user.classInfo) {
            classes.value = [userStore.user.classInfo];
            selectedClassId.value = userStore.user.classInfo.id;
            fetchStudents();
        }
        return;
    }

    try {
        const res = await request.get('/classes');
        classes.value = res as any[];
        if (classes.value.length > 0) {
            selectedClassId.value = classes.value[0].id;
            fetchStudents();
        }
    } catch (error) {
        console.error('Failed to fetch classes', error);
    }
};

const fetchStudents = async () => {
    if (!selectedClassId.value) return;
    loading.value = true;
    try {
        const res = await request.get(`/users/class/${selectedClassId.value}`);
        students.value = res as any[];
    } catch (error) {
        console.error('Failed to fetch students', error);
    } finally {
        loading.value = false;
    }
};

const handleAdd = () => {
    if (!selectedClassId.value) {
        ElMessage.warning('请先选择班级');
        return;
    }
    resetForm();
    form.classInfo.id = selectedClassId.value;
    dialogVisible.value = true;
};

const handleEdit = (row: any) => {
    resetForm();
    Object.assign(form, row);
    // Ensure classInfo structure exists
    if (!form.classInfo) {
        form.classInfo = { id: selectedClassId.value };
    }
    form.password = ''; // Don't show password
    dialogVisible.value = true;
};

const handleDelete = (row: any) => {
    showCustomConfirm(
        '警告',
        `确定要删除学生 "${row.fullName}" 吗？`,
        async () => {
            try {
                await request.delete(`/users/${row.id}`);
                ElMessage.success('删除成功');
                fetchStudents();
            } catch (error) {
                ElMessage.error('删除失败');
            }
        }
    );
};

const handleSubmit = async () => {
    if (!formRef.value) return;
    await formRef.value.validate(async (valid: boolean) => {
        if (valid) {
            try {
                if (form.id) {
                    await request.put(`/users/${form.id}`, form);
                    ElMessage.success('更新成功');
                } else {
                    await request.post('/users', form);
                    ElMessage.success('添加成功');
                }
                dialogVisible.value = false;
                fetchStudents();
            } catch (error) {
                ElMessage.error('操作失败');
            }
        }
    });
};

const resetForm = () => {
    form.id = null;
    form.username = '';
    form.password = '';
    form.fullName = '';
    form.studentId = '';
    form.phoneNumber = '';
    form.email = '';
    form.dormitory = '';
    form.parentPhone = '';
    form.role = 'STUDENT';
    form.classInfo = { id: selectedClassId.value };
};

const filteredStudents = computed(() => {
    if (!searchQuery.value) return students.value;
    const query = searchQuery.value.toLowerCase();
    return students.value.filter((s: any) => 
        (s.fullName && s.fullName.toLowerCase().includes(query)) ||
        (s.studentId && s.studentId.toLowerCase().includes(query))
    );
});

const exportToExcel = () => {
    if (!selectedClassId.value) return;
    const token = userStore.token;
    const url = `${request.defaults.baseURL}/users/class/${selectedClassId.value}/export?token=${token}`;
    window.open(url, '_blank');
};
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
    display: flex;
    align-items: center;
}
</style>
