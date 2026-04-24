<template>
  <div class="finance-container" v-loading="loading">
    <el-row :gutter="20" class="data-board">
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">累计营收 (元)</div>
          <div class="card-value highlight">￥{{ reportData.totalRevenue.toFixed(2) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">已完成订单 (笔)</div>
          <div class="card-value">{{ reportData.totalOrders }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card">
          <div class="card-title">平均客单价 (元)</div>
          <div class="card-value">￥{{ avgPrice }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="data-card warning">
          <div class="card-title">未支付异常 (笔)</div>
          <div class="card-value text-danger">{{ reportData.unpaidOrders }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 24px;">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">近期营收趋势</span>
              <el-tag type="success" effect="plain">实时同步</el-tag>
            </div>
          </template>
          <v-chart class="chart" :option="lineOption" autoresize />
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="header-title">收入来源构成</span>
            </div>
          </template>
          <v-chart class="chart" :option="pieOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, provide } from 'vue'
import VChart, { THEME_KEY } from 'vue-echarts'
import { getFinanceReportApi } from '../api/finance'
import { ElMessage } from 'element-plus'

// ECharts 核心模块按需引入
import * as echarts from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

echarts.use([
  TitleComponent, TooltipComponent, LegendComponent, GridComponent,
  LineChart, PieChart, CanvasRenderer
])

provide(THEME_KEY, 'light')

// --- 响应式数据 ---
const loading = ref(false)
const reportData = ref({
  totalRevenue: 0,
  totalOrders: 0,
  unpaidOrders: 0,
  trendData: {},    // 后端返回的 { "04-20": 150.0, ... }
  categoryData: {}  // 后端返回的 { "临停": 500.0, ... }
})

// 计算平均单价
const avgPrice = computed(() => {
  if (reportData.value.totalOrders === 0) return '0.00'
  return (reportData.value.totalRevenue / reportData.value.totalOrders).toFixed(2)
})

// --- 图表配置项 ---
const lineOption = ref({
  tooltip: { trigger: 'axis', backgroundColor: 'rgba(255, 255, 255, 0.9)', borderWidth: 1 },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { 
    type: 'category', 
    boundaryGap: false, 
    data: [], // 动态填充日期
    axisLine: { lineStyle: { color: '#E4E7ED' } },
    axisLabel: { color: '#909399' }
  },
  yAxis: { 
    type: 'value', 
    name: '营收 (元)',
    splitLine: { lineStyle: { type: 'dashed' } }
  },
  series: [{
    name: '当日营收',
    type: 'line',
    smooth: true,
    symbolSize: 8,
    areaStyle: {
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
        { offset: 1, color: 'rgba(64, 158, 255, 0)' }
      ])
    },
    itemStyle: { color: '#409EFF' },
    data: [] // 动态填充数值
  }]
})

const pieOption = ref({
  tooltip: { trigger: 'item', formatter: '{b}: ￥{c} ({d}%)' },
  legend: { bottom: '5%', left: 'center' },
  series: [{
    name: '收入分类',
    type: 'pie',
    radius: ['40%', '70%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
    data: [] // 动态填充分类数据
  }]
})

// --- 获取真实数据逻辑 ---
const initDashboard = async () => {
  loading.value = true
  try {
    const res = await getFinanceReportApi()
    if (res.code === 200) {
      const data = res.data
      reportData.value = data

      // 1. 填充折线图数据
      const dates = Object.keys(data.trendData)
      const values = Object.values(data.trendData)
      lineOption.value.xAxis.data = dates
      lineOption.value.series[0].data = values

      // 2. 填充饼图数据
      pieOption.value.series[0].data = Object.entries(data.categoryData).map(([name, value]) => ({
        name: name,
        value: value
      }))
    }
  } catch (error) {
    ElMessage.error('获取财务报表失败，请检查后端联调状态')
  } finally {
    loading.value = false
  }
}

onMounted(initDashboard)
</script>

<style scoped>
.finance-container { padding: 24px; background-color: #f5f7fa; min-height: calc(100vh - 120px); }
.data-board { margin-bottom: 20px; }
.data-card { border: none; transition: transform 0.3s; }
.data-card:hover { transform: translateY(-5px); }
.card-title { font-size: 14px; color: #909399; margin-bottom: 8px; }
.card-value { font-size: 26px; font-weight: bold; color: #303133; }
.highlight { color: #409EFF; }
.text-danger { color: #F56C6C; }

.chart-card { border: none; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-title { font-size: 16px; font-weight: 600; color: #303133; }
.chart { height: 400px; width: 100%; }
</style>