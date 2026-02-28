<template>
  <div class="tabs-container">
    <div class="tabs">
      <div 
        v-for="tab in tabs" 
        :key="tab.value"
        class="tab-item"
        :class="{ active: activeTab === tab.value }"
        @click="handleTabClick(tab.value)"
      >
        {{ tab.label }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'

interface Tab {
  label: string
  value: string
}

const props = defineProps<{
  tabs: Tab[]
  activeTab: string
}>()

const emit = defineEmits<{
  (e: 'tabChange', value: string): void
}>()

const handleTabClick = (value: string) => {
  emit('tabChange', value)
}
</script>

<style scoped>
.tabs-container {
  margin: 20px 0;
}

.tabs {
  display: flex;
  background: #fff;
  border-radius: 20px;
  padding: 8px;
  box-shadow: 0 2px 15px rgba(102, 126, 234, 0.08);
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.tabs::-webkit-scrollbar {
  display: none;
}

.tab-item {
  flex: 1;
  min-width: 100px;
  text-align: center;
  padding: 14px 24px;
  border-radius: 14px;
  cursor: pointer;
  font-weight: 500;
  color: #666;
  transition: all 0.3s ease;
}

.tab-item:hover {
  background: rgba(102, 126, 234, 0.08);
  color: #333;
}

.tab-item.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

@media (max-width: 768px) {
  .tabs {
    justify-content: flex-start;
  }
  
  .tab-item {
    flex: none;
    margin-right: 8px;
    min-width: auto;
    padding: 10px 16px;
  }
  
  .tab-item:last-child {
    margin-right: 0;
  }
}
</style>