<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getRepairList, createRepair, updateRepairStatus, deleteRepair } from '../api/repairRequest'
import { getProductList } from '../api/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowDown } from '@element-plus/icons-vue'
import { supabase } from '../utils/supabase'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)

const queryParams = reactive({ page: 1, pageSize: 10, keyword: '' })
const formData = reactive({ productId: '', issueTitle: '', issueDescription: '', imageUrl: ''})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRepairList(queryParams)
    if (res.code === 1) {
      tableData.value = res.data.data
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('Failed to load repair requests')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleAdd = () => {
  formData.productId = ''
  formData.issueTitle = ''
  formData.issueDescription = ''
  formData.imageUrl = ''
  loadProducts() // Load available products for the dropdown
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formData.productId || !formData.issueDescription) {
    ElMessage.warning('Please fill in all required fields')
    return
  }
  submitLoading.value = true
  try {
    const res = await createRepair(formData)
    if (res.code === 1) {
      ElMessage.success('Request submitted')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || 'Submission failed')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'Network error')
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('Are you sure to delete this request?', 'Warning', { type: 'warning' })
      .then(async () => {
        const res = await deleteRepair(row.id)
        if (res.code === 1) {
          ElMessage.success('Deleted successfully')
          loadData()
        }
      })
}

// Wrapper to pass parameters properly from the dropdown menu
const onCommand = (command, row) => {
  handleStatusChange(row, command)
}

// Validate status transitions and update repair request status
const handleStatusChange = (row, newStatus) => {
  if (row.status === newStatus) return

  const statusWeight = { 'PENDING': 1, 'IN_PROGRESS': 2, 'COMPLETED': 3 }
  const currentWeight = statusWeight[row.status] || 0
  const newWeight = statusWeight[newStatus] || 0

  // Prevent backward status transitions on the frontend
  if (newWeight < currentWeight) {
    ElMessage.warning("Status cannot be reverted backwards.")
    loadData()
    return
  }
  if (row.status === 'PENDING' && newStatus === 'COMPLETED') {
    ElMessage.warning("Please change to 'IN_PROGRESS' first.")
    loadData()
    return
  }
  if (row.status === 'COMPLETED') {
    ElMessage.warning("Completed requests cannot be modified.")
    loadData()
    return
  }

  ElMessageBox.confirm(
      `Change status from ${formatStatus(row.status)} to ${formatStatus(newStatus)}?`,
      'Confirm Status Change',
      { confirmButtonText: 'Yes', cancelButtonText: 'Cancel', type: 'warning' }
  ).then(async () => {
    try {
      const res = await updateRepairStatus(row.id, { status: newStatus })
      if (res.code === 1) {
        ElMessage.success('Status updated successfully')
        loadData()
      } else {
        ElMessage.error(res.message || 'Failed to update status')
        loadData()
      }
    } catch (error) {
      // Catch BusinessException from backend and revert UI state
      const serverMsg = error.response?.data?.message || 'Invalid status transition'
      ElMessage.error(serverMsg)
      loadData()
    }
  }).catch(() => {
    loadData()
  })
}

const productList = ref([])

const loadProducts = async () => {
  try {
    const res = await getProductList({ page: 1, pageSize: 100 })
    if (res.code === 1) {
      productList.value = res.data.data
    }
  } catch (error) {
    console.error("Failed to load products", error)
  }
}

const getStatusType = (status) => {
  switch (status) {
    case 'PENDING': return 'warning'
    case 'IN_PROGRESS': return 'primary'
    case 'COMPLETED': return 'success'
    default: return 'info'
  }
}

const formatStatus = (status) => {
  if (!status) return 'Unknown'
  return status.replace('_', ' ')
}

const handleCustomUpload = async (options) => {
  try {
    const file = options.file
    if (file.size > 2 * 1024 * 1024) {
      ElMessage.warning('Image size should be less than 2MB')
      return
    }

    const fileExt = file.name.split('.').pop()
    const fileName = `${Date.now()}-${Math.random().toString(36).substring(2)}.${fileExt}`

    const { data, error } = await supabase.storage
        .from('repair-images')
        .upload(fileName, file)

    if (error) throw error

    const { data: urlData } = supabase.storage
        .from('repair-images')
        .getPublicUrl(fileName)

    formData.imageUrl = urlData.publicUrl
    ElMessage.success('Image uploaded successfully')

    options.onSuccess(urlData.publicUrl)
  } catch (error) {
    console.error('Upload error:', error)
    ElMessage.error('Failed to upload image')
    options.onError(error)
  }
}
onMounted(() => {
  loadData()
})
</script>


<template>
  <div class="repair-container">
    <!-- Toolbar -->
    <div class="toolbar">
      <div class="search-box">
        <el-input
            v-model="queryParams.keyword"
            placeholder="Search by issue or product"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
      <el-button type="primary" :icon="Plus" @click="handleAdd">Submit Request</el-button>
    </div>

    <!-- Data Table -->
    <el-table :data="tableData" v-loading="loading" border stripe class="data-table">
      <el-table-column prop="id" label="ID" width="50" />
      <el-table-column prop="productName" label="Product" min-width="100" />
      <el-table-column prop="issueTitle" label="Issue Title" min-width="100" />
      <el-table-column prop="issueDescription" label="Issue Description" min-width="150" show-overflow-tooltip />

      <el-table-column label="Photo" width="70">
        <template #default="scope">
          <el-image
              v-if="scope.row.imageUrl"
              :src="scope.row.imageUrl"
              :preview-src-list="[scope.row.imageUrl]"
              preview-teleported
              :z-index="9999"
              hide-on-click-modal
              style="width: 40px; height: 40px; border-radius: 4px;"
              fit="cover"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>

      <!-- Status Column -->
      <el-table-column prop="status" label="Status" width="130">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)" effect="dark">
            {{ formatStatus(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="createdAt" label="Submitted At" width="180">
        <template #default="scope">
          {{ new Date(scope.row.createdAt).toLocaleString() }}
        </template>
      </el-table-column>

      <el-table-column label="Actions" width="220" fixed="right">
        <template #default="scope">
          <!-- Status Change Dropdown -->
          <el-dropdown trigger="click" @command="(status) => onCommand(status, scope.row)">
            <el-button size="small" type="primary" plain>
              Change Status <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="PENDING">Pending</el-dropdown-item>
                <el-dropdown-item command="IN_PROGRESS">In Progress</el-dropdown-item>
                <el-dropdown-item command="COMPLETED">Completed</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button size="small" type="danger" link @click="handleDelete(scope.row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
    <div class="pagination-container">
      <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
      />
    </div>

    <!-- Submit Request Modal -->
    <el-dialog v-model="dialogVisible" title="Submit Repair Request" width="500px">
      <el-form :model="formData" label-width="120px">
        <el-form-item label="Product" required>
          <el-select
              v-model="formData.productId"
              placeholder="Select a product"
              filterable
              style="width: 100%"
          >
            <el-option
                v-for="item in productList"
                :key="item.id"
                :label="`${item.name} (S/N: ${item.serialNumber || 'N/A'})`"
                :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Issue Title" required>
          <el-input v-model="formData.issueTitle" placeholder="Enter issue title" />
        </el-form-item>
        <el-form-item label="Issue Description" required>
          <el-input v-model="formData.issueDescription" type="textarea" :rows="4" placeholder="Describe the issue" />
        </el-form-item>

<!--        upload a photo-->
        <el-form-item label="Photo Evidence">
          <el-upload
              class="upload-demo"
              :show-file-list="false"
              :http-request="handleCustomUpload"
              accept="image/*"
          >
            <img v-if="formData.imageUrl" :src="formData.imageUrl" class="uploaded-image" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">Submit</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.repair-container {
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search-input {
  width: 300px;
}

.data-table {
  width: 100%;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
}


.uploaded-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 8px;
}
.upload-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  display: flex;
  justify-content: center;
  align-items: center;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
}
.upload-icon:hover {
  border-color: #409EFF;
  color: #409EFF;
}



</style>