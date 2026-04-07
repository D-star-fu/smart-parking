<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createParkingEntry,
  createParkingExit,
  getAvailableParkingSpaces,
  getParkingRecordDetail,
  getParkingRecordPage,
} from '../api/parkingRecord'

const loading = ref(false)
const detailLoading = ref(false)
const submitLoading = ref(false)
const exitLoading = ref(false)
const spaceLoading = ref(false)

const tableData = ref([])
const total = ref(0)
const availableSpaceList = ref([])

const queryForm = ref({
  pageNum: 1,
  pageSize: 10,
  plateNumber: '',
  recordStatus: '',
  payStatus: '',
})

const detailVisible = ref(false)
const detailData = ref({})

const entryVisible = ref(false)
const entryFormRef = ref(null)
const entryForm = ref({
  plateNumber: '',
  entrySpaceId: '',
  ownerName: '',
  ownerPhone: '',
  remark: '',
})

const exitVisible = ref(false)
const exitFormRef = ref(null)
const currentExitId = ref(null)
const exitForm = ref({
  exitOperatorId: 1,
  payStatus: 1,
  remark: '',
})

const entryRules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  entrySpaceId: [{ required: true, message: '请选择入场车位', trigger: 'change' }],
}

const exitRules = {
  exitOperatorId: [
    { required: true, message: '请输入离场操作员 ID', trigger: 'blur' },
  ],
  payStatus: [{ required: true, message: '请选择支付状态', trigger: 'change' }],
}

function getRecordStatusTagType(status) {
  if (status === 1) return 'warning'
  if (status === 2) return 'success'
  return 'info'
}

function getRecordStatusText(status) {
  if (status === 1) return '停车中'
  if (status === 2) return '已完成'
  return '未知'
}

function getPayStatusTagType(status) {
  if (status === 0) return 'danger'
  if (status === 1) return 'success'
  return 'info'
}

function getPayStatusText(status) {
  if (status === 0) return '未支付'
  if (status === 1) return '已支付'
  return '未知'
}

function normalizePageData(data) {
  if (!data) {
    return {
      records: [],
      total: 0,
    }
  }

  if (Array.isArray(data)) {
    return {
      records: data,
      total: data.length,
    }
  }

  return {
    records: data.records || data.list || data.rows || [],
    total: data.total || 0,
  }
}

function formatDateTime(value) {
  if (!value) return '-'
  const text = String(value)
  return text.replace('T', ' ').slice(0, 19)
}

function formatCell(value) {
  if (value === null || value === undefined || value === '') return '-'
  return value
}

async function loadTableData() {
  loading.value = true

  try {
    const params = {
      pageNum: queryForm.value.pageNum,
      pageSize: queryForm.value.pageSize,
    }

    if (queryForm.value.plateNumber) {
      params.plateNumber = queryForm.value.plateNumber
    }

    if (queryForm.value.recordStatus !== '') {
      params.recordStatus = Number(queryForm.value.recordStatus)
    }

    if (queryForm.value.payStatus !== '') {
      params.payStatus = Number(queryForm.value.payStatus)
    }

    const res = await getParkingRecordPage(params)
    const pageData = normalizePageData(res.data)

    tableData.value = pageData.records
    total.value = pageData.total
  } finally {
    loading.value = false
  }
}

async function loadAvailableSpaces() {
  spaceLoading.value = true

  try {
    const res = await getAvailableParkingSpaces()
    const pageData = normalizePageData(res.data)
    availableSpaceList.value = pageData.records
  } finally {
    spaceLoading.value = false
  }
}

function handleSearch() {
  queryForm.value.pageNum = 1
  loadTableData()
}

function handleReset() {
  queryForm.value = {
    pageNum: 1,
    pageSize: 10,
    plateNumber: '',
    recordStatus: '',
    payStatus: '',
  }

  loadTableData()
}

function handleSizeChange(size) {
  queryForm.value.pageSize = size
  queryForm.value.pageNum = 1
  loadTableData()
}

function handleCurrentChange(page) {
  queryForm.value.pageNum = page
  loadTableData()
}

async function handleViewDetail(row) {
  detailLoading.value = true
  detailVisible.value = true

  try {
    const res = await getParkingRecordDetail(row.id)
    detailData.value = res.data || {}
  } finally {
    detailLoading.value = false
  }
}

async function openEntryDialog() {
  entryVisible.value = true
  entryForm.value = {
    plateNumber: '',
    entrySpaceId: '',
    ownerName: '',
    ownerPhone: '',
    remark: '',
  }
  await loadAvailableSpaces()
}

async function submitEntry() {
  await entryFormRef.value.validate()

  submitLoading.value = true
  try {
    const payload = {
      plateNumber: entryForm.value.plateNumber,
      entrySpaceId: Number(entryForm.value.entrySpaceId),
      ownerName: entryForm.value.ownerName,
      ownerPhone: entryForm.value.ownerPhone,
      remark: entryForm.value.remark,
    }

    await createParkingEntry(payload)
    ElMessage.success('车辆入场成功')
    entryVisible.value = false
    await loadTableData()
  } finally {
    submitLoading.value = false
  }
}

function openExitDialog(row) {
  currentExitId.value = row.id
  exitVisible.value = true
  exitForm.value = {
    exitOperatorId: 1,
    payStatus: 1,
    remark: '',
  }
}

async function submitExit() {
  await exitFormRef.value.validate()

  exitLoading.value = true
  try {
    const payload = {
      exitOperatorId: Number(exitForm.value.exitOperatorId),
      payStatus: Number(exitForm.value.payStatus),
      remark: exitForm.value.remark,
    }

    await createParkingExit(currentExitId.value, payload)
    ElMessage.success('车辆离场成功')
    exitVisible.value = false
    await loadTableData()
  } finally {
    exitLoading.value = false
  }
}

onMounted(() => {
  loadTableData()
})
</script>

<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <div class="page-title">停车记录</div>
        <div class="page-desc">展示停车业务流转，支持详情查看、车辆入场与离场</div>
      </div>

      <div class="page-actions">
        <el-button @click="loadTableData">刷新列表</el-button>
        <el-button type="primary" @click="openEntryDialog">车辆入场</el-button>
      </div>
    </div>

    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="车牌号">
          <el-input
            v-model="queryForm.plateNumber"
            placeholder="请输入车牌号"
            clearable
            style="width: 180px"
          />
        </el-form-item>

        <el-form-item label="记录状态">
          <el-select
            v-model="queryForm.recordStatus"
            placeholder="请选择"
            clearable
            style="width: 160px"
          >
            <el-option label="停车中" :value="1" />
            <el-option label="已完成" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="支付状态">
          <el-select
            v-model="queryForm.payStatus"
            placeholder="请选择"
            clearable
            style="width: 160px"
          >
            <el-option label="未支付" :value="0" />
            <el-option label="已支付" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="table-card">
      <template #header>
        <div class="card-title">停车记录列表</div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="recordNo" label="记录编号" min-width="220" />
        <el-table-column prop="plateNumber" label="车牌号" width="140" />
        <el-table-column prop="ownerName" label="车主姓名" width="120" />
        <el-table-column prop="ownerPhone" label="车主电话" width="140">
          <template #default="{ row }">
            {{ formatCell(row.ownerPhone) }}
          </template>
        </el-table-column>
        <el-table-column prop="entrySpaceId" label="入场车位ID" width="120" />
        <el-table-column label="入场时间" min-width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.entryTime) }}
          </template>
        </el-table-column>
        <el-table-column label="离场时间" min-width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.exitTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="parkingMinutes" label="停车时长(分钟)" width="140">
          <template #default="{ row }">
            {{ formatCell(row.parkingMinutes) }}
          </template>
        </el-table-column>

        <el-table-column label="记录状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getRecordStatusTagType(row.recordStatus)">
              {{ getRecordStatusText(row.recordStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="支付状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getPayStatusTagType(row.payStatus)">
              {{ getPayStatusText(row.payStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">
              查看详情
            </el-button>

            <el-button
              v-if="row.recordStatus === 1"
              link
              type="danger"
              @click="openExitDialog(row)"
            >
              车辆离场
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :current-page="queryForm.pageNum"
          :page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="停车记录详情" width="620px">
      <div v-loading="detailLoading" class="detail-box">
        <div class="detail-item"><span>ID：</span>{{ formatCell(detailData.id) }}</div>
        <div class="detail-item"><span>记录编号：</span>{{ formatCell(detailData.recordNo) }}</div>
        <div class="detail-item"><span>车牌号：</span>{{ formatCell(detailData.plateNumber) }}</div>
        <div class="detail-item"><span>车主姓名：</span>{{ formatCell(detailData.ownerName) }}</div>
        <div class="detail-item"><span>车主电话：</span>{{ formatCell(detailData.ownerPhone) }}</div>
        <div class="detail-item"><span>入场区域ID：</span>{{ formatCell(detailData.entryAreaId) }}</div>
        <div class="detail-item"><span>入场车位ID：</span>{{ formatCell(detailData.entrySpaceId) }}</div>
        <div class="detail-item"><span>入场时间：</span>{{ formatDateTime(detailData.entryTime) }}</div>
        <div class="detail-item"><span>离场时间：</span>{{ formatDateTime(detailData.exitTime) }}</div>
        <div class="detail-item"><span>停车时长：</span>{{ formatCell(detailData.parkingMinutes) }}</div>
        <div class="detail-item">
          <span>记录状态：</span>{{ getRecordStatusText(detailData.recordStatus) }}
        </div>
        <div class="detail-item">
          <span>支付状态：</span>{{ getPayStatusText(detailData.payStatus) }}
        </div>
        <div class="detail-item"><span>备注：</span>{{ formatCell(detailData.remark) }}</div>
      </div>
    </el-dialog>

    <el-dialog v-model="entryVisible" title="车辆入场" width="620px">
      <el-form ref="entryFormRef" :model="entryForm" :rules="entryRules" label-width="110px">
        <el-form-item label="车牌号" prop="plateNumber">
          <el-input v-model="entryForm.plateNumber" placeholder="请输入车牌号" />
        </el-form-item>

        <el-form-item label="入场车位" prop="entrySpaceId">
          <el-select
            v-model="entryForm.entrySpaceId"
            placeholder="请选择空闲且未上锁车位"
            style="width: 100%"
            :loading="spaceLoading"
          >
            <el-option
              v-for="item in availableSpaceList"
              :key="item.id"
              :label="`${item.spaceCode}（ID: ${item.id}，楼层: ${item.floorNo || '-'}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="车主姓名">
          <el-input v-model="entryForm.ownerName" placeholder="请输入车主姓名" />
        </el-form-item>

        <el-form-item label="车主电话">
          <el-input v-model="entryForm.ownerPhone" placeholder="请输入车主电话" />
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="entryForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="entryVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitEntry">
          确认入场
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="exitVisible" title="车辆离场" width="560px">
      <el-form ref="exitFormRef" :model="exitForm" :rules="exitRules" label-width="110px">
        <el-form-item label="操作员 ID" prop="exitOperatorId">
          <el-input v-model="exitForm.exitOperatorId" placeholder="请输入离场操作员 ID" />
        </el-form-item>

        <el-form-item label="支付状态" prop="payStatus">
          <el-select v-model="exitForm.payStatus" style="width: 100%">
            <el-option label="未支付" :value="0" />
            <el-option label="已支付" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="exitForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="exitVisible = false">取消</el-button>
        <el-button type="danger" :loading="exitLoading" @click="submitExit">
          确认离场
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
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

.search-card,
.table-card {
  border-radius: 12px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.detail-box {
  min-height: 220px;
}

.detail-item {
  padding: 10px 0;
  border-bottom: 1px solid #f0f2f5;
  color: #374151;
}

.detail-item span {
  font-weight: 600;
  color: #111827;
}
</style>