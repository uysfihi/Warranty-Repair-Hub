<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getProductList, createProduct, updateProduct, deleteProduct, getExpiringProducts, getExpiredProducts } from '../api/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'


const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const total = ref(0)
const activeTab = ref('all')

// Reset pagination to page 1 when switching tabs
const handleTabChange = () => {
  queryParams.page = 1
  loadData()
}

const queryParams = reactive({ page: 1, pageSize: 10, name: '', days: 30 })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null, name: '', brand: '', model: '', category: '', serialNumber: '',
  purchaseDate: '', purchasePrice: null, currency: 'USD',
  warrantyStartDate: '', warrantyEndDate: '', description: ''
})

// Element Plus form validation rules
const rules = {
  name: [
    { required: true, message: 'Product name is required', trigger: 'blur' },
    { min: 2, max: 100, message: 'Length should be 2 to 100', trigger: 'blur' }
  ],
  category: [{ required: true, message: 'Category is required', trigger: 'blur' }],
  purchaseDate: [{ required: true, message: 'Purchase date is required', trigger: 'change' }],
  purchasePrice: [{ required: true, message: 'Price is required', trigger: 'blur' }],
  warrantyStartDate: [{ required: true, message: 'Start date is required', trigger: 'change' }],
  warrantyEndDate: [{ required: true, message: 'End date is required', trigger: 'change' }]
}

// Fetch product data based on the active tab (All / Expiring / Expired)
const loadData = async () => {
  loading.value = true
  try {
    let res
    if (activeTab.value === 'expiring') {
      res = await getExpiringProducts(queryParams)
    } else if (activeTab.value === 'expired') {
      res = await getExpiredProducts(queryParams)
    } else {
      res = await getProductList(queryParams)
    }

    if (res.code === 1) {
      tableData.value = res.data.data
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('Failed to load products')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

// Submit form with validation before making the API request
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        let res
        if (isEdit.value) {
          res = await updateProduct(formData.id, formData)
        } else {
          res = await createProduct(formData)
        }

        if (res.code === 1) {
          ElMessage.success(isEdit.value ? 'Updated successfully' : 'Added successfully')
          dialogVisible.value = false
          loadData()
        } else {
          ElMessage.error(res.message || 'Operation failed')
        }
      } catch (error) {
        ElMessage.error(error.response?.data?.message || 'Network error')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// Delete product with a confirmation dialog
const handleDelete = (row) => {
  ElMessageBox.confirm('Are you sure to delete this product?', 'Warning', { type: 'warning' })
      .then(async () => {
        try {
          const res = await deleteProduct(row.id)
          if (res.code === 1) {
            ElMessage.success('Deleted successfully')
            loadData()
          } else {
            ElMessage.error(res.message || 'Delete failed')
          }
        } catch (error) {
          ElMessage.error(error.response?.data?.message || 'Failed to delete product')
        }
      }).catch(() => {})
}

const resetForm = () => {
  formData.id = null
  formData.name = ''
  formData.brand = ''
  formData.model = ''
  formData.category = ''
  formData.serialNumber = ''
  formData.purchaseDate = ''
  formData.purchasePrice = null
  formData.currency = 'USD'
  formData.warrantyStartDate = ''
  formData.warrantyEndDate = ''
  formData.description = ''
}

const isExpired = (dateStr) => {
  if (!dateStr) return false
  return new Date(dateStr) < new Date()
}

onMounted(() => {
  const route = useRoute()
  const tabParam = route.query.tab

  if (tabParam && ['expiring', 'expired'].includes(tabParam)) {
    activeTab.value = tabParam
  }
  loadData()
})
</script>


<template>
  <div class="product-container">
    <!-- Tabs -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="demo-tabs" style="margin-bottom: 20px;">
      <el-tab-pane label="All Products" name="all"></el-tab-pane>
      <el-tab-pane label="Expiring Soon" name="expiring"></el-tab-pane>
      <el-tab-pane label="Expired" name="expired"></el-tab-pane>
    </el-tabs>

    <!-- Toolbar -->
    <div class="toolbar">
      <div class="search-box">
        <el-input
            v-model="queryParams.name"
            placeholder="Search by product name"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
      <el-button type="primary" :icon="Plus" @click="handleAdd">Add Product</el-button>
    </div>

    <!-- Data Table -->
    <el-table :data="tableData" v-loading="loading" border stripe class="data-table">
      <el-table-column prop="name" label="Product Name" min-width="150" />
      <el-table-column prop="brand" label="Brand" width="120" />
      <el-table-column prop="model" label="Model" width="120" />
      <el-table-column prop="serialNumber" label="Serial Number" width="150" />
      <el-table-column prop="warrantyEndDate" label="Warranty End" width="150">
        <template #default="scope">
          <el-tag :type="isExpired(scope.row.warrantyEndDate) ? 'danger' : 'success'">
            {{ scope.row.warrantyEndDate || 'N/A' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Actions" width="180" fixed="right">
        <template #default="scope">
          <el-button size="small" type="primary" link @click="handleEdit(scope.row)">Edit</el-button>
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

    <!-- Add/Edit Modal -->
    <el-dialog
        v-model="dialogVisible"
        :title="isEdit ? 'Edit Product' : 'Add Product'"
        width="700px"
        @close="resetForm"
    >
      <el-form :model="formData" :rules="rules" ref="formRef" label-width="140px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Product Name" prop="name">
              <el-input v-model="formData.name" placeholder="Enter product name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Category" prop="category">
              <el-input v-model="formData.category" placeholder="e.g., Electronics, Furniture" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Brand">
              <el-input v-model="formData.brand" placeholder="Enter brand" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Model">
              <el-input v-model="formData.model" placeholder="Enter model" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Serial Number">
              <el-input v-model="formData.serialNumber" placeholder="Enter serial number" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Purchase Date" prop="purchaseDate">
              <el-date-picker v-model="formData.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Purchase Price" prop="purchasePrice">
              <el-input-number v-model="formData.purchasePrice" :precision="2" :step="0.1" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Currency" required>
              <el-select v-model="formData.currency" placeholder="Select currency" style="width: 100%">
                <el-option label="USD" value="USD" />
                <el-option label="EUR" value="EUR" />
                <el-option label="CNY" value="CNY" />
                <el-option label="GBP" value="GBP" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Warranty Start" prop="warrantyStartDate">
              <el-date-picker v-model="formData.warrantyStartDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Warranty End" prop="warrantyEndDate">
              <el-date-picker v-model="formData.warrantyEndDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Description">
          <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="Enter product description" />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">Cancel</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">Confirm</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.product-container {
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
</style>