<template>
  <div class="navbar">
    <div class="left-box">
      <div class="title-name">{{ projectName }}</div>
    </div>
    <div class="right-menu">
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info-wrapper">
          <el-avatar 
            :size="32" 
            :src="userAvatar"
            class="user-avatar"
          >
            {{ adminName.charAt(0) }}
          </el-avatar>
          <div class="user-text">
            <span class="username">{{ adminName }}</span>
            <el-tag size="small" type="success" effect="light" class="role-tag">{{ role }}</el-tag>
          </div>
          <el-icon class="el-icon--right"><CaretBottom /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="center">
              <el-icon><User /></el-icon>个人信息
            </el-dropdown-item>
            <el-dropdown-item command="password">
              <el-icon><Lock /></el-icon>修改密码
            </el-dropdown-item>
            <el-dropdown-item divided command="logout" class="logout-item">
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, getCurrentInstance } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { SwitchButton, CaretBottom, User, Lock } from '@element-plus/icons-vue'
import storage from '../../utils/storage'
import base from '../../utils/base'

const router = useRouter()
const { proxy } = getCurrentInstance()
const projectName = ref(base.getProjectName().projectName)
const role = ref('')
const adminName = ref('')
const userAvatar = ref('')

const getSession = async () => {
  const table = storage.get('sessionTable')
  if (!table) return
  try {
    const { data: res } = await proxy.$http.get(`${table}/session`)
    if (res && res.code === 0) {
      const u = res.data
      adminName.value = u.username || u.yonghuName || 'Admin'
      userAvatar.value = u.yonghuPhoto || u.photo || ''
    }
  } catch (err) {}
}

onMounted(() => {
  role.value = storage.get('role') || '管理员'
  getSession()
})

const handleCommand = (command) => {
  if (command === 'center') {
    router.push('/center')
  } else if (command === 'password') {
    router.push('/updatePassword')
  } else if (command === 'logout') {
    onLogout()
  }
}

const onLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    storage.clear()
    ElMessage.success('已安全退出')
    router.replace('/login')
  })
}
</script>

<style scoped>
.navbar {
  height: 60px;
  background-color: #FFFFFF;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0,21,41,0.08);
  position: relative;
  z-index: 10;
}
.title-name {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}
.right-menu {
  display: flex;
  align-items: center;
}
.user-info-wrapper {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 8px;
  height: 40px;
  border-radius: 4px;
  transition: background 0.3s;
}
.user-info-wrapper:hover {
  background: rgba(0, 0, 0, 0.025);
}
.user-avatar {
  background: #409EFF;
  font-weight: bold;
}
.user-text {
  display: flex;
  flex-direction: column;
  margin: 0 8px;
  line-height: 1.2;
}
.username {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}
.role-tag {
  margin-top: 2px;
  transform: scale(0.85);
  transform-origin: left top;
}
.logout-item {
  color: #F56C6C !important;
}
.el-icon--right {
  margin-left: 4px;
  font-size: 12px;
  color: #909399;
}
</style>
