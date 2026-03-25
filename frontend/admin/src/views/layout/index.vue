<template>
  <el-container class="layout-container">
    <index-aside />
    <el-container direction="vertical">
      <index-header />
      <index-main />
    </el-container>
  </el-container>
</template>

<script setup>
import IndexHeader from '../../components/index/IndexHeader.vue'
import IndexAside from '../../components/index/IndexAside.vue'
import IndexMain from '../../components/index/IndexMain.vue'
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}
</style>
