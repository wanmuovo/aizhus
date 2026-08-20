<template>
  <div class="navbar">
    <div class="fale-box">
        <el-button @click="handleCollapse">
            <el-icon><Expand /></el-icon>
        </el-button>
        <p class="page-title">{{route.meta.title}}</p>
    </div>
    <div class="fale-box">
        <el-dropdown @command="handleCommand">
            <div class="fale-box">
                <el-avatar src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
                <p class="user-name">用户</p>
                <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
            </template>
        </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { useAdminStore } from '@/stores/admin'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { logout } from '@/api/admin'

const router = useRouter()
const route = useRoute()

const adminStore = useAdminStore()

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      logout().then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        ElMessage.success('退出登录成功')
        router.push('/auth/login')
      }).catch(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/auth/login')
      })
    }).catch(() => {})
  }
}

const handleCollapse = () => {
  adminStore.toggleCollapse()
}
</script>

<style scoped>
.navbar {
  height: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  background: white;
  box-shadow: 0 0 10px rgba(0, 21, 41, 0.08);
  border-bottom: 1px solid #f5f5f5;
  .fale-box {
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .page-title {
    font-size: 20px;
    margin-left: 20px;
    font-weight: bold;
    color: #151927;
  }
}
</style>
