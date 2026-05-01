<template>
  <header class="header">
    <div class="header-inner">
      <router-link to="/" class="logo">
        <span class="logo-icon">⌨️</span>
        <span class="logo-text">Byte Notes</span>
      </router-link>
      <nav class="nav">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/projects" class="nav-link">项目</router-link>
        <template v-if="authStore.isAuthenticated">
          <router-link to="/admin/articles" class="nav-link">管理</router-link>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-info">
              {{ authStore.username }}
              <el-icon><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="admin-articles">文章管理</el-dropdown-item>
                <el-dropdown-item command="admin-projects">项目管理</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <router-link v-else to="/login" class="nav-link login-btn">登录</router-link>
      </nav>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

function handleCommand(command) {
  switch (command) {
    case 'admin-articles':
      router.push('/admin/articles')
      break
    case 'admin-projects':
      router.push('/admin/projects')
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        authStore.logout()
        router.push('/')
      }).catch(() => {})
      break
  }
}
</script>

<style scoped>
.header {
  background: var(--bg-dark);
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: var(--shadow-md);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #ffffff;
  font-size: 1.25rem;
  font-weight: 700;
}

.logo:hover {
  color: #ffffff;
}

.logo-icon {
  font-size: 1.5rem;
}

.nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-link {
  color: #94a3b8;
  padding: 8px 16px;
  border-radius: var(--radius-sm);
  font-size: 0.95rem;
  transition: all 0.2s ease;
  text-decoration: none;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.1);
}

.login-btn {
  background: var(--primary-color);
  color: #ffffff !important;
  padding: 6px 20px;
  border-radius: var(--radius-sm);
}

.login-btn:hover {
  background: var(--primary-hover);
}

.user-info {
  color: #94a3b8;
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: var(--radius-sm);
  font-size: 0.95rem;
  transition: all 0.2s ease;
}

.user-info:hover {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.1);
}
</style>
