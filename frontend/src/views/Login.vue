<script setup lang="js">
import { ref } from 'vue';
import { login, register } from '../api/auth.js';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { User, Lock, Message } from '@element-plus/icons-vue';

const router = useRouter()
const currentMode = ref('none')

const loginInfo = ref({ username: '', password: '' })
const registerInfo = ref({ username: '', password: '', confirmPassword: '', email: '' })

const showLogin = () => { currentMode.value = 'login'; };
const showRegister = () => { currentMode.value = 'register'; };
const goHome = () => { currentMode.value = 'none'; };

// Handle login and store JWT token
const login_btn = async () => {
  if (!loginInfo.value.username || !loginInfo.value.password) {
    ElMessage.warning("Please complete all fields");
    return;
  }
  try {
    const res = await login(loginInfo.value);
    if (res.code === 1) {
      localStorage.setItem('token', res.data.token);
      ElMessage.success("Login successful");
      router.push('/dashboard');
    } else {
      ElMessage.error(res.message || "Login failed");
    }
  } catch (error) {
    ElMessage.error("Login request failed");
  }
};

// Handle registration and switch back to login mode on success
const register_btn = async () => {
  if (!registerInfo.value.username || !registerInfo.value.password || !registerInfo.value.confirmPassword) {
    ElMessage.warning("Please complete all fields");
    return;
  }
  if (registerInfo.value.password !== registerInfo.value.confirmPassword) {
    ElMessage.warning("Passwords do not match");
    return;
  }
  try {
    const res = await register(registerInfo.value);
    if (res.code === 1) {
      ElMessage.success("Registration successful");
      loginInfo.value.username = registerInfo.value.username;
      loginInfo.value.password = '';
      registerInfo.value = { username: '', password: '', confirmPassword: '', email: '' };
      currentMode.value = 'login';
    } else {
      ElMessage.error(res.message || "Registration failed");
    }
  } catch (error) {
    const message = error.response?.data?.message;
    ElMessage.error(message || "Registration failed");
  }
};
</script>


<template>
  <div class="login-container">
    <!-- Left Brand Section (Visible on large screens) -->
    <div class="brand-section">
      <div class="brand-content">
        <h1>Warranty Hub</h1>
        <p>Streamline your product warranty and repair management.</p>
      </div>
    </div>

    <!-- Right Form Section -->
    <div class="form-section">
      <div class="form-wrapper">
        <div class="header">
          <h2 v-if="currentMode === 'none'">Welcome Back</h2>
          <h2 v-else-if="currentMode === 'login'">Sign In</h2>
          <h2 v-else-if="currentMode === 'register'">Create Account</h2>
          <p v-if="currentMode === 'none'">Please select an option to continue.</p>
        </div>

        <!-- Home Mode -->
        <div v-if="currentMode === 'none'" class="action-buttons">
          <el-button type="primary" size="large" class="main-btn" @click="showLogin">
            Login
          </el-button>
          <el-button size="large" class="sub-btn" @click="showRegister">
            Register
          </el-button>
        </div>

        <!-- Login Mode -->
        <div v-else-if="currentMode === 'login'" class="input-group">
          <el-input
              v-model="loginInfo.username"
              placeholder="Username"
              size="large"
              :prefix-icon="User"
              clearable
          />
          <el-input
              v-model="loginInfo.password"
              type="password"
              placeholder="Password"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="login_btn"
          />
          <div class="btn-group">
            <el-button size="large" class="back-btn" @click="goHome">Back</el-button>
            <el-button type="primary" size="large" class="submit-btn" @click="login_btn">Login</el-button>
          </div>
        </div>

        <!-- Register Mode -->
        <div v-else-if="currentMode === 'register'" class="input-group">
          <el-input
              v-model="registerInfo.username"
              placeholder="Username"
              size="large"
              :prefix-icon="User"
              clearable
          />
          <el-input
              v-model="registerInfo.email"
              placeholder="Email (Optional)"
              size="large"
              :prefix-icon="Message"
              clearable
          />
          <el-input
              v-model="registerInfo.password"
              type="password"
              placeholder="Password"
              size="large"
              :prefix-icon="Lock"
              show-password
          />
          <el-input
              v-model="registerInfo.confirmPassword"
              type="password"
              placeholder="Confirm Password"
              size="large"
              :prefix-icon="Lock"
              show-password
          />
          <div class="btn-group">
            <el-button size="large" class="back-btn" @click="goHome">Back</el-button>
            <el-button type="primary" size="large" class="submit-btn" @click="register_btn">Register</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
:global(html), :global(body), :global(#app) {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f3f4f6;
}

.login-container {
  display: flex;
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

/* Left Brand Section */
.brand-section {
  flex: 1;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  position: relative;
}

/* Background grid texture */
.brand-section::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-image:
      linear-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.05) 1px, transparent 1px);
  background-size: 30px 30px;
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
}

.brand-content h1 {
  font-size: 48px;
  font-weight: 800;
  margin-bottom: 20px;
  letter-spacing: 1px;
}

.brand-content p {
  font-size: 18px;
  color: #bfdbfe;
  max-width: 400px;
  line-height: 1.6;
}

/* Right Form Section */
.form-section {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #ffffff;
  padding: 40px;
  box-shadow: -10px 0 30px rgba(0, 0, 0, 0.05);
}

.form-wrapper {
  width: 100%;
  max-width: 380px;
}

.header {
  text-align: center;
  margin-bottom: 40px;
}

.header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 8px;
}

.header p {
  color: #6b7280;
  font-size: 15px;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.main-btn, .sub-btn {
  width: 100%;
  height: 50px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
}

.sub-btn {
  background-color: #f3f4f6;
  color: #374151;
  border: 1px solid #d1d5db;
}
.sub-btn:hover {
  background-color: #e5e7eb;
  color: #111827;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.btn-group {
  display: flex;
  gap: 12px;
  margin-top: 10px;
}

.back-btn {
  flex: 1;
  height: 46px;
  border-radius: 8px;
  background-color: #f3f4f6;
  border: 1px solid #e5e7eb;
  color: #4b5563;
}

.back-btn:hover {
  background-color: #e5e7eb;
  color: #111827;
}

.submit-btn {
  flex: 2;
  height: 46px;
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

/* Override Element Plus Input Styles */
:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #d1d5db inset;
  border-radius: 8px;
  padding: 2px 15px;
  background-color: #f9fafb;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6 inset !important;
  background-color: #ffffff;
}

/* Fix Chrome Autofill White Background */
:deep(input:-webkit-autofill),
:deep(input:-webkit-autofill:hover),
:deep(input:-webkit-autofill:focus) {
  -webkit-text-fill-color: #111827 !important;
  -webkit-box-shadow: 0 0 0px 1000px #ffffff inset !important;
  transition: background-color 5000s ease-in-out 0s;
}
</style>