<template>
  <div class="radar-wrapper">
    <canvas ref="canvasRef" class="radar-canvas"></canvas>
    <div class="radar-legend">
      <div v-for="d in dimensions" :key="d.key" class="legend-item">
        <span class="legend-dot" :style="{ background: d.color }"></span>
        <span class="legend-label">{{ d.label }}</span>
        <span class="legend-value">{{ data[d.key] }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
/* global defineProps */
import { ref, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  data: {
    type: Object,
    default: () => ({
      endurance: 3,
      flexibility: 4,
      strength: 2,
      coordination: 5,
      charity: 8
    })
  }
})

const canvasRef = ref(null)
let resizeObserver = null

const dimensions = [
  { key: 'endurance', label: '耐力', color: '#F97316' },
  { key: 'flexibility', label: '柔韧', color: '#8B5CF6' },
  { key: 'strength', label: '力量', color: '#10B981' },
  { key: 'coordination', label: '协调', color: '#3B82F6' },
  { key: 'charity', label: '公益值', color: '#F59E0B' }
]

function draw() {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  const rect = canvas.parentElement.getBoundingClientRect()
  const size = Math.min(rect.width, 320)
  const dpr = window.devicePixelRatio || 1
  canvas.width = size * dpr
  canvas.height = size * dpr
  canvas.style.width = size + 'px'
  canvas.style.height = size + 'px'
  ctx.scale(dpr, dpr)

  const cx = size / 2
  const cy = size / 2
  const radius = size * 0.35
  const levels = 4
  const maxVal = 10

  ctx.clearRect(0, 0, size, size)

  const angleStep = (Math.PI * 2) / dimensions.length
  const rotationOffset = -Math.PI / 2

  function getPoint(index, r) {
    const angle = rotationOffset + index * angleStep
    return { x: cx + r * Math.cos(angle), y: cy + r * Math.sin(angle) }
  }

  for (let level = 1; level <= levels; level++) {
    const r = (radius / levels) * level
    ctx.beginPath()
    for (let i = 0; i <= dimensions.length; i++) {
      const p = getPoint(i % dimensions.length, r)
      i === 0 ? ctx.moveTo(p.x, p.y) : ctx.lineTo(p.x, p.y)
    }
    ctx.closePath()
    ctx.strokeStyle = '#E7E5E4'
    ctx.lineWidth = 1
    ctx.stroke()
  }

  for (let i = 0; i < dimensions.length; i++) {
    const p = getPoint(i, radius)
    ctx.beginPath()
    ctx.moveTo(cx, cy)
    ctx.lineTo(p.x, p.y)
    ctx.strokeStyle = '#E7E5E4'
    ctx.lineWidth = 1
    ctx.stroke()
  }

  ctx.beginPath()
  for (let i = 0; i <= dimensions.length; i++) {
    const val = Math.min(props.data[dimensions[i % dimensions.length].key] || 0, maxVal)
    const r = (val / maxVal) * radius
    const p = getPoint(i % dimensions.length, r)
    i === 0 ? ctx.moveTo(p.x, p.y) : ctx.lineTo(p.x, p.y)
  }
  ctx.closePath()
  ctx.fillStyle = 'rgba(249, 115, 22, 0.15)'
  ctx.fill()
  ctx.strokeStyle = '#F97316'
  ctx.lineWidth = 2.5
  ctx.stroke()

  ctx.beginPath()
  for (let i = 0; i <= dimensions.length; i++) {
    const val = Math.min(props.data[dimensions[i % dimensions.length].key] || 0, maxVal)
    const r = (val / maxVal) * radius
    const p = getPoint(i % dimensions.length, r)
    i === 0 ? ctx.moveTo(p.x, p.y) : ctx.lineTo(p.x, p.y)
  }
  ctx.closePath()
  ctx.stroke()

  for (let i = 0; i < dimensions.length; i++) {
    const val = Math.min(props.data[dimensions[i].key] || 0, maxVal)
    const r = (val / maxVal) * radius
    const p = getPoint(i, r)
    ctx.beginPath()
    ctx.arc(p.x, p.y, 4, 0, Math.PI * 2)
    ctx.fillStyle = '#F97316'
    ctx.fill()
    ctx.strokeStyle = '#FFFFFF'
    ctx.lineWidth = 2
    ctx.stroke()
  }

  for (let i = 0; i < dimensions.length; i++) {
    const p = getPoint(i, radius + 22)
    ctx.textAlign = 'center'
    ctx.textBaseline = 'middle'
    ctx.font = 'bold 13px "PingFang SC", "Microsoft YaHei", sans-serif'
    ctx.fillStyle = '#1C1917'
    ctx.fillText(dimensions[i].label, p.x, p.y - 7)

    const val = props.data[dimensions[i].key] || 0
    ctx.font = '11px "PingFang SC", "Microsoft YaHei", sans-serif'
    ctx.fillStyle = '#A8A29E'
    ctx.fillText(val.toString(), p.x, p.y + 10)
  }
}

onMounted(() => {
  draw()
  resizeObserver = new ResizeObserver(() => draw())
  if (canvasRef.value?.parentElement) {
    resizeObserver.observe(canvasRef.value.parentElement)
  }
})

onUnmounted(() => {
  resizeObserver?.disconnect()
})

watch(() => props.data, () => draw(), { deep: true })
</script>

<style scoped>
.radar-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 16px 16px;
  background: var(--color-surface);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  margin-bottom: 24px;
}
.radar-canvas {
  display: block;
}
.radar-legend {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12px 20px;
  margin-top: 8px;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--color-ink-secondary);
}
.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.legend-label {
  font-weight: var(--font-weight-semibold);
}
.legend-value {
  font-weight: var(--font-weight-bold);
  color: var(--color-ink);
  min-width: 14px;
  text-align: center;
}
</style>
