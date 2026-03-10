<template>
  <div class="profile-page">
    <el-row :gutter="20">
      <!-- Left: User Card -->
      <el-col :xs="24" :sm="8">
        <el-card class="user-card" shadow="hover">
          <div class="user-profile">
            <div class="avatar-wrapper">
              <el-avatar :size="100" :src="userAvatar" />
              <el-upload
                class="avatar-uploader"
                action="/api/files/upload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
              >
                <el-button size="small" circle icon="Camera" class="upload-btn" />
              </el-upload>
            </div>
            <h3 class="username">{{ userStore.user?.fullName }}</h3>
            <p class="role-tag">
              <el-tag :type="getRoleType(userStore.user?.role)">{{ formatRole(userStore.user?.role) }}</el-tag>
            </p>
            <div class="user-id">
              <span v-if="userStore.user?.role === 'STUDENT'">{{ t('common.studentId') }}: {{ userStore.user?.studentId }}</span>
              <span v-else-if="userStore.user?.role === 'TEACHER'">{{ t('common.teacherId') }}: {{ userStore.user?.teacherId }}</span>
              <span v-else>{{ t('common.account') }}: {{ userStore.user?.username }}</span>
            </div>
          </div>
          <el-divider />
          <div class="user-menu">
            <div 
              v-for="item in menuItems" 
              :key="item.key" 
              class="menu-item" 
              :class="{ active: activeTab === item.key }"
              @click="activeTab = item.key"
            >
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
              <el-badge v-if="item.key === 'messages' && unreadCount > 0" :value="unreadCount" class="badge" />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Right: Content Area -->
      <el-col :xs="24" :sm="16">
        <el-card class="content-card" shadow="hover">
          <div v-if="activeTab === 'info'" class="tab-content">
            <h3 class="tab-title">{{ t('common.personalInfo') }}</h3>
            <el-form :model="form" label-width="100px" class="profile-form">
              <el-form-item :label="t('common.username')">
                <el-input v-model="form.username" disabled />
              </el-form-item>
              <el-form-item :label="t('common.fullName')">
                <el-input v-model="form.fullName" />
              </el-form-item>
              <el-form-item :label="t('common.phoneNumber')">
                <el-input v-model="form.phoneNumber" />
              </el-form-item>
              <el-form-item :label="t('common.email')">
                <el-input v-model="form.email" />
              </el-form-item>
              <el-form-item v-if="form.role === 'STUDENT'" :label="t('common.dormitory')">
                <el-input v-model="form.dormitory" />
              </el-form-item>
              <el-form-item v-if="form.role === 'STUDENT'" :label="t('common.parentPhone')">
                <el-input v-model="form.parentPhone" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateProfile">{{ t('common.saveChanges') }}</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-else-if="activeTab === 'password'" class="tab-content">
            <h3 class="tab-title">{{ t('common.changePassword') }}</h3>
            <el-form :model="passwordForm" label-width="100px" class="profile-form">
              <el-form-item :label="t('common.oldPassword')" required>
                <el-input v-model="passwordForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item :label="t('common.newPassword')" required>
                <el-input v-model="passwordForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item :label="t('common.confirmNewPassword')" required>
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="changePassword">{{ t('common.submitChanges') }}</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div v-else-if="activeTab === 'messages'" class="tab-content">
            <div class="tab-header">
              <h3 class="tab-title">{{ t('common.messageCenter') }}</h3>
              <el-button link type="primary" @click="markAllAsRead" v-if="unreadCount > 0">{{ t('common.markAllAsRead') }}</el-button>
            </div>
            <el-empty v-if="messages.length === 0" :description="t('common.noMessage')" />
            <div v-else class="message-list">
              <div 
                v-for="msg in messages" 
                :key="msg.id" 
                class="message-item" 
                :class="{ unread: !msg.isRead }"
                @click="readMessage(msg)"
              >
                <div class="message-icon">
                  <el-badge is-dot :hidden="msg.isRead">
                    <el-icon :color="getMessageColor(msg.type)"><component :is="getMessageIcon(msg.type)" /></el-icon>
                  </el-badge>
                </div>
                <div class="message-body">
                  <div class="message-header">
                    <span class="title">{{ msg.title }}</span>
                    <span class="time">{{ formatDate(msg.createdAt) }}</span>
                  </div>
                  <div class="message-text">{{ msg.content }}</div>
                </div>
                <div class="message-actions">
                  <el-button link type="danger" icon="Delete" @click.stop="deleteMessage(msg)" />
                </div>
              </div>
            </div>
          </div>

          <div v-else-if="activeTab === 'settings'" class="tab-content">
            <h3 class="tab-title">{{ t('common.systemSettings') }}</h3>
            <el-form label-width="120px" class="profile-form">
              <el-form-item :label="t('common.systemTheme')">
                <el-radio-group v-model="settings.theme">
                  <el-radio label="light">{{ t('common.lightMode') }}</el-radio>
                  <el-radio label="dark">{{ t('common.darkMode') }}</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item :label="t('common.notificationReminder')">
                <el-checkbox v-model="settings.notifyEmail">{{ t('common.emailNotification') }}</el-checkbox>
                <el-checkbox v-model="settings.notifySms">{{ t('common.smsNotification') }}</el-checkbox>
              </el-form-item>
              <el-form-item :label="t('common.languageSetting')">
                <el-select v-model="settings.lang" style="width: 150px">
                  <el-option :label="t('common.chineseSimplified')" value="zh-CN" />
                  <el-option :label="t('common.english')" value="en-US" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveSettings">{{ t('common.saveSettings') }}</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Message Detail Dialog -->
    <el-dialog v-model="msgDetailVisible" :title="currentMsg?.title" width="500px">
      <div v-if="currentMsg" class="msg-detail">
        <div class="msg-meta">
          <span>类型: {{ formatMsgType(currentMsg.type) }}</span>
          <span>时间: {{ formatDate(currentMsg.createdAt) }}</span>
        </div>
        <el-divider />
        <div class="msg-content">{{ currentMsg.content }}</div>
      </div>
    </el-dialog>

    <!-- Custom Confirm Dialog -->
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
import { ref, onMounted, reactive } from 'vue'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { 
  User, Lock, Bell, Setting, 
  InfoFilled, WarningFilled, Promotion 
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { useI18n } from 'vue-i18n'
import CustomConfirmDialog from '../components/CustomConfirmDialog.vue' // New import

const { t } = useI18n({ useScope: 'global' })

// Custom Confirm Dialog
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

const userStore = useUserStore()
const activeTab = ref('info')
const unreadCount = ref(0)
const messages = ref<any[]>([])
const msgDetailVisible = ref(false)
const currentMsg = ref<any>(null)
const userAvatar = ref(userStore.user?.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')

const menuItems = [
  { key: 'info', label: t('common.personalInfo'), icon: User },
  { key: 'password', label: t('common.changePassword'), icon: Lock },
  { key: 'messages', label: t('common.messageCenter'), icon: Bell },
  { key: 'settings', label: t('common.systemSettings'), icon: Setting },
]

const form = ref<any>({})
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const settings = reactive({
  theme: 'light',
  notifyEmail: true,
  notifySms: false,
  lang: 'zh-CN'
})

const fetchMessages = async () => {
  if (!userStore.user) return
  try {
    const res = await request.get(`/messages/user/${userStore.user.id}`)
    messages.value = res as any[]
    unreadCount.value = messages.value.filter(m => !m.isRead).length
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  if (userStore.user) {
    form.value = { ...userStore.user }
    fetchMessages()
  }
})

const formatRole = (role: string | undefined) => {
  if (!role) return ''
  const map: Record<string, string> = {
    'ADMIN': t('common.admin'),
    'TEACHER': t('common.teacher'),
    'STUDENT': t('common.student')
  }
  return map[role] || role
}

const getRoleType = (role: string | undefined) => {
  const map: Record<string, string> = {
    'ADMIN': 'danger',
    'TEACHER': 'warning',
    'STUDENT': 'success'
  }
  return map[role || ''] || ''
}

const handleAvatarSuccess = (res: any) => {
  const url = typeof res === 'string' ? res : res.url
  userAvatar.value = url
  
  // Update form data
  form.value.avatar = url
  
  // Persist avatar change immediately
  updateProfile()
}

const updateProfile = async () => {
  try {
    const res = await request.put(`/users/${form.value.id}`, form.value)
    userStore.user = res as any
    localStorage.setItem('user', JSON.stringify(res))
    ElMessage.success(t('common.profileUpdateSuccess'))
  } catch (error) {
    ElMessage.error(t('common.updateFailed'))
  }
}

const changePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning(t('common.passwordMismatch'))
    return
  }
  try {
    await request.post(`/users/${form.value.id}/change-password`, {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success(t('common.passwordChangeSuccess'))
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error(t('common.passwordChangeFailed'))
  }
}

const readMessage = async (msg: any) => {
  currentMsg.value = msg
  msgDetailVisible.value = true
  if (!msg.isRead) {
    try {
      await request.put(`/messages/${msg.id}/read`)
      msg.isRead = true
      unreadCount.value--
    } catch (error) {
      console.error(error)
    }
  }
}

const markAllAsRead = async () => {
  try {
    // Backend would need a mark-all-read endpoint for efficiency, 
    // but here we can just iterate or assume the user wants it done
    for (const msg of messages.value) {
      if (!msg.isRead) {
        await request.put(`/messages/${msg.id}/read`)
        msg.isRead = true
      }
    }
    unreadCount.value = 0
    ElMessage.success(t('common.markAllReadSuccess'))
  } catch (error) {
    ElMessage.error(t('common.operationFailed'))
  }
}

const deleteMessage = (msg: any) => {
  showCustomConfirm(
    t('common.deleteConfirmation'),
    t('common.deleteMessageConfirm'),
    async () => {
      try {
        await request.delete(`/messages/${msg.id}`)
        messages.value = messages.value.filter(m => m.id !== msg.id)
        if (!msg.isRead) unreadCount.value--
        ElMessage.success(t('common.deleteSuccess'))
      } catch (error) {
        ElMessage.error(t('common.deleteFailed'))
      }
    }
  )
}

const saveSettings = () => {
  ElMessage.success(t('common.settingsSaved'))
}

const getMessageIcon = (type: string) => {
  const map: any = {
    'SYSTEM': InfoFilled,
    'WARNING': WarningFilled,
    'PERSONAL': User,
    'TRANSACTION': Promotion
  }
  return map[type] || Bell
}

const getMessageColor = (type: string) => {
  const map: any = {
    'SYSTEM': '#409EFF',
    'WARNING': '#F56C6C',
    'PERSONAL': '#67C23A',
    'TRANSACTION': '#E6A23C'
  }
  return map[type] || '#909399'
}

const formatMsgType = (type: string) => {
  const map: any = {
    'SYSTEM': t('common.systemNotification'),
    'WARNING': t('common.academicWarning'),
    'PERSONAL': t('common.privateMessage'),
    'TRANSACTION': t('common.transactionReminder')
  }
  return map[type] || t('common.notification')
}

const formatDate = (date: any) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}
</script>

<style scoped>
.profile-page {
  padding: 20px;
}
.user-card {
  text-align: center;
}
.user-profile {
  padding: 20px 0;
}
.avatar-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}
.avatar-uploader {
  position: absolute;
  bottom: 0;
  right: 0;
}
.upload-btn {
  background-color: #409eff !important;
  color: #fff !important;
  border: none;
}
.username {
  margin: 10px 0;
  font-size: 20px;
  font-weight: bold;
}
.role-tag {
  margin-bottom: 10px;
}
.user-id {
  font-size: 14px;
  color: #909399;
}
.user-menu {
  margin-top: 20px;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  border-radius: 4px;
  margin-bottom: 5px;
  transition: all 0.3s;
  color: #606266;
}
.menu-item:hover {
  background-color: #f5f7fa;
  color: #409eff;
}
.menu-item.active {
  background-color: #ecf5ff;
  color: #409eff;
  font-weight: bold;
}
.menu-item .el-icon {
  margin-right: 12px;
  font-size: 18px;
}
.menu-item .badge {
  margin-left: auto;
}
.content-card {
  min-height: 600px;
}
.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.tab-title {
  margin-top: 0;
  margin-bottom: 25px;
  font-size: 18px;
  color: #303133;
}
.profile-form {
  max-width: 500px;
}
.message-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
.message-item {
  display: flex;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}
.message-item:hover {
  border-color: #409eff;
  background-color: #f9fbff;
}
.message-item.unread {
  background-color: #fdf6ec;
  border-color: #faecd8;
}
.message-icon {
  margin-right: 15px;
  display: flex;
  align-items: center;
}
.message-icon .el-icon {
  font-size: 24px;
}
.message-body {
  flex: 1;
}
.message-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}
.message-header .title {
  font-weight: bold;
  color: #303133;
}
.message-header .time {
  font-size: 12px;
  color: #909399;
}
.message-text {
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.message-actions {
  display: flex;
  align-items: center;
  margin-left: 15px;
}
.msg-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #909399;
}
.msg-content {
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
}
</style>
