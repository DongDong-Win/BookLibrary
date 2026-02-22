<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <div class="error-code">404</div>
      <div class="error-icon">
        <el-icon :size="120"><WarningFilled /></el-icon>
      </div>
      <h1 class="error-title">页面未找到</h1>
      <p class="error-desc">抱歉，您访问的页面不存在或已被移除</p>
      <div class="error-actions">
        <el-button type="primary" size="large" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
        <el-button size="large" @click="goBack">
          <el-icon><Back /></el-icon>
          返回上页
        </el-button>
      </div>
      <div class="error-tips">
        <p>您可以尝试：</p>
        <ul>
          <li>检查网址是否正确</li>
          <li>返回首页重新浏览</li>
          <li>联系管理员反馈问题</li>
        </ul>
      </div>
    </div>
    <div class="floating-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { WarningFilled, HomeFilled, Back } from '@element-plus/icons-vue'

const router = useRouter()

const goHome = () => {
  router.push('/home')
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.not-found-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.not-found-content {
  text-align: center;
  z-index: 10;
  padding: 60px 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.2);
  max-width: 500px;
  width: 90%;
  animation: fadeInUp 0.8s ease-out;
}

.error-code {
  font-size: 140px;
  font-weight: 800;
  line-height: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 0px;
  text-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.error-icon {
  color: #764ba2;
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

.error-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 12px;
}

.error-desc {
  font-size: 16px;
  color: #666;
  margin-bottom: 35px;
  line-height: 1.6;
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 35px;
}

.error-actions .el-button {
  padding: 12px 28px;
  font-size: 15px;
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.error-actions .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.error-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.5);
}

.error-actions .el-button:not(.el-button--primary) {
  border: 2px solid #e0e0e0;
  background: #fff;
  color: #666;
}

.error-actions .el-button:not(.el-button--primary):hover {
  border-color: #667eea;
  color: #667eea;
  transform: translateY(-2px);
}

.error-tips {
  text-align: left;
  background: #f8f9ff;
  padding: 20px 25px;
  border-radius: 12px;
  border-left: 4px solid #667eea;
}

.error-tips p {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.error-tips ul {
  margin: 0;
  padding-left: 20px;
}

.error-tips li {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.floating-shapes {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
}

.shape-1 {
  width: 300px;
  height: 300px;
  background: #fff;
  top: -100px;
  left: -100px;
  animation: floatShape 8s ease-in-out infinite;
}

.shape-2 {
  width: 200px;
  height: 200px;
  background: #fff;
  bottom: -50px;
  right: -50px;
  animation: floatShape 6s ease-in-out infinite reverse;
}

.shape-3 {
  width: 150px;
  height: 150px;
  background: #fff;
  top: 50%;
  left: 10%;
  animation: floatShape 7s ease-in-out infinite;
}

.shape-4 {
  width: 100px;
  height: 100px;
  background: #fff;
  top: 20%;
  right: 15%;
  animation: floatShape 5s ease-in-out infinite reverse;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes floatShape {
  0%, 100% {
    transform: translate(0, 0) rotate(0deg);
  }
  25% {
    transform: translate(20px, -20px) rotate(90deg);
  }
  50% {
    transform: translate(0, -40px) rotate(180deg);
  }
  75% {
    transform: translate(-20px, -20px) rotate(270deg);
  }
}

@media (max-width: 576px) {
  .not-found-content {
    padding: 40px 25px;
  }
  
  .error-code {
    font-size: 100px;
    margin-bottom: -20px;
  }
  
  .error-icon .el-icon {
    font-size: 80px !important;
  }
  
  .error-title {
    font-size: 22px;
  }
  
  .error-desc {
    font-size: 14px;
  }
  
  .error-actions {
    flex-direction: column;
  }
  
  .error-actions .el-button {
    width: 100%;
  }
}
</style>
