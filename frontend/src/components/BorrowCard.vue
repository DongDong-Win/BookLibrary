<template>
  <div class="borrow-card">
    <div class="borrow-status-bar" :class="statusClass">
      <span class="status-text">{{ statusText }}</span>
      <div class="borrow-status-indicator"></div>
    </div>
    <div class="borrow-card-body">
      <div class="borrow-book-cover" :style="{ background: coverGradient }">
        <span class="borrow-book-cover-text">{{ record.bookTitle.charAt(0) }}</span>
      </div>
      <div class="borrow-book-info">
        <div class="borrow-book-title">{{ record.bookTitle }}</div>
        <div class="borrow-book-meta">
          <div class="borrow-book-time">
            <el-icon class="time-icon"><Clock /></el-icon>
            借阅日期：{{ formatDate(record.borrow_time) }}
          </div>
          <div class="borrow-book-time" :class="{ overdue: isRecordOverdue }">
            <el-icon class="time-icon"><Clock /></el-icon>
            归还日期：{{ record.return_time ? formatDate(record.return_time) : '未归还' }}
          </div>
          <div v-if="isRecordOverdue" class="overdue-warning">
            <el-icon class="warning-icon"><WarningFilled /></el-icon>
            已逾期 {{ overdueDays }} 天
          </div>
        </div>
      </div>
    </div>
    <div class="borrow-card-footer">
      <el-button 
        v-if="record.status === 0" 
        type="primary" 
        class="return-btn-full"
        @click="handleReturn"
      >
        归还图书
      </el-button>
      <el-button v-else disabled class="return-btn-full">已完成</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatDate, isOverdue, getCoverGradient } from '../utils/common'
import { Clock, WarningFilled } from '@element-plus/icons-vue'

interface BorrowRecord {
  id: string
  bookId: string
  bookTitle: string
  borrow_time: string
  return_time: string | null
  status: number // 0: 借阅中, 1: 已归还
}

const props = defineProps<{
  record: BorrowRecord
}>()

const emit = defineEmits<{
  (e: 'return', record: BorrowRecord): void
}>()

const statusClass = computed(() => {
  if (props.record.status === 1) return 'returned'
  if (isRecordOverdue.value) return 'overdue'
  return ''
})

const statusText = computed(() => {
  if (props.record.status === 1) return '已归还'
  if (isRecordOverdue.value) return '逾期'
  return '借阅中'
})

const isRecordOverdue = computed(() => {
  if (props.record.status === 1) return false
  return isOverdue(props.record.borrow_time)
})

const overdueDays = computed(() => {
  if (props.record.status === 1) return 0
  const borrowDate = new Date(props.record.borrow_time)
  const now = new Date()
  const diffTime = now.getTime() - borrowDate.getTime()
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return Math.max(0, diffDays - 30)
})

const coverGradient = computed(() => {
  return getCoverGradient(props.record.bookId)
})

// formatDate 函数已从 utils/common.ts 导入

const handleReturn = () => {
  emit('return', props.record)
}
</script>

<style scoped lang="scss">
@import './common/styles/card.scss';

// 借阅卡片特有样式覆盖
.borrow-card:hover .borrow-book-cover {
  transform: scale(1.05) rotate(2deg);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.2);
}

.borrow-card:hover .borrow-book-title {
  color: #667eea;
}

.borrow-card:hover .borrow-card-footer {
  background: rgba(102, 126, 234, 0.06);
  transition: all 0.3s ease;
}

.return-btn-full {
  padding: 12px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.return-btn-full:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.3);
}

.return-btn-full.el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
}

.return-btn-full.el-button--primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.return-btn-full:disabled {
  background: #f0f0f0;
  color: #999;
  border: 1px solid #e0e0e0;
}

@media (max-width: 768px) {
  .borrow-card {
    padding: 0;
  }
  
  .borrow-card-body {
    padding: 20px;
    gap: 16px;
  }
  
  .borrow-book-cover {
    width: 80px;
    height: 100px;
  }
  
  .borrow-book-title {
    font-size: 16px;
  }
  
  .borrow-book-time {
    font-size: 13px;
  }
  
  .borrow-card-footer {
    padding: 14px 20px 20px;
  }
  
  .return-btn-full {
    padding: 10px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .borrow-card-body {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .borrow-book-cover {
    margin-bottom: 16px;
  }
  
  .borrow-book-time {
    justify-content: center;
  }
}
</style>