<template>
  <div class="login-container">
    <!-- Left Hero Section -->
    <div class="hero-section">
      <div class="hero-bg-animation">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      
      <div class="hero-content">
        <div class="brand-wrapper">
          <div class="logo-circle">
            <el-icon :size="48" color="#1890ff"><School /></el-icon>
          </div>
          <h1 class="system-title">智慧校园 · 云端管理</h1>
        </div>
        
        <p class="slogan">致力于打造新一代智能化、数据化、人性化的教育管理服务平台</p>
        
        <div class="feature-grid">
          <div class="feature-item">
            <div class="feature-icon"><el-icon><DataAnalysis /></el-icon></div>
            <div class="feature-text">
              <h3>数据洞察</h3>
              <p>多维度学情分析与可视化报表</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Connection /></el-icon></div>
            <div class="feature-text">
              <h3>高效协同</h3>
              <p>打破信息孤岛，实现家校互联</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Timer /></el-icon></div>
            <div class="feature-text">
              <h3>智能预警</h3>
              <p>实时监控学业状态，防患未然</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon"><el-icon><Document /></el-icon></div>
            <div class="feature-text">
              <h3>无纸化办公</h3>
              <p>全流程在线审批与档案管理</p>
            </div>
          </div>
        </div>
      </div>
      
      <div class="hero-footer">
        <p>© 2026 Smart Campus Management System. All Rights Reserved.</p>
      </div>
    </div>

    <!-- Right Form Section -->
    <div class="form-section">
      <div class="form-wrapper">
        <div class="form-header">
          <h2 class="welcome-text">欢迎登录</h2>
          <p class="subtitle">请使用您的账号和密码访问系统</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名 / 学号 / 工号"
              :prefix-icon="User"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
          </div>

          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>

  
        </el-form>

        <div class="quick-access">
          <el-divider>快速体验</el-divider>
          <div class="account-tags">
            <el-tooltip content="拥有所有权限" placement="top">
              <el-tag effect="light" @click="fillAccount('admin')">管理员</el-tag>
            </el-tooltip>
            <el-tooltip content="班级管理与教学" placement="top">
              <el-tag type="success" effect="light" @click="fillAccount('teacher1')">教师</el-tag>
            </el-tooltip>
            <el-tooltip content="个人学习与查询" placement="top">
              <el-tag type="warning" effect="light" @click="fillAccount('student1')">学生</el-tag>
            </el-tooltip>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, School, DataAnalysis, Connection, Timer, Document } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const rememberMe = ref(false)
const loginFormRef = ref()

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      loading.value = true
      try {
        const success = await userStore.login(loginForm)
        if (success) {
          ElMessage.success('登录成功，欢迎回来！')
          router.push('/')
        } else {
          ElMessage.error('用户名或密码错误')
        }
      } catch (error) {
        ElMessage.error('登录异常，请稍后再试')
      } finally {
        loading.value = false
      }
    }
  })
}

const fillAccount = (role: string) => {
  loginForm.username = role
  loginForm.password = '123456'
  ElMessage.info(`已自动填充${role}账号`)
}
</script>

<style scoped>
.login-container {
  display: flex;
  min-height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* Left Hero Section */
.hero-section {
  flex: 0 0 45%;
  background: linear-gradient(135deg, #001529 0%, #003a70 100%);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px;
  color: #fff;
  overflow: hidden;
}

/* Dynamic Background Animation */
.hero-bg-animation {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
  animation: float 20s infinite ease-in-out;
}

.shape-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.shape-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  right: -50px;
  animation-delay: -5s;
}

.shape-3 {
  width: 150px;
  height: 150px;
  top: 40%;
  right: 10%;
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, 30px); }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 600px;
  width: 100%;
}

.brand-wrapper {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.logo-circle {
  width: 64px;
  height: 64px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
}

.system-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.slogan {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 60px;
  line-height: 1.6;
  font-weight: 300;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  background: rgba(255, 255, 255, 0.05);
  padding: 20px;
  border-radius: 12px;
  backdrop-filter: blur(10px);
  transition: transform 0.3s;
  border: 1px solid rgba(255,255,255,0.1);
}

.feature-item:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.1);
}

.feature-icon {
  margin-right: 15px;
  font-size: 24px;
  color: #40a9ff;
  background: rgba(255,255,255,0.1);
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-text h3 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
}

.feature-text p {
  margin: 0;
  font-size: 13px;
  opacity: 0.7;
  line-height: 1.4;
}

.hero-footer {
  position: absolute;
  bottom: 30px;
  font-size: 12px;
  opacity: 0.5;
  z-index: 1;
}

/* Right Form Section */
.form-section {
  flex: 1;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-wrapper {
  width: 100%;
  max-width: 400px;
  animation: slideIn 0.6s ease-out;
}

@keyframes slideIn {
  from { opacity: 0; transform: translateX(20px); }
  to { opacity: 1; transform: translateX(0); }
}

.form-header {
  margin-bottom: 40px;
  text-align: left;
}

.welcome-text {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 10px 0;
}

.subtitle {
  color: #8c8c8c;
  font-size: 16px;
  margin: 0;
}

.login-form :deep(.el-input__wrapper) {
  padding: 8px 15px;
  box-shadow: 0 0 0 1px #d9d9d9 inset;
  border-radius: 6px;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1890ff inset !important;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.submit-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 6px;
  background: linear-gradient(to right, #1890ff, #096dd9);
  border: none;
  transition: all 0.3s;
}

.submit-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.3);
}

.register-hint {
  margin-top: 24px;
  text-align: center;
  font-size: 14px;
  color: #666;
}

.quick-access {
  margin-top: 40px;
}

.account-tags {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.account-tags .el-tag {
  cursor: pointer;
  padding: 16px 20px;
  font-size: 13px;
  transition: all 0.2s;
}

.account-tags .el-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

/* Responsive */
@media (max-width: 992px) {
  .hero-section {
    display: none;
  }
  
  .form-section {
    background: url('https://gw.alipayobjects.com/zos/rmsportal/TVYTbAXWheQpRcWDaDMu.svg') no-repeat center center;
    background-size: cover;
  }
  
  .form-wrapper {
    background: rgba(255, 255, 255, 0.95);
    padding: 40px;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(0,0,0,0.1);
    backdrop-filter: blur(10px);
  }
}
</style>