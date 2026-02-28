<template>
  <div class="book-card" @click="$emit('click')">
    <div class="book-cover" :style="{ background: coverGradient }">
      <span class="book-cover-text">{{ book.title.charAt(0) }}</span>
    </div>
    <div class="book-info">
      <div class="book-title">{{ book.title }}</div>
      <div class="book-author">{{ book.author }}</div>
      <div class="book-category">{{ book.category }}</div>
      <div class="book-price">{{ book.price }}元</div>
      <div class="book-actions">
        <el-button 
          type="primary" 
          size="small" 
          @click.stop="handleBorrow"
          :disabled="!canBorrow"
        >
          {{ canBorrow ? '立即借阅' : '不可借阅' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Book {
  id: string
  title: string
  author: string
  category: string
  price: number
  available: boolean
}

const props = defineProps<{
  book: Book
}>()

const emit = defineEmits<{
  (e: 'borrow', bookId: string): void
  (e: 'click'): void
}>()

const coverGradient = computed(() => {
  const colors = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
  ]
  const index = parseInt(props.book.id) % colors.length
  return colors[index]
})

const canBorrow = computed(() => props.book.available)

const handleBorrow = () => {
  if (canBorrow.value) {
    emit('borrow', props.book.id)
  }
}
</script>

<style scoped>
/* // 基础卡片样式 */
.book-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.04);
  border: 1px solid #eee;
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.1);
  }
}

/* // 书籍封面样式 */
.book-cover {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.9);
  font-size: 40px;
  font-weight: bold;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  margin: 15px;

  &:hover {
    transform: scale(1.02);
  }
}

/* // 信息区域样式 */
.book-info {
  padding: 0 15px 15px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* // 标题样式 */
.book-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  transition: color 0.3s ease;

  &:hover {
    color: #667eea;
  }
}

/* // 作者样式 */
.book-author {
  font-size: 14px;
  color: #666;
}

/* // 分类样式 */
.book-category {
  font-size: 12px;
  color: #999;
}

/* // 价格样式 */
.book-price {
  font-size: 16px;
  font-weight: 600;
  color: #667eea;
  margin-top: 5px;
}

/* // 操作区域样式 */
.book-actions {
  margin-top: 10px;
}
/* 
// 按钮样式 */
.book-actions .el-button {
  width: 100%;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s ease;

  &:hover {
    background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  }

  &:disabled {
    background: #f5f5f5;
    color: #999;
  }
}
</style>