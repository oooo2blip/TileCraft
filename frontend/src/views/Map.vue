<template>
  <div class="map-container" @click="closeMenu">
    <header class="header">
      <div class="header-left">
        <h1 class="logo">TileCraft</h1>
        <span class="user-info">欢迎, {{ authStore.username }}</span>
      </div>
      <div class="game-stats">
        <div class="stat-item">
          <span class="stat-label">回合</span>
          <span class="stat-value">{{ turn }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">🍞 食物</span>
          <span class="stat-value food-value">{{ food }}</span>
        </div>
      </div>
      <div class="header-right">
        <button class="next-turn-btn" @click="handleNextTurn">下一回合</button>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </header>
    
    <div class="main-content">
      <aside class="sidebar">
        <div class="toolbar">
          <h3>操作提示</h3>
          <div class="tips">
            <p>🌾 点击<span class="highlight">空格子</span>选择放置类型</p>
            <p>🗑️ 点击<span class="highlight">已放置的格子</span>直接清除</p>
          </div>
        </div>
        
        <div class="rules-box">
          <h3>游戏规则</h3>
          <ul class="rules-list">
            <li>🌾 <strong>农田</strong>: 
              <ul>
                <li>每回合基础产出 +10 食物</li>
                <li>相邻有电站时产出翻倍 (+20)</li>
                <li><strong>连锁加成</strong>:</li>
                <li>  - 连锁 ≥ 3 个: 每个农田额外 +5 食物</li>
                <li>  - 连锁 ≥ 5 个: 每个农田再额外 +5 食物（可叠加）</li>
              </ul>
            </li>
            <li>⚡ <strong>电站</strong>: 
              <ul>
                <li>为相邻格子提供电力激活</li>
                <li><strong>连锁组合</strong>: 周围 ≥ 2 个工厂时，相邻工厂消耗 -2 食物</li>
              </ul>
            </li>
            <li>🏭 <strong>工厂</strong>: 
              <ul>
                <li>每回合消耗 5 食物</li>
                <li>无电力时停工（不消耗也不产出）</li>
                <li>食物不足时也停工</li>
                <li><strong>连锁组合</strong>: 周围 ≥ 2 个农田时，额外产出 +10 食物</li>
              </ul>
            </li>
            <li>🔗 <strong>连锁系统</strong>:
              <ul>
                <li>相邻（上下左右）同类型格子组成一个连锁</li>
                <li>鼠标悬停可查看当前格子所属连锁大小</li>
              </ul>
            </li>
            <li>⏭️ <strong>回合</strong>: 点击"下一回合"执行所有计算</li>
          </ul>
        </div>
        
        <div class="preview-box">
          <h3>下回合预期</h3>
          <div class="preview-content" v-if="turnPreview">
            <div class="preview-row">
              <span class="preview-label">🌾 农场产出:</span>
              <span class="preview-value positive">+{{ turnPreview.expectedFarmOutput }}</span>
            </div>
            <div class="preview-row">
              <span class="preview-label">🏭 工厂消耗:</span>
              <span class="preview-value negative">-{{ turnPreview.expectedFactoryConsumption }}</span>
            </div>
            <div class="preview-divider"></div>
            <div class="preview-row summary">
              <span class="preview-label">预期食物变化:</span>
              <span class="preview-value" :class="getPreviewChangeClass()">
                {{ turnPreview.currentFood }} → {{ turnPreview.expectedFoodAfterTurn }}
              </span>
            </div>
            <div class="preview-details" v-if="turnPreview.enhancedFarmCount > 0 || turnPreview.shutdownFactoryCount > 0">
              <div v-if="turnPreview.enhancedFarmCount > 0" class="detail-item">
                <span class="detail-icon">🌾</span>
                <span>增强农田: {{ turnPreview.enhancedFarmCount }} 个 (产出 ×2)</span>
              </div>
              <div v-if="turnPreview.shutdownFactoryCount > 0" class="detail-item warning">
                <span class="detail-icon">⚠️</span>
                <span>停工工厂: {{ turnPreview.shutdownFactoryCount }} 个 (无电力)</span>
              </div>
            </div>
          </div>
          <div v-else class="preview-loading">
            加载中...
          </div>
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
        <div v-else class="grid-container" ref="gridContainerRef">
          <div 
            v-for="cell in sortedCells" 
            :key="`${cell.x}-${cell.y}`"
            class="cell"
            :class="getCellClass(cell)"
            @click.stop="handleCellClick(cell, $event)"
            :title="getCellTitle(cell)"
          >
            <span class="cell-icon">{{ getCellIcon(cell) }}</span>
            <div class="cell-badges" v-if="cell.type === 'FACTORY'">
              <span 
                v-if="cell.hasFarmCombinationBonus" 
                class="badge plus-badge"
                title="农场组合加成: +10 食物"
              >+</span>
              <span 
                v-if="cell.powerConsumptionReduction > 0" 
                class="badge minus-badge"
                :title="'电站消耗减免: -' + cell.powerConsumptionReduction + ' 食物'"
              >-</span>
            </div>
          </div>
          
          <div 
            v-if="showMenu && selectedCell"
            class="place-menu"
            :style="menuStyle"
            @click.stop
          >
            <h4>选择放置类型</h4>
            <button 
              class="menu-item"
              @click="placeSelectedType('FARM')"
            >
              <span class="icon">🌾</span>
              <span>农田</span>
            </button>
            <button 
              class="menu-item"
              @click="placeSelectedType('POWER')"
            >
              <span class="icon">⚡</span>
              <span>电站</span>
            </button>
            <button 
              class="menu-item"
              @click="placeSelectedType('FACTORY')"
            >
              <span class="icon">🏭</span>
              <span>工厂</span>
            </button>
            <button 
              class="menu-item cancel"
              @click="closeMenu"
            >
              <span class="icon">✕</span>
              <span>取消</span>
            </button>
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
import { getGrid, placeCell, advanceTurn, getTurnPreview } from '../api/grid'

const authStore = useAuthStore()
const router = useRouter()

const loading = ref(false)
const cells = ref([])
const food = ref(100)
const turn = ref(1)
const turnPreview = ref(null)
const message = ref('')
const isError = ref(false)
const isAdvancing = ref(false)

const showMenu = ref(false)
const selectedCell = ref(null)
const menuStyle = ref({})
const gridContainerRef = ref(null)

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
    const response = await getGrid()
    cells.value = response.cells
    food.value = response.food
    turn.value = response.turn
    await loadTurnPreview()
  } catch (e) {
    showMessage(e.response?.data?.message || '加载地图失败', true)
  } finally {
    loading.value = false
  }
}

async function loadTurnPreview() {
  try {
    turnPreview.value = await getTurnPreview()
  } catch (e) {
    console.error('加载预期失败:', e)
  }
}

function getPreviewChangeClass() {
  if (!turnPreview.value) return ''
  const change = turnPreview.value.expectedFoodAfterTurn - turnPreview.value.currentFood
  if (change > 0) return 'positive'
  if (change < 0) return 'negative'
  return ''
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
  if (cell.clusterSize && cell.type !== 'EMPTY') {
    title += `\n连锁大小: ${cell.clusterSize} 个格子`
  }
  if (cell.status !== 'NORMAL') {
    title += `\n状态: ${getStatusLabel(cell.status)}`
  }
  if (cell.type === 'FACTORY') {
    if (cell.hasFarmCombinationBonus) {
      title += `\n✨ 农场组合加成: +10 食物`
    }
    if (cell.powerConsumptionReduction > 0) {
      title += `\n⚡ 电站消耗减免: -${cell.powerConsumptionReduction} 食物`
    }
  }
  if (cell.type === 'EMPTY') {
    title += '\n点击选择放置类型'
  } else {
    title += '\n点击清除'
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

function handleCellClick(cell, event) {
  if (cell.type === 'EMPTY') {
    showPlaceMenu(cell, event)
  } else {
    clearCell(cell)
  }
}

function showPlaceMenu(cell, event) {
  selectedCell.value = cell
  showMenu.value = true
  
  const cellSize = 30
  const gap = 2
  const x = cell.x * (cellSize + gap)
  const y = cell.y * (cellSize + gap)
  
  menuStyle.value = {
    left: `${x + cellSize + 10}px`,
    top: `${y}px`
  }
}

function closeMenu() {
  showMenu.value = false
  selectedCell.value = null
}

async function placeSelectedType(type) {
  if (!selectedCell.value) return
  
  try {
    const response = await placeCell(selectedCell.value.x, selectedCell.value.y, type)
    cells.value = response.cells
    food.value = response.food
    turn.value = response.turn
    await loadTurnPreview()
    showMessage(`已放置${getTypeLabel(type)}`, false)
  } catch (e) {
    showMessage(e.response?.data?.message || '操作失败', true)
  } finally {
    closeMenu()
  }
}

async function clearCell(cell) {
  try {
    const response = await placeCell(cell.x, cell.y, 'EMPTY')
    cells.value = response.cells
    food.value = response.food
    turn.value = response.turn
    await loadTurnPreview()
    showMessage('已清除', false)
  } catch (e) {
    showMessage(e.response?.data?.message || '操作失败', true)
  }
}

async function handleNextTurn() {
  if (isAdvancing.value) return
  
  isAdvancing.value = true
  try {
    const response = await advanceTurn()
    cells.value = response.cells
    food.value = response.food
    turn.value = response.turn
    await loadTurnPreview()
    
    const detailMessage = formatTurnResult(response)
    showDetailMessage(detailMessage)
  } catch (e) {
    showMessage(e.response?.data?.message || '推进回合失败', true)
  } finally {
    isAdvancing.value = false
  }
}

function formatTurnResult(result) {
  let message = `回合: ${result.oldTurn} → ${result.newTurn}\n`
  message += `\n🌾 农场产出: +${result.farmOutput} 食物`
  message += `\n🏭 工厂消耗: -${result.factoryConsumption} 食物`
  message += `\n\n🍞 食物变化: ${result.oldFood} → ${result.newFood}`
  
  if (result.shutdownFactories && result.shutdownFactories.length > 0) {
    message += `\n\n⚠️ 停工工厂: ${result.shutdownFactories.join(', ')}`
  }
  
  return message
}

function showDetailMessage(msg) {
  message.value = msg
  isError.value = false
  setTimeout(() => {
    message.value = ''
  }, 8000)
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

.game-stats {
  display: flex;
  gap: 32px;
  align-items: center;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.stat-value.food-value {
  color: #e67e22;
}

.header-right {
  display: flex;
  gap: 12px;
  align-items: center;
}

.next-turn-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: pointer;
  font-size: 14px;
  font-weight: bold;
  transition: all 0.3s;
}

.next-turn-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.next-turn-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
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

.toolbar, .rules-box, .preview-box, .legend-box {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.preview-box {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.preview-box h3 {
  color: white;
  margin-bottom: 16px;
  font-size: 16px;
}

.preview-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.preview-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.preview-row.summary {
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.3);
  font-weight: bold;
}

.preview-label {
  opacity: 0.9;
}

.preview-value {
  font-weight: bold;
}

.preview-value.positive {
  color: #a8e6cf;
}

.preview-value.negative {
  color: #ff8a80;
}

.preview-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.2);
  margin: 4px 0;
}

.preview-details {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  opacity: 0.9;
  margin-bottom: 6px;
}

.detail-item.warning {
  color: #ffd54f;
}

.detail-icon {
  font-size: 14px;
}

.preview-loading {
  text-align: center;
  opacity: 0.7;
  font-size: 14px;
}

.toolbar h3, .rules-box h3, .legend-box h3 {
  font-size: 16px;
  margin-bottom: 16px;
  color: #333;
}

.tips {
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 14px;
  color: #555;
  line-height: 1.6;
}

.highlight {
  color: #667eea;
  font-weight: bold;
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
  position: relative;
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
  position: relative;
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

.cell-badges {
  position: absolute;
  top: -4px;
  right: -4px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.badge {
  width: 14px;
  height: 14px;
  border-radius: 3px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: bold;
  color: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
  animation: badgePulse 2s infinite;
}

.badge.plus-badge {
  background: linear-gradient(135deg, #4caf50, #8bc34a);
}

.badge.minus-badge {
  background: linear-gradient(135deg, #ff9800, #ffc107);
}

@keyframes badgePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.15); }
}

.place-menu {
  position: absolute;
  background: white;
  border-radius: 8px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
  padding: 12px;
  z-index: 100;
  min-width: 140px;
  animation: fadeIn 0.2s ease-out;
}

.place-menu h4 {
  margin: 0 0 10px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
  font-size: 13px;
  color: #666;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 12px;
  border: none;
  background: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
  font-size: 14px;
  color: #333;
}

.menu-item:hover {
  background: #f5f5f5;
}

.menu-item.cancel {
  color: #999;
  margin-top: 4px;
}

.menu-item.cancel:hover {
  color: #666;
  background: #fafafa;
}

.menu-item .icon {
  font-size: 18px;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 5px rgba(255, 215, 0, 0.5); }
  50% { box-shadow: 0 0 15px rgba(255, 215, 0, 0.8); }
}

@keyframes glow {
  0%, 100% { box-shadow: 0 0 5px rgba(255, 152, 0, 0.5); }
  50% { box-shadow: 0 0 15px rgba(255, 152, 0, 0.8); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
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
  white-space: pre-line;
  line-height: 1.6;
  max-width: 400px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.message.error {
  background: #e74c3c;
}
</style>
