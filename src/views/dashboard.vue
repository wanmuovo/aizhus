<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
        <el-col :span="6">
          <el-card>     
            <div class="card-content ">
              <div class="avatar users">
                <el-image :src="iconUsers1" style="width: 40px; height: 40px;" />
              </div>
              <div class="info">
                <p class="title">总用户数</p>
                <p class="number">{{aiData.systemOverview.totalUsers}}</p>
                <p class="subtitle-title">活跃用户：{{ aiData.systemOverview.activeUsers }}</p>
              </div>
            </div>
          </el-card>
        </el-col>    
        <el-col :span="6">
          <el-card>     
            <div class="card-content ">
              <div class="avatar like">
                <el-image :src="iconUsers2" style="width: 40px; height: 40px;" />
              </div>
              <div class="info">
                <p class="title">情绪日志</p>
                <p class="number">{{aiData.systemOverview.totalDiaries}}</p>
                <p class="subtitle-title">今日新增：{{ aiData.systemOverview.todayNewDiaries }}</p>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>     
            <div class="card-content ">
              <div class="avatar comments">
                <el-image :src="iconUsers3" style="width: 40px; height: 40px;" />
              </div>
              <div class="info">
                <p class="title">咨询会话</p>
                <p class="number">{{aiData.systemOverview.totalSessions}}</p>
                <p class="subtitle-title">今日新增：{{ aiData.systemOverview.todayNewSessions }}</p>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>     
            <div class="card-content ">
              <div class="avatar smile">
                <el-image :src="iconUsers4" style="width: 40px; height: 40px;" />
              </div>
              <div class="info">
                <p class="title">平均情绪</p>
                <p class="number">{{aiData.systemOverview.avgMoodScore}}/10</p>
                <p class="subtitle-title">情绪健康指数</p>
              </div>
            </div>
          </el-card>
        </el-col>      
    </el-row>
    <el-row :style="{marginTop: '20px'}" :gutter="20">
      <el-col :span="12">
        <el-card style="width: 100%">
          <template #header>
            <div class="card-header">
              情绪趋势分析
            </div>
          </template>
          <div ref="emotionChartRef" style="height: 360px; width: 100%;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card  style="width: 100%">
          <template #header>
            <div class="card-header">
              咨询会话统计
            </div>
          </template>
          <div v-if="aiData.systemOverview" class="consultation-stats">
            <div class="stat-item">
              <div class="stat-label">总会话数</div>
              <div class="stat-value">{{aiData.systemOverview.totalSessions}}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">平均时长</div>
              <div class="stat-value">{{formatDuration(aiData.consultationStats.avgDurationMinutes)}}</div>
            </div>
            <div class="stat-item">
              <div class="stat-label">活跃用户</div>
              <div class="stat-value">{{aiData.systemOverview.activeUsers}}</div>
            </div>
          </div>
          <div ref="consultationChartRef" style="height: 280px; width: 100%;"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row style="margin-top: 20px;">
      <el-col :span="24">
        <el-card style="width: 100%">
          <template #header>
            <div class="card-header">
              用户活跃趋势分析
            </div>
          </template>
          <div ref="userActivityChartRef" style="height: 320px; width: 100%;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup>
import { getOverview } from '@/api/admin'
import { onMounted, ref, nextTick, onBeforeUnmount } from 'vue'
//图片引入
const iconUsers1 = new URL('../assets/images/users.png', import.meta.url).href
const iconUsers2 = new URL('../assets/images/like.png', import.meta.url).href
const iconUsers3 = new URL('../assets/images/comments.png', import.meta.url).href
const iconUsers4 = new URL('../assets/images/smile.png', import.meta.url).href

const aiData = ref({
  systemOverview: {
    totalUsers: 0,
    activeUsers: 0,
    totalDiaries: 0,
    todayNewDiaries: 0,
    totalSessions: 0,
    todayNewSessions: 0,
    avgMoodScore: 0
  },
  consultationStats: {
    totalSessions: 0,
    avgDurationMinutes: 0
  },
  emotionTrend: [],
  userActivity: []
})

//情绪趋势
let emotionChart = null
const emotionChartRef = ref(null)

//咨询会话统计
let consultationChart = null
const consultationChartRef = ref(null)

//用户活跃趋势
let userActivityChart = null
const userActivityChartRef = ref(null)

const escapeHtml = (value) => String(value ?? '').replace(/[&<>"']/g, char => ({
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;'
}[char]))

const renderSimpleChart = (container, options) => {
  if (!container) {
    return null
  }

  const render = () => {
    const width = Math.max(container.clientWidth || 640, 320)
    const height = Math.max(container.clientHeight || 300, 240)
    const padding = { top: 46, right: 28, bottom: 42, left: 44 }
    const chartWidth = width - padding.left - padding.right
    const chartHeight = height - padding.top - padding.bottom
    const labels = options.labels || []
    const series = options.series || []
    const values = series.flatMap(item => item.data || []).map(Number).filter(Number.isFinite)
    const maxValue = Math.max(options.max || 0, ...values, 1)
    const getX = (index) => labels.length <= 1
      ? padding.left + chartWidth / 2
      : padding.left + (chartWidth * index) / (labels.length - 1)
    const getY = (value) => padding.top + chartHeight - (Number(value || 0) / maxValue) * chartHeight
    const step = Math.max(1, Math.ceil(labels.length / 6))

    if (!labels.length || !series.length) {
      container.innerHTML = '<div class="chart-empty">暂无数据</div>'
      return
    }

    const gridLines = [0, 0.25, 0.5, 0.75, 1].map(rate => {
      const y = padding.top + chartHeight * rate
      return `<line x1="${padding.left}" y1="${y}" x2="${width - padding.right}" y2="${y}" stroke="rgba(244,162,97,0.14)" />`
    }).join('')

    const labelNodes = labels.map((label, index) => {
      if (index % step !== 0 && index !== labels.length - 1) {
        return ''
      }
      return `<text x="${getX(index)}" y="${height - 14}" text-anchor="middle" fill="#636e72" font-size="11">${escapeHtml(label)}</text>`
    }).join('')

    const legend = series.map((item, index) => {
      const x = padding.left + index * 96
      return `<g><circle cx="${x}" cy="18" r="5" fill="${item.color}" /><text x="${x + 10}" y="22" fill="#636e72" font-size="12">${escapeHtml(item.name)}</text></g>`
    }).join('')

    const content = series.map((item, seriesIndex) => {
      if (options.type === 'bar') {
        const groupWidth = chartWidth / labels.length
        const barWidth = Math.max(8, Math.min(26, groupWidth / (series.length + 1)))
        return item.data.map((value, index) => {
          const x = padding.left + groupWidth * index + groupWidth / 2 - (barWidth * series.length) / 2 + barWidth * seriesIndex
          const y = getY(value)
          return `<rect x="${x}" y="${y}" width="${barWidth}" height="${padding.top + chartHeight - y}" rx="4" fill="${item.color}" opacity="0.9" />`
        }).join('')
      }

      const points = item.data.map((value, index) => `${getX(index)},${getY(value)}`).join(' ')
      const circles = item.data.map((value, index) => `<circle cx="${getX(index)}" cy="${getY(value)}" r="3" fill="${item.color}" />`).join('')
      return `<polyline points="${points}" fill="none" stroke="${item.color}" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />${circles}`
    }).join('')

    container.innerHTML = `
      <svg viewBox="0 0 ${width} ${height}" width="100%" height="100%" role="img" aria-label="${escapeHtml(options.title || '趋势图')}">
        ${legend}
        ${gridLines}
        <line x1="${padding.left}" y1="${padding.top}" x2="${padding.left}" y2="${padding.top + chartHeight}" stroke="rgba(244,162,97,0.3)" />
        <line x1="${padding.left}" y1="${padding.top + chartHeight}" x2="${width - padding.right}" y2="${padding.top + chartHeight}" stroke="rgba(244,162,97,0.3)" />
        ${content}
        ${labelNodes}
      </svg>
    `
  }

  render()
  return {
    resize: render,
    dispose: () => {
      container.innerHTML = ''
    }
  }
}

const initConsultationChart = () => {
    if (!consultationChartRef.value) {
      return
    }
    if (consultationChart) {
      consultationChart.dispose()
    }
  const dailyTrend = aiData.value.userActivity || []
  consultationChart = renderSimpleChart(consultationChartRef.value, {
    title: '咨询会话统计',
    type: 'bar',
    labels: dailyTrend.map(item => item.date),
    series: [
      { name: '日记用户', color: '#00b894', data: dailyTrend.map(item => item.diaryUsers || 0) },
      { name: '咨询用户', color: '#e17055', data: dailyTrend.map(item => item.consultUsers || item.consultationUsers || 0) }
    ]
  })
}


//情绪趋势
const initEmotionChart = () => {
    if (!emotionChartRef.value) {
      return
    }
    if (emotionChart) {
      emotionChart.dispose()
    }

  const TrendData = aiData.value.emotionTrend
    || aiData.value.systemOverview?.emotionTrend
    || aiData.value.moodTrend
    || []

  emotionChart = renderSimpleChart(emotionChartRef.value, {
    title: '情绪趋势分析',
    type: 'line',
    labels: TrendData.map(item => item.date),
    series: [
      { name: '平均情绪评分', color: '#667eea', data: TrendData.map(item => item.avgMoodScore || 0) },
      { name: '记录数量', color: '#f5576c', data: TrendData.map(item => item.recordCount || 0) }
    ]
  })
}

const formatDuration = (val) => {
  if (!val || val === 0) return '0分钟'
  const minutes = Math.round(val)
  if (minutes >= 60) {
    const hours = (minutes / 60).toFixed(1)
    return `${hours}小时`
  }
  return `${minutes}分钟`
}

const handleResize = () => {
  emotionChart?.resize()
  consultationChart?.resize()
  userActivityChart?.resize()
}

onMounted(() => {
  getOverview().then(res => {
    aiData.value = res.data
    nextTick(() => {
      initEmotionChart()
      initConsultationChart()
      initUserActivityChart()
    })
  })
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  emotionChart?.dispose()
  consultationChart?.dispose()
  userActivityChart?.dispose()
})

//用户活跃趋势分析
const initUserActivityChart = () => {
    if (!userActivityChartRef.value) {
      return
    }
    if (userActivityChart) {
      userActivityChart.dispose()
    }
  const activityData = aiData.value.userActivity
    || aiData.value.systemOverview?.userActivity
    || []
  userActivityChart = renderSimpleChart(userActivityChartRef.value, {
    title: '用户活跃趋势分析',
    type: 'line',
    labels: activityData.map(item => item.date),
    series: [
      { name: '活跃用户', color: '#a29bfe', data: activityData.map(item => item.activeUsers || 0) },
      { name: '新增用户', color: '#fdcb6e', data: activityData.map(item => item.newUsers || 0) },
      { name: '日记用户', color: '#00b894', data: activityData.map(item => item.diaryUsers || 0) },
      { name: '咨询用户', color: '#e17055', data: activityData.map(item => item.consultUsers || item.consultationUsers || 0) }
    ]
  })
}
</script>
<style lang="scss" scoped>
.dashboard-container {
    width: 100%;
    box-sizing: border-box;
    padding: 0 10px;
    overflow-x: hidden;
    .chart-empty {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #909399;
      font-size: 14px;
    }
    .card-content {
      display: flex;
      align-items: center;
      .avatar {
        margin-right: 12px;
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        &.users {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        &.like {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
        &.comments {
          background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        }
        &.smile {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
        }
      }
      .info {
        flex: 1;
        min-width: 0;
        .title {
          font-size: 14px;
          color: #7f8c8d;
          margin-bottom: 4px;
        }
        .number {
          font-size: 24px;
          font-weight: 700;
          color: #2c3e50;
          margin-bottom: 4px;
        }
        .value {
          font-size: 24px;
          font-weight: 700;
          color: #2c3e50;
          margin-bottom: 4px
        }
        .subtitle-title {
          font-size: 12px;
          color: #95a5a6;
        }
      }
    }
    .chart-content {
      padding: 20px;
      height: 300px;
      position: relative;

      canvas {
        width: 100% !important;
        height: 100% !important;
      }
    }

    .consultation-stats {
      display: flex;
      justify-content: space-around;
      padding: 15px 0;

      .stat-item {
        text-align: center;

        .stat-label {
          font-size: 12px;
          color: #7f8c8d;
          margin-bottom: 4px;
        }

        .stat-value {
          font-size: 20px;
          font-weight: 600;
          color: #2c3e50;
        }
      }
    }
  }
</style>
