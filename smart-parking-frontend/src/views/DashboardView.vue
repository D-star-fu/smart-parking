<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import {
  getAreaDistribution,
  getFloorDistribution,
  getParkingOverview,
  getRecordOverview,
} from '../api/dashboard'

const loading = ref(false)
const lastUpdated = ref('')

const parkingOverview = ref({
  totalCount: 0,
  availableCount: 0,
  occupiedCount: 0,
  lockedCount: 0,
  recommendableCount: 0,
})

const recordOverview = ref({
  totalRecordCount: 0,
  parkingCount: 0,
  finishedCount: 0,
  paidCount: 0,
  unpaidCount: 0,
  todayEntryCount: 0,
  todayExitCount: 0,
})

const areaList = ref([])
const floorList = ref([])

const areaChartRef = ref(null)
const floorChartRef = ref(null)

let areaChart = null
let floorChart = null

const statCards = computed(() => [
  {
    title: '总车位数',
    value: parkingOverview.value.totalCount,
    desc: '平台全部车位资源',
    type: 'primary',
  },
  {
    title: '空闲车位',
    value: parkingOverview.value.availableCount,
    desc: '当前可用停车位',
    type: 'success',
  },
  {
    title: '占用车位',
    value: parkingOverview.value.occupiedCount,
    desc: '当前停车中车位',
    type: 'danger',
  },
  {
    title: '上锁车位',
    value: parkingOverview.value.lockedCount,
    desc: '当前锁定车位数量',
    type: 'warning',
  },
  {
    title: '可推荐车位',
    value: parkingOverview.value.recommendableCount,
    desc: '空闲且未上锁车位',
    type: 'info',
  },
  {
    title: '总停车记录',
    value: recordOverview.value.totalRecordCount,
    desc: '累计业务记录数',
    type: 'primary',
  },
  {
    title: '今日入场',
    value: recordOverview.value.todayEntryCount,
    desc: '当天新增入场记录',
    type: 'success',
  },
  {
    title: '今日离场',
    value: recordOverview.value.todayExitCount,
    desc: '当天完成离场记录',
    type: 'warning',
  },
])

function normalizeDistribution(list, fallbackPrefix) {
  if (!Array.isArray(list)) return []

  return list.map((item, index) => ({
    name:
      item.name ||
      item.label ||
      item.areaName ||
      item.floorName ||
      item.floorNo ||
      `${fallbackPrefix}${index + 1}`,
    value: Number(
      item.value ??
        item.count ??
        item.total ??
        item.spaceCount ??
        item.recordCount ??
        0
    ),
  }))
}

function initCharts() {
  if (areaChartRef.value && !areaChart) {
    areaChart = echarts.init(areaChartRef.value)
  }

  if (floorChartRef.value && !floorChart) {
    floorChart = echarts.init(floorChartRef.value)
  }
}

function renderCharts() {
  initCharts()

  if (areaChart) {
    areaChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: areaList.value.map((item) => item.name),
      },
      yAxis: {
        type: 'value',
      },
      grid: {
        left: 40,
        right: 20,
        top: 30,
        bottom: 40,
      },
      series: [
        {
          name: '车位数量',
          type: 'bar',
          data: areaList.value.map((item) => item.value),
          barMaxWidth: 45,
        },
      ],
    })
  }

  if (floorChart) {
    floorChart.setOption({
      tooltip: { trigger: 'item' },
      legend: {
        bottom: 0,
      },
      series: [
        {
          name: '楼层分布',
          type: 'pie',
          radius: ['42%', '72%'],
          center: ['50%', '45%'],
          data: floorList.value,
          label: {
            formatter: '{b}: {c}',
          },
        },
      ],
    })
  }
}

function handleResize() {
  areaChart?.resize()
  floorChart?.resize()
}

async function loadDashboardData() {
  loading.value = true

  try {
    const results = await Promise.allSettled([
      getParkingOverview(),
      getRecordOverview(),
      getAreaDistribution(),
      getFloorDistribution(),
    ])

    const [parkingRes, recordRes, areaRes, floorRes] = results

    if (parkingRes.status === 'fulfilled') {
      parkingOverview.value = {
        ...parkingOverview.value,
        ...(parkingRes.value.data || {}),
      }
    }

    if (recordRes.status === 'fulfilled') {
      recordOverview.value = {
        ...recordOverview.value,
        ...(recordRes.value.data || {}),
      }
    }

    if (areaRes.status === 'fulfilled') {
      areaList.value = normalizeDistribution(areaRes.value.data, '区域')
    }

    if (floorRes.status === 'fulfilled') {
      floorList.value = normalizeDistribution(floorRes.value.data, '楼层')
    }

    lastUpdated.value = new Date().toLocaleString()

    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  await loadDashboardData()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  areaChart?.dispose()
  floorChart?.dispose()
})
</script>

<template>
  <div class="dashboard-page" v-loading="loading">
    <div class="page-header">
      <div>
        <div class="page-title">Dashboard 首页</div>
        <div class="page-desc">展示平台全局态势、车位资源状态与停车业务数据</div>
      </div>

      <div class="page-actions">
        <el-button @click="loadDashboardData">刷新数据</el-button>
      </div>
    </div>

    <el-card shadow="hover" class="hero-card">
      <div class="hero-top">
        <div>
          <div class="hero-title">智慧停车管理平台总览</div>
          <div class="hero-desc">
            以车位资源管理为基础，串联车辆入场、停车记录与离场释放的完整业务闭环
          </div>
        </div>

        <div class="hero-time">
          最近刷新时间：{{ lastUpdated || '尚未刷新' }}
        </div>
      </div>

      <div class="hero-metrics">
        <div class="hero-metric">
          <div class="hero-metric-label">当前停车中</div>
          <div class="hero-metric-value">{{ recordOverview.parkingCount }}</div>
        </div>
        <div class="hero-metric">
          <div class="hero-metric-label">已完成订单</div>
          <div class="hero-metric-value">{{ recordOverview.finishedCount }}</div>
        </div>
        <div class="hero-metric">
          <div class="hero-metric-label">已支付记录</div>
          <div class="hero-metric-value">{{ recordOverview.paidCount }}</div>
        </div>
        <div class="hero-metric">
          <div class="hero-metric-label">未支付记录</div>
          <div class="hero-metric-value">{{ recordOverview.unpaidCount }}</div>
        </div>
      </div>
    </el-card>

    <div class="card-grid">
      <el-card
        v-for="item in statCards"
        :key="item.title"
        shadow="hover"
        class="stat-card"
      >
        <div class="stat-top">
          <div class="stat-title">{{ item.title }}</div>
          <el-tag :type="item.type" effect="light">{{ item.desc }}</el-tag>
        </div>
        <div class="stat-value">{{ item.value }}</div>
      </el-card>
    </div>

    <div class="chart-grid">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-title">区域分布统计</div>
        </template>

        <div v-if="areaList.length" ref="areaChartRef" class="chart-box"></div>
        <el-empty v-else description="暂无区域分布数据" />
      </el-card>

      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-title">楼层分布统计</div>
        </template>

        <div v-if="floorList.length" ref="floorChartRef" class="chart-box"></div>
        <el-empty v-else description="暂无楼层分布数据" />
      </el-card>
    </div>

    <div class="detail-grid">
      <el-card shadow="hover">
        <template #header>
          <div class="card-title">车位资源概览</div>
        </template>

        <div class="detail-item">
          <span>总车位数</span>
          <strong>{{ parkingOverview.totalCount }}</strong>
        </div>
        <div class="detail-item">
          <span>空闲车位</span>
          <strong>{{ parkingOverview.availableCount }}</strong>
        </div>
        <div class="detail-item">
          <span>占用车位</span>
          <strong>{{ parkingOverview.occupiedCount }}</strong>
        </div>
        <div class="detail-item">
          <span>上锁车位</span>
          <strong>{{ parkingOverview.lockedCount }}</strong>
        </div>
        <div class="detail-item">
          <span>可推荐车位</span>
          <strong>{{ parkingOverview.recommendableCount }}</strong>
        </div>
      </el-card>

      <el-card shadow="hover">
        <template #header>
          <div class="card-title">业务记录概览</div>
        </template>

        <div class="detail-item">
          <span>总停车记录</span>
          <strong>{{ recordOverview.totalRecordCount }}</strong>
        </div>
        <div class="detail-item">
          <span>停车中</span>
          <strong>{{ recordOverview.parkingCount }}</strong>
        </div>
        <div class="detail-item">
          <span>已完成</span>
          <strong>{{ recordOverview.finishedCount }}</strong>
        </div>
        <div class="detail-item">
          <span>已支付</span>
          <strong>{{ recordOverview.paidCount }}</strong>
        </div>
        <div class="detail-item">
          <span>未支付</span>
          <strong>{{ recordOverview.unpaidCount }}</strong>
        </div>
        <div class="detail-item">
          <span>今日入场</span>
          <strong>{{ recordOverview.todayEntryCount }}</strong>
        </div>
        <div class="detail-item">
          <span>今日离场</span>
          <strong>{{ recordOverview.todayExitCount }}</strong>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #111827;
}

.page-desc {
  margin-top: 6px;
  font-size: 14px;
  color: #6b7280;
}

.hero-card {
  border-radius: 14px;
}

.hero-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.hero-title {
  font-size: 22px;
  font-weight: 700;
  color: #111827;
}

.hero-desc {
  margin-top: 8px;
  line-height: 1.8;
  color: #4b5563;
  max-width: 760px;
}

.hero-time {
  color: #6b7280;
  font-size: 14px;
  white-space: nowrap;
}

.hero-metrics {
  margin-top: 20px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.hero-metric {
  background: #f8fafc;
  border: 1px solid #eef2f7;
  border-radius: 12px;
  padding: 16px;
}

.hero-metric-label {
  font-size: 14px;
  color: #6b7280;
}

.hero-metric-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 700;
  color: #111827;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  border-radius: 12px;
}

.stat-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.stat-title {
  font-size: 15px;
  color: #374151;
  font-weight: 600;
}

.stat-value {
  margin-top: 18px;
  font-size: 32px;
  font-weight: 700;
  color: #111827;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-card {
  border-radius: 12px;
}

.chart-box {
  height: 360px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f2f5;
  color: #374151;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item strong {
  color: #111827;
  font-size: 16px;
}

@media (max-width: 1400px) {
  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .hero-metrics {
    grid-template-columns: repeat(2, 1fr);
  }

  .chart-grid,
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>