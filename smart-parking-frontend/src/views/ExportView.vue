<template>
  <div class="export-container">
    <el-card class="box-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">数据导出中心</span>
          <el-button type="primary" size="large" @click="handleDownload" :loading="loading">
            <el-icon><Download /></el-icon> 导出为 Excel 表格
          </el-button>
        </div>
      </template>
      
      <div class="tip-box">
        <el-alert title="导出说明" type="info" description="下方展示的是即将导出的数据预览。导出文件将采用标准 .xlsx 格式，支持 Office 和 WPS 开启。" show-icon />
      </div>

      <el-table :data="tableData" stripe border style="width: 100%; margin-top: 20px" height="500">
        <el-table-column prop="plateNumber" label="车牌号码" />
        <el-table-column prop="entryTime" label="入场时间" />
        <el-table-column prop="exitTime" label="出场时间" />
        <el-table-column prop="parkingMinutes" label="时长(min)" />
        <el-table-column prop="fee" label="费用(元)">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">￥{{ scope.row.fee }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getExportPreview, downloadExcelApi } from '../api/export'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)

const loadData = async () => {
  const res = await getExportPreview()
  if (res.code === 200) tableData.value = res.data
}

const handleDownload = async () => {
  loading.value = true
  try {
    const response = await downloadExcelApi()
    const blob = new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `停车记录导出_${new Date().toLocaleDateString()}.xlsx`
    link.click()
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.export-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 20px; font-weight: bold; color: #303133; }
.tip-box { margin-bottom: 20px; }
</style>