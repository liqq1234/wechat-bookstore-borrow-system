<template>
  <el-aside width="220px" class="aside-container">
    <div class="logo-placeholder">
      <el-icon :size="24"><Management /></el-icon>
      <span>管理菜单</span>
    </div>
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        class="side-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        unique-opened
        router
      >



        <template v-for="(item, index) in roleMenuList" :key="index">
          <el-sub-menu :index="item.menu">
            <template #title>
              <el-icon>
                <component :is="getIcon(index)" />
              </el-icon>
              <span>{{ item.menu }}</span>
            </template>
            <el-menu-item 
              v-for="child in item.child" 
              :key="child.tableName"
              :index="'/' + child.tableName"
            >
              {{ child.menu }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-scrollbar>
  </el-aside>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { 
  Management, 
  HomeFilled, 
  UserFilled, 
  List, 
  Collection, 
  Comment, 
  Bell, 
  Box, 
  User, 
  Picture 
} from '@element-plus/icons-vue'
import menu from '../../utils/menu'
import storage from '../../utils/storage'

const route = useRoute()
const activeMenu = computed(() => route.path)
const role = ref(storage.get('role') || '管理员')
const menuList = ref([])

onMounted(() => {
  menuList.value = menu.list()
})

const roleMenuList = computed(() => {
  const currentRoleMenu = menuList.value.find(item => item.roleName === role.value)
  return currentRoleMenu ? currentRoleMenu.backMenu : []
})

const icons = [List, Collection, Comment, Bell, Box, User, Picture]
const getIcon = (index) => {
  return icons[index % icons.length]
}
</script>

<style scoped>
.aside-container {
  background-color: #304156;
  height: 100vh;
  transition: width 0.3s;
  overflow: hidden;
}
.logo-placeholder {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background-color: #2b2f3a;
  font-weight: bold;
}
.logo-placeholder span {
  margin-left: 10px;
  font-size: 16px;
}
.side-menu {
  border-right: none;
}
.side-menu:not(.el-menu--collapse) {
  width: 220px;
}
:deep(.el-menu-item.is-active) {
  background-color: #263445 !important;
}
:deep(.el-sub-menu__title:hover),
:deep(.el-menu-item:hover) {
  background-color: #263445 !important;
}
</style>
