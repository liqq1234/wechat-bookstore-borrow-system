<template>
  <div class="home-container">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎使用</span>
        </div>
      </template>
      <div class="content">
        <h1>{{ projectName }}</h1>
        <p>这是基于 Vue 3 + Vite + Element Plus 构建的全新管理后台。</p>
        <div class="stats">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="今日借阅" :value="12" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="新增图书" :value="5" />
            </el-col>
            <el-col :span="8">
              <el-statistic title="活跃用户" :value="128" />
            </el-col>
          </el-row>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import base from '../utils/base'

const projectName = ref(base.getProjectName().projectName)
</script>

<style scoped>
.home-container {
  padding: 20px;
}
.welcome-card {
  max-width: 800px;
  margin: 40px auto;
  text-align: center;
}
.content h1 {
  font-size: 2.5rem;
  color: #409EFF;
  margin-bottom: 20px;
}
.stats {
  margin-top: 40px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}
</style>
