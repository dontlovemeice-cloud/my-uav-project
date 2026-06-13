<template>
  <div class="uav-page">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item label="型号">
          <el-input v-model="query.model" placeholder="无人机型号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="制造商">
          <el-input v-model="query.manufacturer" placeholder="制造商" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">无人机列表</span>
          <div>
            <el-button type="success" :icon="MagicStick" @click="openAiDialog">AI生成属性</el-button>
            <el-button type="primary" :icon="Plus" @click="openForm()">新增无人机</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" stripe border style="width: 100%">
        <el-table-column prop="model" label="型号" min-width="140" show-overflow-tooltip />
        <el-table-column prop="manufacturer" label="制造商" min-width="120" />
        <el-table-column prop="endurance" label="续航(分钟)" width="110" align="center" />
        <el-table-column prop="maxPayload" label="最大载重(kg)" width="120" align="center" />
        <el-table-column prop="windResistance" label="抗风等级" width="100" align="center" />
        <el-table-column prop="maxSpeed" label="最大速度(km/h)" width="140" align="center" />
        <el-table-column prop="maxAltitude" label="最大高度(m)" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openForm(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="formVisible"
      :title="form.id ? '编辑无人机' : '新增无人机'"
      width="640px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="130px">
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入无人机型号" />
        </el-form-item>
        <el-form-item label="制造商" prop="manufacturer">
          <el-input v-model="form.manufacturer" placeholder="请输入制造商" />
        </el-form-item>
        <el-form-item label="续航时间(分钟)" prop="endurance">
          <el-input-number v-model="form.endurance" :min="0" :max="999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大载重(kg)" prop="maxPayload">
          <el-input-number v-model="form.maxPayload" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="抗风等级" prop="windResistance">
          <el-input-number v-model="form.windResistance" :min="1" :max="6" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大速度(km/h)" prop="maxSpeed">
          <el-input-number v-model="form.maxSpeed" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大高度(m)" prop="maxAltitude">
          <el-input-number v-model="form.maxAltitude" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="电池容量(mAh)" prop="batteryCapacity">
          <el-input-number v-model="form.batteryCapacity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- AI生成对话框 -->
    <el-dialog v-model="aiVisible" title="AI自动生成属性" width="480px" destroy-on-close>
      <el-form @submit.prevent>
        <el-form-item label="无人机型号">
          <el-input v-model="aiModel" placeholder="例如：DJI Mavic 3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiVisible = false">取消</el-button>
        <el-button type="success" :loading="aiLoading" :icon="MagicStick" @click="handleAiGenerate">
          生成并填充
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, MagicStick } from '@element-plus/icons-vue'
import { getUavList, createUav, updateUav, deleteUav, aiGenerateUav } from '@/api/uav'

const loading = ref(false)
const submitLoading = ref(false)
const aiLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const formVisible = ref(false)
const aiVisible = ref(false)
const aiModel = ref('')
const formRef = ref()

const query = reactive({
  model: '',
  manufacturer: '',
  status: null,
  pageNum: 1,
  pageSize: 10
})

const defaultForm = () => ({
  id: null,
  model: '',
  manufacturer: '',
  endurance: null,
  maxPayload: null,
  windResistance: null,
  maxSpeed: null,
  maxAltitude: null,
  batteryCapacity: null,
  status: 1,
  remark: ''
})

const form = reactive(defaultForm())

const formRules = {
  model: [{ required: true, message: '请输入无人机型号', trigger: 'blur' }]
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getUavList(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  fetchList()
}

const handleReset = () => {
  query.model = ''
  query.manufacturer = ''
  query.status = null
  query.pageNum = 1
  fetchList()
}

const openForm = (row) => {
  Object.assign(form, row ? { ...row } : defaultForm())
  formVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.id) {
      await updateUav(form)
      ElMessage.success('修改成功')
    } else {
      await createUav(form)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    fetchList()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除无人机「${row.model}」吗？`, '警告', { type: 'warning' })
  await deleteUav(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

const openAiDialog = () => {
  aiModel.value = ''
  aiVisible.value = true
}

const handleAiGenerate = async () => {
  if (!aiModel.value.trim()) {
    ElMessage.warning('请输入无人机型号')
    return
  }
  aiLoading.value = true
  try {
    const res = await aiGenerateUav(aiModel.value.trim())
    Object.assign(form, defaultForm(), res.data)
    aiVisible.value = false
    formVisible.value = true
    ElMessage.success('AI属性生成成功，请确认后保存')
  } finally {
    aiLoading.value = false
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.uav-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}

.table-card {
  flex: 1;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
