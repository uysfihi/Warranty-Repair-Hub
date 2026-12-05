<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Platform, Odometer, Box, Tools, Fold, Expand, ArrowDown, User } from '@element-plus/icons-vue'
import request from '../api/request'
import { Bell } from '@element-plus/icons-vue'
import { getDashboardSummary } from '../api/dashboard'

const route = useRoute()
const router = useRouter()
const unreadCount = ref(0)
const isRead = ref(false)


const isCollapse = ref(false)
const toggleCollapse = () => { isCollapse.value = !isCollapse.value }

const currentRouteName = computed(() => {
  return route.name || 'Dashboard'
})

// Profile Logic
const profileVisible = ref(false)
const userProfile = ref({})
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

// Clear password inputs when modal closes for security
const resetProfileForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

// Fetch current user profile data
const openProfile = async () => {
  profileVisible.value = true
  try {
    const res = await request.get('/users/profile')
    if (res.code === 1) {
      userProfile.value = res.data
    }
  } catch (error) {
    ElMessage.error('Failed to load profile')
  }
}

// Submit password update and force re-login
const submitPassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('Please fill in all password fields')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('New passwords do not match')
    return
  }

  try {
    const res = await request.put('/users/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.code === 1) {
      ElMessage.success('Password updated successfully. Please login again.')
      profileVisible.value = false
      localStorage.removeItem('token')
      router.push('/login')
    } else {
      ElMessage.error(res.message || 'Failed to update password')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || 'Network error')
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('Are you sure you want to logout?', 'Warning', {
      confirmButtonText: 'Yes', cancelButtonText: 'Cancel', type: 'warning',
    }).then(() => {
      localStorage.removeItem('token')
      router.push('/login')
    })
  } else if (command === 'profile') {
    openProfile()
  }
}

const fetchNotifications = async () => {
  try {
    const res = await getDashboardSummary()
    if (res.code === 1) {
      unreadCount.value = res.data.expiringSoon
    }
  } catch (error) {
    console.error("Failed to load notifications")
  }
}

const goToExpiring = () => {
  isRead.value = true
  router.push('/products?tab=expiring')
}


onMounted(() => {
  fetchNotifications()
})

</script>


<template>
  <div class="app-wrapper">
    <!-- Sidebar -->
    <aside class="sidebar" :class="{ 'is-collapsed': isCollapse }">
      <div class="logo">
        <el-icon :size="24" color="#409EFF"><Platform /></el-icon>
        <span v-show="!isCollapse" class="logo-text">Warranty Hub</span>
      </div>

      <el-menu :default-active="route.path" class="sidebar-menu" :collapse="isCollapse" :router="true">
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>Dashboard</template>
        </el-menu-item>
        <el-menu-item index="/products">
          <el-icon><Box /></el-icon>
          <template #title>Products</template>
        </el-menu-item>
        <el-menu-item index="/repair-requests">
          <el-icon><Tools /></el-icon>
          <template #title>Repairs</template>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- Main Content Area -->
    <div class="main-container" :class="{ 'is-collapsed': isCollapse }">
      <header class="navbar">
        <div class="navbar-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">Home</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>


        <div class="navbar-right">

          <el-popover placement="bottom" :width="300" trigger="click">
            <template #reference>
              <el-badge :value="isRead ? '' : unreadCount"
                        :hidden="unreadCount === 0"
                        :is-dot="isRead && unreadCount > 0"
                        class="bell-icon">
                <el-icon :size="20"><Bell /></el-icon>
              </el-badge>
            </template>
            <div class="notification-box">
              <h4>Notifications</h4>
              <el-empty v-if="unreadCount === 0" description="No new alerts" :image-size="60" />
              <div v-else class="msg-item">
                <el-tag type="warning" size="small">Warning</el-tag>
                <p>You have {{ unreadCount }} product(s) expiring soon.</p>
                <el-button type="primary" link size="small" @click="goToExpiring">View</el-button>
              </div>
            </div>
          </el-popover>

          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" style="background-color: #409EFF">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">My Account</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">Profile</el-dropdown-item>
                <el-dropdown-item command="logout" divided>Logout</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <!-- Profile Modal -->
    <!-- Profile Modal -->
    <el-dialog
        v-model="profileVisible"
        title=""
        width="720px"
        @close="resetProfileForm"
        class="split-profile-dialog"
        :show-close="false"
    >
      <div class="split-layout">
        <div class="left-panel">
          <el-icon class="close-btn-left" @click="profileVisible = false"><Close /></el-icon>

          <div class="avatar-wrapper">
            <el-avatar :size="90" class="profile-avatar">
              {{ userProfile.username ? userProfile.username.charAt(0).toUpperCase() : 'U' }}
            </el-avatar>
          </div>

          <h2 class="user-name">{{ userProfile.username || 'Loading...' }}</h2>
          <p class="user-email">{{ userProfile.email || 'No email bound' }}</p>

          <div class="account-badges">
            <el-tag type="success" effect="dark" round size="small">Active</el-tag>
            <el-tag type="info" effect="plain" round size="small">ID: {{ userProfile.id || '-' }}</el-tag>
          </div>

          <div class="left-divider"></div>

          <div class="security-tip">
            <el-icon><Warning /></el-icon>
            <span>Your account is protected by JWT and BCrypt encryption.</span>
          </div>
        </div>

        <div class="right-panel">
          <div class="panel-header">
            <h3>Security Settings</h3>
            <p>Update your password to keep your account safe.</p>
          </div>

          <el-form label-position="top" :model="passwordForm" class="clean-form">
            <el-form-item label="Current Password" required>
              <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  show-password
                  placeholder="Enter current password"
                  size="large"
                  :prefix-icon="Lock"
              />
            </el-form-item>

            <el-form-item label="New Password" required>
              <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                  placeholder="Enter new password"
                  size="large"
                  :prefix-icon="Key"
              />
            </el-form-item>

            <el-form-item label="Confirm New Password" required>
              <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  show-password
                  placeholder="Confirm new password"
                  size="large"
                  :prefix-icon="Key"
              />
            </el-form-item>
          </el-form>

          <div class="right-footer">
            <el-button @click="profileVisible = false" size="large" class="cancel-btn">Cancel</el-button>
            <el-button type="primary" @click="submitPassword" size="large" class="save-btn">Update Password</el-button>
          </div>
        </div>
      </div>
    </el-dialog>  </div>

</template>

<style scoped>
/* Layout Wrapper */
.app-wrapper { display: flex; height: 100vh; width: 100vw; background-color: #f5f7fa; overflow: hidden; }

/* Sidebar */
.sidebar { width: 220px; background-color: #ffffff; transition: width 0.3s ease; box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05); display: flex; flex-direction: column; z-index: 10; }
.sidebar.is-collapsed { width: 64px; }
.logo { height: 60px; display: flex; align-items: center; justify-content: center; padding: 0 16px; font-size: 18px; font-weight: 700; color: #303133; border-bottom: 1px solid #f0f0f0; white-space: nowrap; }
.logo-text { margin-left: 10px; }
.sidebar-menu { border-right: none; flex: 1; padding: 10px; }
:deep(.el-menu-item) { border-radius: 8px; margin-bottom: 5px; color: #606266; }
:deep(.el-menu-item:hover) { background-color: #f5f7fa; color: #409EFF; }
:deep(.el-menu-item.is-active) { background-color: #e6f1fc; color: #409EFF; font-weight: bold; }

/* Main Container & Navbar */
.main-container { flex: 1; display: flex; flex-direction: column; transition: margin-left 0.3s ease; min-width: 0; }
.navbar { height: 60px; background-color: #ffffff; display: flex; justify-content: space-between; align-items: center; padding: 0 20px; box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05); z-index: 9; }
.navbar-left { display: flex; align-items: center; gap: 20px; }
.collapse-btn { font-size: 20px; cursor: pointer; color: #606266; }
.collapse-btn:hover { color: #409EFF; }
.navbar-right { display: flex; align-items: center; }
.user-info { display: flex; align-items: center; cursor: pointer; gap: 8px; }
.username { font-size: 14px; color: #606266; }

/* Main Content */
.app-main { flex: 1; padding: 20px; overflow-y: auto; }

/* Route Transition Animation */
.fade-transform-enter-active, .fade-transform-leave-active { transition: all 0.3s; }
.fade-transform-enter-from { opacity: 0; transform: translateX(-10px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(10px); }

/* Notification Bell */
.bell-icon { cursor: pointer; color: #606266; margin-right: 20px; transition: color 0.3s; }
.bell-icon:hover { color: #409EFF; }
.notification-box h4 { margin: 0 0 10px 0; }
.msg-item p { font-size: 14px; color: #333; margin: 5px 0 10px 0; }

/* ================= Split Profile Dialog ================= */
:deep(.split-profile-dialog) {
  border-radius: 20px !important;
  overflow: hidden;
  padding: 0;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25) !important;
}
:deep(.split-profile-dialog .el-dialog__header) {
  display: none;
}
:deep(.split-profile-dialog .el-dialog__body) {
  padding: 0;
}

.split-layout {
  display: flex;
  height: 520px;
}

.left-panel {
  width: 280px;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  padding: 40px 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  position: relative;
  color: white;
}

.close-btn-left {
  position: absolute;
  top: 20px;
  left: 20px;
  font-size: 20px;
  color: #64748b;
  cursor: pointer;
  transition: color 0.2s;
}
.close-btn-left:hover {
  color: #f1f5f9;
}

.avatar-wrapper {
  margin-top: 20px;
  margin-bottom: 20px;
  padding: 5px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
}
.profile-avatar {
  background: #1e293b !important;
  font-size: 40px;
  font-weight: bold;
  border: 3px solid #0f172a;
}

.user-name {
  margin: 0 0 5px 0;
  font-size: 20px;
  font-weight: 700;
  color: #f8fafc;
}
.user-email {
  margin: 0 0 20px 0;
  font-size: 13px;
  color: #94a3b8;
}

.account-badges {
  display: flex;
  gap: 10px;
  margin-bottom: 30px;
}

.left-divider {
  width: 100%;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin-bottom: 20px;
}

.security-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12px;
  color: #64748b;
  text-align: left;
  line-height: 1.5;
}
.security-tip .el-icon {
  margin-top: 2px;
  color: #eab308;
}

.right-panel {
  flex: 1;
  padding: 30px 30px;
  background: #ffffff;
  display: flex;
  flex-direction: column;
}

.panel-header {
  margin-bottom: 30px;
}
.panel-header h3 {
  margin: 0 0 5px 0;
  font-size: 22px;
  color: #0f172a;
  font-weight: 700;
}
.panel-header p {
  margin: 0;
  font-size: 14px;
  color: #64748b;
}

.clean-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
  padding-bottom: 6px;
}
.clean-form :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  background-color: #f8fafc;
  padding: 4px 15px;
  transition: all 0.2s;
}
.clean-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #3b82f6 inset !important;
  background-color: #ffffff;
}

.right-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}
.cancel-btn {
  border-radius: 10px;
  background: #f1f5f9;
  border: none;
  color: #475569;
}
.cancel-btn:hover {
  background: #e2e8f0;
  color: #0f172a;
}
.save-btn {
  border-radius: 10px;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  border: none;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
  transition: all 0.3s;
}
.save-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.4);
}
</style>