<template>
  <div id="app" class="gis-app">
    <!-- 顶部导航栏 -->
    <el-header class="app-header">
      <div class="header-left">
        <h1 class="app-title">南昌"健康 e键查"便民服务平台</h1>
      </div>
      <div class="header-tabs">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="健康地图" name="health-map"></el-tab-pane>
          <el-tab-pane label="风险提示" name="risk-alert"></el-tab-pane>
          <el-tab-pane label="紧急求助" name="emergency"></el-tab-pane>
          <el-tab-pane label="就医服务" name="medical-service"></el-tab-pane>
          <el-tab-pane label="个人中心" name="personal-center"></el-tab-pane>
        </el-tabs>
      </div>
      <div class="header-right">
        <span class="location-info">南昌市</span>
        <el-button v-if="!user" type="primary" size="small" @click="showLogin = true">登录</el-button>
        <el-dropdown v-else @command="handleUserCommand">
          <el-avatar :size="32" class="user-avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-container class="main-container">
      <el-main class="map-main">
        <router-view />
      </el-main>
    </el-container>

    <!-- 登录对话框 -->
    <el-dialog v-model="showLogin" title="用户登录" width="400px" :close-on-click-modal="false">
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin">登录</el-button>
        <el-button type="text" @click="showRegister = true">注册</el-button>
      </template>
    </el-dialog>

    <!-- 注册对话框 -->
    <el-dialog v-model="showRegister" title="用户注册" width="500px" :close-on-click-modal="false">
      <el-form :model="registerForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="registerForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import api from './api'

export default {
  name: 'App',
  components: {
    User
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
    const showLogin = ref(false)
    const showRegister = ref(false)
    const activeTab = ref('health-map')
    const suppressRouteSync = ref(false)
    
    const loginForm = ref({
      username: '',
      password: ''
    })
    
    const registerForm = ref({
      username: '',
      password: '',
      phone: '',
      realName: ''
    })
    
    // 监听路由变化，同步tab（在我们主动触发浮窗切换时可以短暂抑制路由同步，避免覆盖用户点击）
    watch(() => route.path, (newPath) => {
      if (suppressRouteSync.value) {
        return
      }
      const pathMap = {
        '/health-map': 'health-map',
        '/risk-alert': 'risk-alert',
        '/emergency': 'emergency',
        '/medical-service': 'medical-service',
        '/personal-center': 'personal-center'
      }
      activeTab.value = pathMap[newPath] || 'health-map'
    }, { immediate: true })
    
    const handleTabChange = async (tabName) => {
      // 风险提示和就医服务：在地图页左侧工具条中展示
      if (tabName === 'risk-alert' || tabName === 'medical-service') {
        // 保持在健康地图页面
        if (route.path !== '/health-map') {
          try {
            await router.push('/health-map')
          } catch (e) {
            // 忽略重复导航或路由错误，继续发送事件
          }
        }
        // 通知 HealthMap 切换左侧内容
        // 在路由导航时短暂抑制路由->tab 的同步，避免路由变化覆盖用户的点击指示
        suppressRouteSync.value = true
        setTimeout(() => { suppressRouteSync.value = false }, 300)
        window.dispatchEvent(new CustomEvent('show-floating-window', { detail: { type: tabName } }))
        // 确保激活指示器指向用户点击的标签
        activeTab.value = tabName
        return
      }

      const routeMap = {
        'health-map': '/health-map',
        'emergency': '/emergency',
        'personal-center': '/personal-center'
      }

      // 切回健康地图时清空左侧特殊模式，恢复默认工具条
      if (tabName === 'health-map') {
        // 先切回路由（只有在非当前路由时才导航），再通知重置左侧面板，避免组件未挂载时丢事件
        if (route.path !== '/health-map') {
          try {
            await router.push('/health-map')
          } catch (e) {
            // 忽略导航错误
          }
        }
        // 无论路由是否变化，都必须发送重置事件，确保 HealthMap 恢复默认面板
        window.dispatchEvent(new CustomEvent('show-floating-window', { detail: { type: null } }))
        return
      }

      router.push(routeMap[tabName] || '/health-map')
    }
    
    const handleLogin = async () => {
      try {
        const res = await api.post('/api/user/login', null, {
          params: loginForm.value
        })
        if (res.data.code === 200) {
          user.value = res.data.data
          localStorage.setItem('user', JSON.stringify(res.data.data))
          showLogin.value = false
          ElMessage.success('登录成功')
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (error) {
        ElMessage.error('登录失败')
      }
    }
    
    const handleRegister = async () => {
      try {
        const res = await api.post('/api/user/register', registerForm.value)
        if (res.data.code === 200) {
          ElMessage.success('注册成功，请登录')
          showRegister.value = false
          showLogin.value = true
        } else {
          ElMessage.error(res.data.message)
        }
      } catch (error) {
        ElMessage.error('注册失败')
      }
    }
    
    const handleUserCommand = (command) => {
      if (command === 'logout') {
        user.value = null
        localStorage.removeItem('user')
        router.push('/health-map')
        ElMessage.success('已退出登录')
      }
    }
    
    return {
      user,
      showLogin,
      showRegister,
      activeTab,
      loginForm,
      registerForm,
      handleTabChange,
      handleLogin,
      handleRegister,
      handleUserCommand
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.gis-app {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100vw;
  margin: 0;
  padding: 0;
  background: #0a1929;
  color: #fff;
}

/* 顶部导航栏 */
.app-header {
  height: 60px !important;
  background: linear-gradient(135deg, #1e3a5f 0%, #2d4a6f 100%);
  border-bottom: 2px solid #3d5a7f;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  z-index: 1000;
  position: relative; /* create a stacking context for clipping the active indicator */
  overflow: hidden; /* prevent the tab active indicator from overflowing into the map */
}

.header-left {
  flex: 0 0 auto;
  margin-right: 30px;
}

.app-title {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
  margin: 0;
  white-space: nowrap;
}

.header-tabs {
  flex: 1;
  display: flex;
  justify-content: center;
}

.header-tabs .el-tabs {
  height: 60px;
}

.header-tabs .el-tabs__header {
  margin: 0;
  border: none;
}

.header-tabs .el-tabs__nav-wrap::after {
  display: none;
}

.header-tabs .el-tabs__item {
  color: rgba(255, 255, 255, 0.7);
  padding: 0 20px;
  height: 60px;
  line-height: 60px;
  font-size: 14px;
}

.header-tabs .el-tabs__item.is-active {
  color: #409eff;
  font-weight: bold;
}

.header-tabs .el-tabs__active-bar {
  background-color: #409eff;
  height: 4px; /* make the bar short so it doesn't intrude visually */
  bottom: 6px; /* keep the bar inside the header */
  border-radius: 2px;
  z-index: 2; /* ensure it sits above tab items but inside header stacking context */
}

.header-right {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 15px;
}

.location-info {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.user-avatar {
  cursor: pointer;
  background: #409eff;
}

/* 主容器 */
.main-container {
  flex: 1;
  width: 100vw;
  overflow: hidden;
  margin: 0;
  padding: 0;
}

/* 主内容区域 */
.map-main {
  padding: 0 !important;
  background: #0f1e2e;
  position: relative;
  overflow: hidden;
  width: 100vw;
}

/* Element Plus 组件样式覆盖 */
.el-dialog {
  background: #1e3a5f;
  border: 1px solid #3d5a7f;
}

.el-dialog__header {
  background: #2d4a6f;
  padding: 15px 20px;
  border-bottom: 1px solid #3d5a7f;
}

.el-dialog__title {
  color: #fff;
}

.el-dialog__body {
  background: #1e3a5f;
  color: #fff;
}

.el-form-item__label {
  color: rgba(255, 255, 255, 0.8);
}

.el-input__inner {
  background: #2d4a6f;
  border-color: #3d5a7f;
  color: #fff;
}

.el-input__inner::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.el-button--primary {
  background: #409eff;
  border-color: #409eff;
}

.el-button--primary:hover {
  background: #66b1ff;
  border-color: #66b1ff;
}
</style>
