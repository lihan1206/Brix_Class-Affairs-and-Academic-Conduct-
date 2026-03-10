<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="app-sidebar">
      <div class="logo-container" :class="{ 'collapsed': isCollapse }">
        <el-icon :size="28" color="#ffffff"><School /></el-icon>
        <h1 v-show="!isCollapse">智慧校园管理</h1>
      </div>
      
      <el-menu
        :router="true"
        :default-active="$route.path"
        class="el-menu-vertical"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="transparent"
        text-color="rgba(255,255,255,0.7)"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/">
          <el-icon><DataBoard /></el-icon>
          <template #title>首页仪表盘</template>
        </el-menu-item>
        
        <el-menu-item index="/classes" v-if="canManage">
          <el-icon><Management /></el-icon>
          <template #title>班级管理</template>
        </el-menu-item>
        
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Briefcase /></el-icon>
            <span>班级事务</span>
          </template>
          <el-menu-item index="/class-committee">班委成员</el-menu-item>
          <el-menu-item index="/class-meetings">班会记录</el-menu-item>
          <el-menu-item index="/class-address-book">班级通讯录</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="2">
          <template #title>
             <el-icon><TrendCharts /></el-icon>
             <span>学风建设</span>
          </template>
          <el-menu-item index="/academic-dashboard">学风仪表盘</el-menu-item>
          <el-menu-item index="/attendance">考勤管理</el-menu-item>
          <el-menu-item index="/homework">作业管理</el-menu-item>
          <el-menu-item index="/grades">成绩管理</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="3" v-if="canManage">
          <template #title>
            <el-icon><Warning /></el-icon>
            <span>学业预警</span>
          </template>
          <el-menu-item index="/warning-rules">预警规则</el-menu-item>
          <el-menu-item index="/academic-warnings">预警信息与干预</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="6">
          <template #title>
             <el-icon><Bell /></el-icon>
             <span>事务通知</span>
          </template>
          <el-menu-item index="/publish-transaction" v-if="canManage">事务发布</el-menu-item>
          <el-menu-item index="/transactions" v-if="canManage">事务管理</el-menu-item>
          <el-menu-item index="/notifications">通知公告</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="5" v-if="canManage">
          <template #title>
             <el-icon><PieChart /></el-icon>
             <span>数据分析</span>
          </template>
          <el-menu-item index="/academic-analysis">学风分析</el-menu-item>
          <el-menu-item index="/affairs-analysis">事务分析</el-menu-item>
          <el-menu-item index="/comprehensive-reports">综合报表</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/system-management" v-if="userStore.user?.role === 'ADMIN'">
          <el-icon><Setting /></el-icon>
          <template #title>系统管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container class="main-container">
      <el-header height="64px" class="app-header">
        <div class="header-left">
           <el-button link @click="isCollapse = !isCollapse" class="collapse-btn">
              <el-icon :size="20"><Expand v-if="isCollapse" /><Fold v-else /></el-icon>
           </el-button>
           
           <el-breadcrumb separator="/" class="app-breadcrumb">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="$route.name !== 'dashboard'">
                {{ routeNames[$route.name as string] || $route.meta.title || $route.name }}
              </el-breadcrumb-item>
           </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <div class="action-item" @click="$router.push('/notifications')">
            <el-badge is-dot class="notification-badge">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </div>
          
          <el-dropdown trigger="click" class="user-dropdown">
            <div class="user-profile">
              <el-avatar :size="32" :src="userStore.user?.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
              <span class="username">{{ userStore.user?.fullName || userStore.user?.username }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <div class="user-info-header">
                  <p class="role-badge">{{ formatRole(userStore.user?.role) }}</p>
                </div>
                <el-dropdown-item @click="$router.push('/profile')">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout" style="color: #f56c6c">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="app-main">
        <div class="main-content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
        
        <div class="app-footer">
          <p>© 2026 Smart Campus Management System</p>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { 
  DataBoard, Management, TrendCharts, Bell, Warning, Setting, 
  User, PieChart, Expand, Fold, ArrowDown, SwitchButton, School, Briefcase
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const isCollapse = ref(false)

const canManage = computed(() => ['ADMIN', 'TEACHER'].includes(userStore.user?.role || ''))

const routeNames: Record<string, string> = {
  'dashboard': '首页仪表盘',
  'classes': '班级管理',
  'class-detail': '班级详情',
  'attendance': '考勤管理',
  'grades': '成绩管理',
  'homework': '作业管理',
  'class-committee': '班委成员',
  'class-meetings': '班会记录',
  'class-address-book': '班级通讯录',
  'academic-dashboard': '学风仪表盘',
  'academic-warnings': '学业预警',
  'warning-rules': '预警规则',
  'notifications': '通知公告',
  'transactions': '事务管理',
  'publish-transaction': '事务发布',
  'academic-analysis': '学风分析',
  'affairs-analysis': '事务分析',
  'comprehensive-reports': '综合报表',
  'system-management': '系统管理',
  'profile': '个人中心'
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const formatRole = (role: string | undefined) => {
  const map: Record<string, string> = {
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return role ? map[role] || role : '访客'
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  background-color: var(--bg-color);
}

/* Sidebar Styling */
.app-sidebar {
  background: #001529;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  z-index: 10;
  transition: width 0.3s cubic-bezier(0.2, 0, 0, 1) 0s;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
}

.logo-container {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  background: #002140;
  color: #fff;
  overflow: hidden;
  transition: all 0.3s;
  flex-shrink: 0;
}

.logo-container.collapsed {
  padding: 0;
  justify-content: center;
}

.logo-container h1 {
  margin-left: 12px;
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
  color: #fff;
}

.el-menu-vertical {
  border-right: none;
  flex: 1;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 0;
}

:deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: #fff !important;
}

:deep(.el-sub-menu__title:hover),
:deep(.el-menu-item:hover) {
  color: #fff !important;
}

/* Header Styling */
.app-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  z-index: 9;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 18px;
  color: #595959;
  margin-right: 20px;
  padding: 0;
}

.collapse-btn:hover {
  color: #1890ff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.action-item {
  cursor: pointer;
  padding: 0 10px;
  color: #595959;
  transition: all 0.3s;
  position: relative;
  z-index: 1;
}

:deep(.notification-badge .el-badge__content) {
  pointer-events: none;
}

.action-item:hover {
  color: #1890ff;
}

.user-profile {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.3s;
}

.user-profile:hover {
  background: rgba(0, 0, 0, 0.025);
}

.username {
  margin: 0 8px;
  font-size: 14px;
  color: rgba(0, 0, 0, 0.85);
  font-weight: 500;
}

.user-info-header {
  padding: 8px 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 4px;
  text-align: center;
}

.role-badge {
  display: inline-block;
  background: #e6f7ff;
  color: #1890ff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  margin: 0;
}

/* Main Content Styling */
.app-main {
  background-color: #f0f2f5;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.main-content-wrapper {
  flex: 1;
}

.app-footer {
  text-align: center;
  padding: 20px 0 0;
  color: rgba(0, 0, 0, 0.45);
  font-size: 14px;
}

/* Transitions */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(10px);
}
</style>