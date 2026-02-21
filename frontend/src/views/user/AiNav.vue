<template>
  <div class="notice-wrapper">
    <div class="notice-card">
      <div class="notice-header">
        <el-icon class="notice-icon"><Cpu /></el-icon>
        <h2>AI导航</h2>
      </div>
      <div class="notice-content">
        <div class="notice-section">
          <h3><el-icon><MagicStick /></el-icon>AI推荐图书</h3>
          <ul>
            <li>基于您的阅读历史，智能推荐您可能感兴趣的图书</li>
            <li>根据您的阅读偏好，为您推荐同类别的优质图书</li>
            <li>结合当前热门话题，推荐相关主题的图书</li>
            <li>个性化推荐算法，持续学习您的阅读习惯</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Search /></el-icon>智能检索</h3>
          <ul>
            <li>支持自然语言查询，例如："推荐几本关于人工智能的入门书籍"</li>
            <li>模糊搜索功能，即使输入不完全准确也能找到相关图书</li>
            <li>多维度搜索，可按作者、出版社、出版年份等条件组合查询</li>
            <li>语音搜索功能，方便您快速查找图书</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Timer /></el-icon>个性化阅读计划</h3>
          <ul>
            <li>根据您的阅读速度，为您制定合理的阅读计划</li>
            <li>设置阅读目标，系统会提醒您完成每日阅读任务</li>
            <li>跟踪您的阅读进度，生成阅读统计报告</li>
            <li>推荐适合不同时间段的阅读内容</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><ChatLineRound /></el-icon>AI问答助手</h3>
          <ul>
            <li>解答关于图书馆服务的常见问题</li>
            <li>提供图书相关的背景知识和解读</li>
            <li>帮助您了解图书馆的各项设施和服务</li>
            <li>24小时在线，随时为您提供帮助</li>
          </ul>
        </div>
      </div>
      <div class="notice-footer">
        <el-button type="primary" size="large" @click="router.push('/home')">开始借阅</el-button>
      </div>
    </div>
  </div>
</template>


<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Cpu, MagicStick, Search, Timer, ChatLineRound } from '@element-plus/icons-vue'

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
  background: linear-gradient(135deg, #1E88E5 0%, #2196F3 100%);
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
  margin-bottom: 12px;
}

.notice-section li:last-child {
  margin-bottom: 0;
}

.notice-section li strong {
  color: #1E88E5;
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
  background: linear-gradient(135deg, #1E88E5 0%, #2196F3 100%);
  border: none;
}

@media (max-width: 768px) {
  .notice-wrapper { padding: 20px; }
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  .notice-footer { padding: 20px 20px 30px; }
}
</style>