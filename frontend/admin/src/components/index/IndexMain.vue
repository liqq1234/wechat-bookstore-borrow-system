<template>
  <el-main class="index-main">
    <div class="main-wrapper">
      <bread-crumbs :title="title" class="bread-crumbs"></bread-crumbs>
      <div class="router-view-container">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </el-main>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import BreadCrumbs from '../common/BreadCrumbs.vue'
import menu from '../../utils/menu'
import storage from '../../utils/storage'

const title = ref('')
const role = ref('')

onMounted(() => {
  role.value = storage.get('role')
})
</script>

<style scoped>
.index-main {
  background-color: #F6F8FA;
  padding: 0;
  height: calc(100vh - 60px);
  overflow-y: auto;
}
.main-wrapper {
  padding: 0 24px 24px;
}
.router-view-container {
  padding: 20px;
  background: #FFFFFF;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
  min-height: calc(100vh - 180px);
}
.bread-crumbs {
  margin: 15px 0;
}

/* 切换动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
