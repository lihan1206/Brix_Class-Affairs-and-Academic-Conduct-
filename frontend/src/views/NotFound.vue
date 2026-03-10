<template>
  <div class="error-page">
    <div class="error-container">
      <div class="error-code">404</div>
      <div class="error-illustration">
        <!-- 校园场景插画模拟 -->
        <div class="campus-scene">
          <div class="building"></div>
          <div class="tree"></div>
          <div class="student"></div>
        </div>
      </div>
      <div class="error-message">
        <h2>抱歉，您访问的页面迷路了</h2>
        <p>可能是校园里的路标换了，或者是您输入的地址有误。</p>
      </div>
      <div class="error-actions">
        <el-button type="primary" size="large" @click="$router.push('/')">返回首页</el-button>
        <el-button size="large" @click="$router.back()">返回上一页</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.error-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
}

.error-container {
  text-align: center;
  max-width: 600px;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: #1976D2;
  opacity: 0.1;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -100%);
  z-index: 0;
}

.error-illustration {
  margin-bottom: 40px;
  position: relative;
  z-index: 1;
}

.campus-scene {
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
}

.building { width: 100px; height: 150px; background: #ddd; border-radius: 4px; }
.tree { width: 40px; height: 80px; background: #4CAF50; border-radius: 50% 50% 0 0; }
.student { width: 30px; height: 60px; background: #FF9800; border-radius: 4px; }

.error-message h2 {
  font-size: 24px;
  color: #303133;
  margin-bottom: 16px;
}

.error-message p {
  color: #757575;
  margin-bottom: 32px;
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>
