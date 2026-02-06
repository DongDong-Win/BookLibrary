<template>
  <div class="notice-wrapper">
    <div class="notice-card">
      <div class="notice-header">
        <el-icon class="notice-icon"><Bell /></el-icon>
        <h2>公告</h2>
      </div>
      <div class="notice-content">
        <div class="notice-section">
          <h3><el-icon><New /></el-icon>最新公告</h3>
          <ul>
            <li><strong>2026年春节闭馆通知</strong><br>尊敬的读者：本馆将于2026年2月1日至2月10日闭馆，2月11日正常开放。给您带来不便，敬请谅解！<br><span class="announcement-date">2026-01-15</span></li>
            <li><strong>馆藏系统升级通知</strong><br>为了提供更好的服务，本馆将于2026年1月20日凌晨2:00-6:00进行馆藏系统升级维护，期间将暂停所有线上服务。<br><span class="announcement-date">2026-01-10</span></li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Star /></el-icon>活动通知</h3>
          <ul>
            <li><strong>2026年读书月系列活动</strong><br>主题："阅读·分享·成长"<br>时间：2026年3月1日-3月31日<br>内容：图书推荐、读书分享会、讲座、征文比赛等<br><span class="announcement-date">2026-02-01</span></li>
            <li><strong>青少年阅读推广活动</strong><br>时间：2026年2月15日（周日）14:00-16:00<br>地点：三楼多功能厅<br>内容：儿童文学作家讲座、互动游戏、图书赠送<br><span class="announcement-date">2026-02-05</span></li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Warning /></el-icon>重要提醒</h3>
          <ul>
            <li><strong>借阅规则调整通知</strong><br>自2026年3月1日起，本馆借阅规则将进行调整：每人最多可借阅图书数量从3本增加至5本，借阅期限保持30天不变。<br><span class="announcement-date">2026-02-10</span></li>
            <li><strong>安全注意事项</strong><br>请读者在馆内注意个人财物安全，不要将贵重物品随意放置。离开座位时，请随身携带重要物品。<br><span class="announcement-date">2026-01-01</span></li>
          </ul>
        </div>
      </div>
      <div class="notice-footer">
        <el-button type="primary" size="large" @click="router.push('/')">开始借阅</el-button>
      </div>
    </div>
  </div>
</template>


<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, New, Star, Warning } from '@element-plus/icons-vue'

const query = ref('')
const router = useRouter()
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  border-bottom: 2px solid #f0f0f0;
}

.notice-section ul {
  margin: 0;
  padding-left: 24px;
}

.notice-section li {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 16px;
}

.notice-section li:last-child {
  margin-bottom: 0;
}

.notice-section li strong {
  color: #667eea;
  font-weight: 600;
}

.announcement-date {
  font-size: 13px;
  color: #999;
  margin-top: 8px;
  display: inline-block;
}

.notice-footer {
  padding: 20px 40px 40px;
  text-align: center;
}

.notice-footer .el-button {
  padding: 12px 40px;
  font-size: 16px;
  border-radius: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

@media (max-width: 768px) {
  .notice-wrapper { padding: 20px; }
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  .notice-footer { padding: 20px 20px 30px; }
}
</style>