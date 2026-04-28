<template>
  <div class="map-container">
    <header class="header">
      <div class="header-left">
        <h1 class="logo">TileCraft</h1>
        <span class="user-info">欢迎, {{ authStore.username }}</span>
      </div>
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </header>
    
    <div class="main-content">
      <aside class="sidebar">
        <div class="toolbar">
          <h3>选择放置类型</h3>
          <div class="tool-buttons">
            <button 
              class="tool-btn" 
              :class="{ active: selectedType === 'FARM' }"
              @click="selectedType = 'FARM'"
            >
              <span class="icon farm-icon">🌾</span>
              <span class="label">农田</span>
            </button>
            <button 
              class="tool-btn" 
              :class="{ active: selectedType === 'POWER' }"
              @click="selectedType = 'POWER'"
            >
              <span class="icon power-icon">⚡</span>
              <span class="label">电站</span>
            </button>
            <button 
              class="tool-btn" 
              :class="{ active: selectedType === 'FACTORY' }"
              @click="selectedType = 'FACTORY'"
            >
              <span class="icon factory-icon">🏭</span>
              <span class="label">工厂</span>
            </button>
            <button 
              class="tool-btn" 
              :class="{ active: selectedType === 'EMPTY' }"
              @click="selectedType = 'EMPTY'"
            >
              <span class="icon empty-icon">🗑️</span>
              <span class="label">清除</span>
            </button>
          </div>
        </div>
        
        <div class="rules-box">
          <h3>游戏规则</h3>
          <ul class="rules-list">
            <li>🌾 <strong>农田</strong>: 相邻有电站时进入增强状态</li>
            <li>⚡ <strong>电站</strong>: 为周围格子提供电力</li>
            <li>🏭 <strong>工厂</strong>: 
              <ul>
                <li>无电力时停工</li>
                <li>周围有农田会消耗农田</li>
              </ul>
            </li>
          </ul>
        </div>
        
        <div class="legend-box">
          <h3>颜色图例</h3>
          <div class="legend-items">
            <div class="legend-item">
              <span class="color-box empty"></span>
              <span>空地</span>
            </div>
            <div class="legend-item">
              <span class="color-box farm"></span>
              <span>农田 (正常)</span>
            </div>
            <div class="legend-item">
              <span class="color-box farm-enhanced"></span>
              <span>农田 (增强)</span>
            </div>
            <div class="legend-item">
              <span class="color-box power"></span>
              <span>电站</span>
            </div>
            <div class="legend-item">
              <span class="color-box factory"></span>
              <span>工厂 (正常)</span>
            </div>
            <div class="legend-item">
              <span class="color-box factory-shutdown"></span>
              <span>工厂 (停工)</span>
            </div>
          </div>
        </div>
      </aside>
      
      <main class="grid-area">
        <div v-if="loading" class="loading">加载中...</div>
        <div v-else class="grid-container">
          <div 
            v-for="cell in sortedCells" 
            :key="`${cell.x}-${cell.y}`"
            class="cell"
            :class="getCellClass(cell)"
            @click="handleCellClick(cell)"
            :title="getCellTitle(cell)"
          >
            <span class="cell-icon">{{ getCellIcon(cell) }}</span>
          </div>
        </div>
      </main>
    </div>
    
    <div v-if="message" class="message" :class="{ error: isError }">
      {{ message }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { getGrid, placeCell } from '../api/grid'

const authStore = useAuthStore()
const router = useRouter()

const loading = ref(false)
const cells = ref([])
const selectedType = ref('FARM')
const message = ref('')
const isError = ref(false)

const GRID_SIZE = 20

const sortedCells = computed(() => {
  const result = []
  for (let y = 0; y < GRID_SIZE; y++) {
    for (let x = 0; x < GRID_SIZE; x++) {
      const cell = cells.value.find(c => c.x === x && c.y === y)
      if (cell) {
        result.push(cell)
      }
    }
  }
  return result
})

async function loadGrid() {
  loading.value = true
  try {
    cells.value = await getGrid()
  } catch (e) {
    showMessage(e.response?.data?.message || '加载地图失败', true)
  } finally {
    loading.value = false
  }
}

function getCellClass(cell) {
  const classes = []
  classes.push(cell.type.toLowerCase())
  
  if (cell.status === 'ENHANCED') {
    classes.push('enhanced')
  } else if (cell.status === 'SHUTDOWN') {
    classes.push('shutdown')
  }
  
  return classes
}

function getCellIcon(cell) {
  switch (cell.type) {
    case 'FARM': return '🌾'
    case 'POWER': return '⚡'
    case 'FACTORY': return '🏭'
    default: return ''
  }
}

function getCellTitle(cell) {
  let title = `位置: (${cell.x}, ${cell.y})`
  title += `\n类型: ${getTypeLabel(cell.type)}`
  if (cell.status !== 'NORMAL') {
    title += `\n状态: ${getStatusLabel(cell.status)}`
  }
  return title
}

function getTypeLabel(type) {
  const labels = {
    'EMPTY': '空地',
    'FARM': '农田',
    'POWER': '电站',
    'FACTORY': '工厂'
  }
  return labels[type] || type
}

function getStatusLabel(status) {
  const labels = {
    'NORMAL': '正常',
    'ENHANCED': '增强',
    'SHUTDOWN': '停工'
  }
  return labels[status] || status
}

async function handleCellClick(cell) {
  try {
    cells.value = await placeCell(cell.x, cell.y, selectedType.value)
    showMessage('操作成功', false)
  } catch (e) {
    showMessage(e.response?.data?.message || '操作失败', true)
  }
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}

function showMessage(msg, error) {
  message.value = msg
  isError.value = error
  setTimeout(() => {
    message.value = ''
  }, 3000)
}

onMounted(() => {
  loadGrid()
})
</script>

<style scoped>
.map-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: white;
  padding: 16px 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.user-info {
  color: #666;
  font-size: 14px;
}

.logout-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  background: #e74c3c;
  color: white;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.logout-btn:hover {
  background: #c0392b;
}

.main-content {
  flex: 1;
  display: flex;
  padding: 20px;
  gap: 20px;
}

.sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.toolbar, .rules-box, .legend-box {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.toolbar h3, .rules-box h3, .legend-box h3 {
  font-size: 16px;
  margin-bottom: 16px;
  color: #333;
}

.tool-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tool-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border: 2px solid #eee;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.tool-btn:hover {
  border-color: #667eea;
}

.tool-btn.active {
  border-color: #667eea;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
}

.icon {
  font-size: 24px;
}

.label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.rules-list {
  list-style: none;
  font-size: 13px;
  color: #555;
  line-height: 1.8;
}

.rules-list li {
  margin-bottom: 10px;
}

.rules-list ul {
  list-style: disc;
  margin-left: 24px;
  margin-top: 4px;
}

.legend-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #555;
}

.color-box {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  border: 1px solid #ddd;
}

.color-box.empty { background: #f5f5f5; }
.color-box.farm { background: #4caf50; }
.color-box.farm-enhanced { background: #8bc34a; border: 2px solid #ffd700; }
.color-box.power { background: #ff9800; }
.color-box.factory { background: #2196f3; }
.color-box.factory-shutdown { background: #607d8b; }

.grid-area {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.loading {
  color: white;
  font-size: 18px;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(20, 30px);
  grid-template-rows: repeat(20, 30px);
  gap: 2px;
  background: rgba(0, 0, 0, 0.2);
  padding: 8px;
  border-radius: 8px;
}

.cell {
  width: 30px;
  height: 30px;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.2s, box-shadow 0.2s;
  font-size: 16px;
}

.cell:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.3);
  z-index: 10;
}

.cell.empty {
  background: #f5f5f5;
}

.cell.farm {
  background: #4caf50;
}

.cell.farm.enhanced {
  background: #8bc34a;
  border: 2px solid #ffd700;
  animation: pulse 2s infinite;
}

.cell.power {
  background: #ff9800;
  animation: glow 2s infinite;
}

.cell.factory {
  background: #2196f3;
}

.cell.factory.shutdown {
  background: #607d8b;
  opacity: 0.7;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 5px rgba(255, 215, 0, 0.5); }
  50% { box-shadow: 0 0 15px rgba(255, 215, 0, 0.8); }
}

@keyframes glow {
  0%, 100% { box-shadow: 0 0 5px rgba(255, 152, 0, 0.5); }
  50% { box-shadow: 0 0 15px rgba(255, 152, 0, 0.8); }
}

.message {
  position: fixed;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  padding: 16px 32px;
  background: #4caf50;
  color: white;
  border-radius: 8px;
  font-size: 14px;
  animation: fadeIn 0.3s;
  z-index: 1000;
}

.message.error {
  background: #e74c3c;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateX(-50%) translateY(20px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}
</style>
