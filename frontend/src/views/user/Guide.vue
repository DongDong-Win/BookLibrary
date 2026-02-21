<template>
  <div class="notice-wrapper">
    <div class="notice-card">
      <div class="notice-header">
        <el-icon class="notice-icon"><Place /></el-icon>
        <h2>便民指引</h2>
      </div>
      <div class="notice-content">
        <div class="notice-section">
          <h3><el-icon><Location /></el-icon>服务设施</h3>
          <ul>
            <li>一楼：<strong>总服务台</strong>、<strong>自助借还机</strong>、休息区</li>
            <li>二楼：社科图书区、文学图书区、期刊阅读区</li>
            <li>三楼：自然科学图书区、电子阅览区、自习室</li>
            <li>各楼层均设有：洗手间、饮水机、充电插座</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><TakeawayBox /></el-icon>借阅流程</h3>
          <ul>
            <li>1. 携带身份证或读者证到服务台办理借阅卡（首次借阅）</li>
            <li>2. 在馆藏系统中查询所需图书的位置</li>
            <li>3. 到对应楼层找到图书</li>
            <li>4. 使用自助借还机或到服务台办理借阅手续</li>
            <li>5. 借阅期满前归还图书（可在自助机或服务台办理）</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><HelpFilled /></el-icon>常见问题</h3>
          <ul>
            <li>Q: 如何续借图书？<br>A: 可在微信公众号、官网或到馆办理续借，每本书可续借一次，续期30天</li>
            <li>Q: 借阅卡丢失怎么办？<br>A: 请及时到服务台挂失并补办，工本费5元</li>
            <li>Q: 可以在馆内拍照吗？<br>A: 可以，但请保持安静，不要影响其他读者</li>
          </ul>
        </div>
        <div class="notice-section">
          <h3><el-icon><Phone /></el-icon>联系方式</h3>
          <ul>
            <li>服务热线：<strong>400-123-4567</strong></li>
            <li>微信公众号：<strong>淘书馆服务</strong></li>
            <li>官网：<strong>www.taoshuguan.com</strong></li>
            <li>邮箱：<strong>service@taoshuguan.com</strong></li>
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
import { Place, Location, TakeawayBox, HelpFilled, Phone } from '@element-plus/icons-vue'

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
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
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
  color: #4CAF50;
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
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  border: none;
}

@media (max-width: 768px) {
  .notice-wrapper { padding: 20px; }
  .notice-header { padding: 30px 20px; }
  .notice-content { padding: 24px 20px; }
  .notice-footer { padding: 20px 20px 30px; }
}
</style>