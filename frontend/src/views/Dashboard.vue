<script setup>
import { ref, onMounted, computed } from 'vue'
import { getDashboardSummary } from '../api/dashboard'
import { ElMessage } from 'element-plus'
import { Box, CircleCheck, Warning, CircleClose } from '@element-plus/icons-vue'
import { BarChart } from 'echarts/charts'
import { GridComponent } from 'echarts/components'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'

// Register ECharts components
use([CanvasRenderer, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, BarChart])

const summaryData = ref({
  totalProducts: 0,
  activeWarranties: 0,
  expiringSoon: 0,
  expiredWarranties: 0
})

// Configuration for the warranty status doughnut chart
const chartOption = computed(() => {
  return {
    title: { text: 'Warranty Status', left: 'center' },
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: 'Warranty Status',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: [
          { value: summaryData.value.activeWarranties, name: 'Active', itemStyle: { color: '#67C23A' } },
          { value: summaryData.value.expiringSoon, name: 'Expiring Soon', itemStyle: { color: '#E6A23C' } },
          { value: summaryData.value.expiredWarranties, name: 'Expired', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  }
})

// Configuration for the repair request status bar chart
const barChartOption = computed(() => {
  return {
    title: { text: 'Repair Request Status', left: 'center' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: ['Pending', 'In Progress', 'Completed'], axisTick: { alignWithLabel: true } },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: 'Requests',
        type: 'bar',
        barWidth: '50%',
        data: [
          { value: summaryData.value.pendingRequests || 0, itemStyle: { color: '#E6A23C', borderRadius: [4, 4, 0, 0] } },
          { value: summaryData.value.inProgressRequests || 0, itemStyle: { color: '#409EFF', borderRadius: [4, 4, 0, 0] } },
          { value: summaryData.value.completedRequests || 0, itemStyle: { color: '#67C23A', borderRadius: [4, 4, 0, 0] } }
        ]
      }
    ]
  }
})

// Fetch dashboard summary data
const loadData = async () => {
  try {
    const res = await getDashboardSummary()
    if (res.code === 1) {
      summaryData.value = res.data
    }
  } catch (error) {
    ElMessage.error("Failed to load dashboard data")
  }
}

onMounted(() => {
  loadData()
})
</script>


<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>System Overview</h2>
      <p>Welcome back! Here is your warranty and repair summary.</p>
    </div>

    <el-alert
        v-if="summaryData.expiringSoon > 0"
        title="Action Required"
        type="warning"
        show-icon
        :closable="false"
        style="margin-bottom: 20px; border-radius: 8px;"
    >
      <template #default>
        You have <strong>{{ summaryData.expiringSoon }}</strong> product(s) whose warranty is expiring within 30 days.
        <el-button type="warning" link @click="$router.push('/products?tab=expiring')" style="font-weight: bold;">
          View Details
        </el-button>
      </template>
    </el-alert>

    <!-- Statistics Cards -->
    <el-row :gutter="20" class="card-row">
      <!-- Total Products -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-blue">
          <div class="card-content">
            <div class="text-info">
              <div class="card-title">Total Products</div>
              <div class="card-value">{{ summaryData.totalProducts || 0 }}</div>
            </div>
            <el-icon class="card-icon"><Box /></el-icon>
          </div>
        </el-card>
      </el-col>

      <!-- Active Warranties -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-green">
          <div class="card-content">
            <div class="text-info">
              <div class="card-title">Active Warranties</div>
              <div class="card-value">{{ summaryData.activeWarranties || 0 }}</div>
            </div>
            <el-icon class="card-icon"><CircleCheck /></el-icon>
          </div>
        </el-card>
      </el-col>

      <!-- Expiring Soon -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-yellow">
          <div class="card-content">
            <div class="text-info">
              <div class="card-title">Expiring Soon</div>
              <div class="card-value">{{ summaryData.expiringSoon || 0 }}</div>
            </div>
            <el-icon class="card-icon"><Warning /></el-icon>
          </div>
        </el-card>
      </el-col>

      <!-- Expired Warranties -->
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card card-red">
          <div class="card-content">
            <div class="text-info">
              <div class="card-title">Expired</div>
              <div class="card-value">{{ summaryData.expiredWarranties || 0 }}</div>
            </div>
            <el-icon class="card-icon"><CircleClose /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts Area -->
    <el-row :gutter="20" class="chart-row" style="margin-top: 30px;">
      <!-- Doughnut Chart -->
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" style="border-radius: 12px; padding: 10px;">
          <v-chart class="chart" :option="chartOption" autoresize />
        </el-card>
      </el-col>

      <!-- Bar Chart -->
      <el-col :xs="24" :md="12">
        <el-card shadow="hover" style="border-radius: 12px; padding: 10px;">
          <v-chart class="chart" :option="barChartOption" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard-container {
  padding: 30px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
}

.page-header p {
  margin: 8px 0 0 0;
  color: #909399;
  font-size: 14px;
}

/* Card Styles */
.stat-card {
  border: none;
  border-radius: 12px;
  color: white;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  overflow: hidden;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.text-info {
  display: flex;
  flex-direction: column;
}

.card-title {
  font-size: 14px;
  font-weight: 500;
  opacity: 0.9;
  margin-bottom: 8px;
}

.card-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.card-icon {
  font-size: 48px;
  opacity: 0.3;
}

/* Gradient Backgrounds */
.card-blue {
  background: linear-gradient(135deg, #409EFF 0%, #79bbff 100%);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.card-green {
  background: linear-gradient(135deg, #67C23A 0%, #95d475 100%);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

.card-yellow {
  background: linear-gradient(135deg, #E6A23C 0%, #eebe77 100%);
  box-shadow: 0 4px 12px rgba(230, 162, 60, 0.3);
}

.card-red {
  background: linear-gradient(135deg, #F56C6C 0%, #f89898 100%);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.3);
}

.chart {
  height: 400px;
  width: 100%;
}
</style>