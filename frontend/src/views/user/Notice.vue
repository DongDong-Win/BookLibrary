<template>
  <div class="notice-wrapper">
    <div class="notice-card">
      <div class="notice-header">
        <el-icon class="notice-icon"><InfoFilled /></el-icon>
        <h2>入馆须知</h2>
      </div>
      <div class="notice-content">
        <div class="notice-section">
          <h3><el-icon><Reading /></el-icon>借阅规则</h3>
          <ul>
            <li>每位读者最多可借阅 <strong>3</strong> 本图书</li>
            <li>借阅期限为 <strong>30</strong> 天，到期前可续借一次</li>
            <li>借阅期满请准时归还，逾期将影响借阅权限</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Coin /></el-icon>损坏与丢失</h3>
          <ul>
            <li>请爱护图书，不得涂改、批注或撕页</li>
            <li>图书丢失或严重损坏，需按原价 <strong>2倍</strong> 赔偿</li>
            <li>轻微损坏需支付 <strong>5元</strong> 修补费用</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Clock /></el-icon>开放时间</h3>
          <ul>
            <li>周一至周五: <strong>9:00 - 21:00</strong></li>
            <li>周六至周日: <strong>10:00 - 18:00</strong></li>
            <li>法定节假日闭馆</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><ChatDotRound /></el-icon>温馨提示</h3>
          <ul>
            <li>入馆时请保持安静，营造良好阅读环境</li>
            <li>请将手机调至静音或振动模式</li>
            <li>贵重物品请自行保管，如有丢失概不负责</li>
            <li>如有疑问，请咨询前台工作人员</li>
          </ul>
        </div>
      </div>
      <div class="notice-footer">
        <el-button type="primary" size="large" @click="router.push('/home')">开始借阅</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { ElMessage } from 'element-plus'
import { InfoFilled, Reading, Coin, Clock, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
</script>

<style scoped>
.notice-wrapper {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}

.notice-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  overflow: hidden;
}

.notice-header {
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  padding: 40px;
  text-align: center;
  color: #fff;
}

.notice-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.notice-header h2 {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
}

.notice-content {
  padding: 40px;
}

.notice-section {
  margin-bottom: 32px;
}

.notice-section:last-child {
  margin-bottom: 0;
}

.notice-section h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #FFF6E5;
}

.notice-section ul {
  margin: 0;
  padding-left: 24px;
}

.notice-section li {
  font-size: 15px;
  color: #666;
  line-height: 2;
}

.notice-section li strong {
  color: #FF7A2F;
  font-weight: 600;
}

.notice-footer {
  padding: 20px 40px 40px;
  text-align: center;
}

.notice-footer .el-button {
  padding: 12px 40px;
  font-size: 16px;
  border-radius: 24px;
  background: linear-gradient(135deg, #FF7A2F 0%, #FF9A4D 100%);
  border: none;
}

@media (max-width: 768px) {
  .notice-wrapper { padding: 20px; }
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  .notice-footer { padding: 20px 20px 30px; }
}
</style>
