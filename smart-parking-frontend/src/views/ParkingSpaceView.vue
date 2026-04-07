<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createParkingSpace,
  deleteParkingSpace,
  getParkingSpaceDetail,
  getParkingSpacePage,
  getRecommendParkingSpace,
  updateParkingSpace,
  updateParkingSpaceStatus,
} from '../api/parkingSpace'

const loading = ref(false)
const detailLoading = ref(false)
const recommendLoading = ref(false)
const submitLoading = ref(false)
const statusLoading = ref(false)

const tableData = ref([])
const total = ref(0)

const queryForm = ref({
  pageNum: 1,
  pageSize: 10,
  areaId: '',
  spaceStatus: '',
  lockStatus: '',
})

const detailVisible = ref(false)
const detailData = ref({})

const recommendVisible = ref(false)
const recommendList = ref([])

const formVisible = ref(false)
const formTitle = ref('新增车位')
const isEdit = ref(false)
const currentId = ref(null)
const formRef = ref(null)
const formData = ref({
  areaId: '',
  spaceCode: '',
  spaceType: 1,
  spaceStatus: 1,
  lockStatus: 0,
  distanceLevel: '',
  recommendWeight: '',
  floorNo: '',
})

const statusVisible = ref(false)
const statusFormRef = ref(null)
const statusCurrentId = ref(null)
const statusForm = ref({
  spaceStatus: 1,
  lockStatus: 0,
})

const formRules = {
  areaId: [{ required: true, message: '请输入区域 ID', trigger: 'blur' }],
  spaceCode: [{ required: true, message: '请输入车位编号', trigger: 'blur' }],
  spaceType: [{ required: true, message: '请选择车位类型', trigger: 'change' }],
  spaceStatus: [{ required: true, message: '请选择车位状态', trigger: 'change' }],
  lockStatus: [{ required: true, message: '请选择锁状态', trigger: 'change' }],
}

const statusRules = {
  spaceStatus: [{ required: true, message: '请选择车位状态', trigger: 'change' }],
  lockStatus: [{ required: true, message: '请选择锁状态', trigger: 'change' }],
}

function getSpaceStatusTagType(status) {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'info'
}

function getSpaceStatusText(status) {
  if (status === 1) return '空闲'
  if (status === 2) return '占用'
  return '未知'
}

function getLockStatusTagType(status) {
  if (status === 0) return 'success'
  if (status === 1) return 'warning'
  return 'info'
}

function getLockStatusText(status) {
  if (status === 0) return '未上锁'
  if (status === 1) return '已上锁'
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

async function loadTableData() {
  loading.value = true

  try {
    const params = {
      pageNum: queryForm.value.pageNum,
      pageSize: queryForm.value.pageSize,
    }

    if (queryForm.value.areaId !== '') {
      params.areaId = Number(queryForm.value.areaId)
    }

    if (queryForm.value.spaceStatus !== '') {
      params.spaceStatus = Number(queryForm.value.spaceStatus)
    }

    if (queryForm.value.lockStatus !== '') {
      params.lockStatus = Number(queryForm.value.lockStatus)
    }

    const res = await getParkingSpacePage(params)
    const pageData = normalizePageData(res.data)

    tableData.value = pageData.records
    total.value = pageData.total
  } finally {
    loading.value = false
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
    areaId: '',
    spaceStatus: '',
    lockStatus: '',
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
    const res = await getParkingSpaceDetail(row.id)
    detailData.value = res.data || {}
  } finally {
    detailLoading.value = false
  }
}

async function handleRecommend() {
  recommendLoading.value = true
  recommendVisible.value = true

  try {
    const params = { limit: 5 }

    if (queryForm.value.areaId !== '') {
      params.areaId = Number(queryForm.value.areaId)
    }

    const res = await getRecommendParkingSpace(params)
    recommendList.value = Array.isArray(res.data) ? res.data : []
  } finally {
    recommendLoading.value = false
  }
}

function resetFormData() {
  formData.value = {
    areaId: '',
    spaceCode: '',
    spaceType: 1,
    spaceStatus: 1,
    lockStatus: 0,
    distanceLevel: '',
    recommendWeight: '',
    floorNo: '',
  }
}

function openAddDialog() {
  isEdit.value = false
  currentId.value = null
  formTitle.value = '新增车位'
  resetFormData()
  formVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  currentId.value = row.id
  formTitle.value = '编辑车位'
  formData.value = {
    areaId: row.areaId ?? '',
    spaceCode: row.spaceCode ?? '',
    spaceType: row.spaceType ?? 1,
    spaceStatus: row.spaceStatus ?? 1,
    lockStatus: row.lockStatus ?? 0,
    distanceLevel: row.distanceLevel ?? '',
    recommendWeight: row.recommendWeight ?? '',
    floorNo: row.floorNo ?? '',
  }
  formVisible.value = true
}

async function submitForm() {
  await formRef.value.validate()

  submitLoading.value = true
  try {
    const payload = {
      areaId: Number(formData.value.areaId),
      spaceCode: formData.value.spaceCode,
      spaceType: Number(formData.value.spaceType),
      spaceStatus: Number(formData.value.spaceStatus),
      lockStatus: Number(formData.value.lockStatus),
      distanceLevel:
        formData.value.distanceLevel === '' ? null : Number(formData.value.distanceLevel),
      recommendWeight:
        formData.value.recommendWeight === '' ? null : Number(formData.value.recommendWeight),
      floorNo: formData.value.floorNo,
    }

    if (isEdit.value) {
      await updateParkingSpace(currentId.value, payload)
      ElMessage.success('编辑成功')
    } else {
      await createParkingSpace(payload)
      ElMessage.success('新增成功')
    }

    formVisible.value = false
    loadTableData()
  } finally {
    submitLoading.value = false
  }
}

function openStatusDialog(row) {
  statusCurrentId.value = row.id
  statusForm.value = {
    spaceStatus: row.spaceStatus ?? 1,
    lockStatus: row.lockStatus ?? 0,
  }
  statusVisible.value = true
}

async function submitStatus() {
  await statusFormRef.value.validate()

  statusLoading.value = true
  try {
    await updateParkingSpaceStatus(statusCurrentId.value, {
      spaceStatus: Number(statusForm.value.spaceStatus),
      lockStatus: Number(statusForm.value.lockStatus),
    })

    ElMessage.success('状态更新成功')
    statusVisible.value = false
    loadTableData()
  } finally {
    statusLoading.value = false
  }
}

async function handleDelete(row) {
  await ElMessageBox.confirm(
    `确认删除车位【${row.spaceCode}】吗？此操作不可恢复。`,
    '删除确认',
    {
      type: 'warning',
    }
  )

  await deleteParkingSpace(row.id)
  ElMessage.success('删除成功')

  if (tableData.value.length === 1 && queryForm.value.pageNum > 1) {
    queryForm.value.pageNum -= 1
  }

  loadTableData()
}

onMounted(() => {
  loadTableData()
})
</script>

<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <div class="page-title">车位管理</div>
        <div class="page-desc">展示车位资源管理能力，支持查询、详情、推荐和维护操作</div>
      </div>

      <div class="page-actions">
        <el-button @click="loadTableData">刷新列表</el-button>
        <el-button @click="handleRecommend">推荐车位</el-button>
        <el-button type="primary" @click="openAddDialog">新增车位</el-button>
      </div>
    </div>

    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="queryForm" class="search-form">
        <el-form-item label="区域 ID">
          <el-input
            v-model="queryForm.areaId"
            placeholder="请输入区域 ID"
            clearable
            style="width: 160px"
          />
        </el-form-item>

        <el-form-item label="车位状态">
          <el-select
            v-model="queryForm.spaceStatus"
            placeholder="请选择"
            clearable
            style="width: 160px"
          >
            <el-option label="空闲" :value="1" />
            <el-option label="占用" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="锁状态">
          <el-select
            v-model="queryForm.lockStatus"
            placeholder="请选择"
            clearable
            style="width: 160px"
          >
            <el-option label="未上锁" :value="0" />
            <el-option label="已上锁" :value="1" />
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
        <div class="card-title">车位列表</div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="spaceCode" label="车位编号" min-width="120" />
        <el-table-column prop="areaId" label="区域 ID" width="100" />
        <el-table-column prop="floorNo" label="楼层号" width="120" />
        <el-table-column prop="spaceType" label="车位类型" width="100" />

        <el-table-column label="车位状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getSpaceStatusTagType(row.spaceStatus)">
              {{ getSpaceStatusText(row.spaceStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="锁状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getLockStatusTagType(row.lockStatus)">
              {{ getLockStatusText(row.lockStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="distanceLevel" label="距离等级" width="100" />
        <el-table-column prop="recommendWeight" label="推荐权重" width="100" />

        <el-table-column label="操作" fixed="right" min-width="260">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">
              详情
            </el-button>

            <el-button link type="primary" @click="openEditDialog(row)">
              编辑
            </el-button>

            <el-button link type="warning" @click="openStatusDialog(row)">
              改状态
            </el-button>

            <el-button link type="danger" @click="handleDelete(row)">
              删除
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

    <el-dialog v-model="detailVisible" title="车位详情" width="520px">
      <div v-loading="detailLoading" class="detail-box">
        <div class="detail-item"><span>ID：</span>{{ detailData.id }}</div>
        <div class="detail-item"><span>车位编号：</span>{{ detailData.spaceCode }}</div>
        <div class="detail-item"><span>区域 ID：</span>{{ detailData.areaId }}</div>
        <div class="detail-item"><span>楼层号：</span>{{ detailData.floorNo }}</div>
        <div class="detail-item"><span>车位类型：</span>{{ detailData.spaceType }}</div>
        <div class="detail-item">
          <span>车位状态：</span>{{ getSpaceStatusText(detailData.spaceStatus) }}
        </div>
        <div class="detail-item">
          <span>锁状态：</span>{{ getLockStatusText(detailData.lockStatus) }}
        </div>
        <div class="detail-item"><span>距离等级：</span>{{ detailData.distanceLevel }}</div>
        <div class="detail-item">
          <span>推荐权重：</span>{{ detailData.recommendWeight }}
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="recommendVisible" title="推荐车位" width="720px">
      <el-table v-loading="recommendLoading" :data="recommendList" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="spaceCode" label="车位编号" min-width="120" />
        <el-table-column prop="areaId" label="区域 ID" width="100" />
        <el-table-column prop="floorNo" label="楼层号" width="120" />
        <el-table-column prop="distanceLevel" label="距离等级" width="100" />
        <el-table-column prop="recommendWeight" label="推荐权重" width="100" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="formVisible" :title="formTitle" width="620px">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px">
        <el-form-item label="区域 ID" prop="areaId">
          <el-input v-model="formData.areaId" placeholder="请输入区域 ID" />
        </el-form-item>

        <el-form-item label="车位编号" prop="spaceCode">
          <el-input v-model="formData.spaceCode" placeholder="请输入车位编号，如 A003" />
        </el-form-item>

        <el-form-item label="车位类型" prop="spaceType">
          <el-select v-model="formData.spaceType" style="width: 100%">
            <el-option label="普通车位" :value="1" />
            <el-option label="其他类型" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="车位状态" prop="spaceStatus">
          <el-select v-model="formData.spaceStatus" style="width: 100%">
            <el-option label="空闲" :value="1" />
            <el-option label="占用" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="锁状态" prop="lockStatus">
          <el-select v-model="formData.lockStatus" style="width: 100%">
            <el-option label="未上锁" :value="0" />
            <el-option label="已上锁" :value="1" />
          </el-select>
        </el-form-item>

        <el-form-item label="距离等级">
          <el-input v-model="formData.distanceLevel" placeholder="请输入距离等级" />
        </el-form-item>

        <el-form-item label="推荐权重">
          <el-input v-model="formData.recommendWeight" placeholder="请输入推荐权重" />
        </el-form-item>

        <el-form-item label="楼层号">
          <el-input v-model="formData.floorNo" placeholder="请输入楼层号，如 F1" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">
          {{ isEdit ? '确认编辑' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="statusVisible" title="更新车位状态" width="520px">
      <el-form ref="statusFormRef" :model="statusForm" :rules="statusRules" label-width="100px">
        <el-form-item label="车位状态" prop="spaceStatus">
          <el-select v-model="statusForm.spaceStatus" style="width: 100%">
            <el-option label="空闲" :value="1" />
            <el-option label="占用" :value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="锁状态" prop="lockStatus">
          <el-select v-model="statusForm.lockStatus" style="width: 100%">
            <el-option label="未上锁" :value="0" />
            <el-option label="已上锁" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="warning" :loading="statusLoading" @click="submitStatus">
          确认更新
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
  min-height: 180px;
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