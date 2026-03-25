<template>
  <div class="main-content">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="公告标题">
        <el-input v-model="searchForm.newsName" placeholder="公告标题" clearable @keyup.enter="search" />
      </el-form-item>
      <el-form-item label="公告类型">
        <el-select v-model="searchForm.newsTypes" placeholder="公告类型" clearable>
          <el-option
            v-for="item in newsTypesOptions"
            :key="item.codeIndex"
            :label="item.indexName"
            :value="item.codeIndex"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="search" :icon="Search">查询</el-button>
        <el-button type="success" @click="addOrUpdateHandler()" :icon="Plus" v-if="isAuth('news','新增')">新增</el-button>
        <el-button 
          type="danger" 
          @click="deleteHandler()" 
          :icon="Delete" 
          :disabled="dataListSelections.length <= 0"
          v-if="isAuth('news','删除')"
        >批量删除</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格栏 -->
    <div class="table-container">
      <el-table
        v-loading="dataListLoading"
        :data="dataList"
        border
        stripe
        style="width: 100%"
        @selection-change="selectionChangeHandler"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="序号" width="70" align="center" />
        
        <el-table-column prop="newsName" label="公告标题" min-width="150" show-overflow-tooltip />
        <el-table-column prop="newsValue" label="公告类型" width="120" align="center" />
        
        <el-table-column label="公告图片" width="120" align="center">
          <template #default="scope">
            <el-image 
              v-if="scope.row.newsPhoto"
              style="width: 80px; height: 60px; border-radius: 4px"
              :src="scope.row.newsPhoto" 
              :preview-src-list="[scope.row.newsPhoto]"
              preview-teleported
              fit="cover"
            />
            <span v-else>无图片</span>
          </template>
        </el-table-column>

        <el-table-column prop="insertTime" label="发布时间" width="180" align="center" sortable />

        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button type="primary" link :icon="InfoFilled" @click="addOrUpdateHandler(scope.row.id, 'info')">详情</el-button>
            <el-button type="warning" link :icon="Edit" @click="addOrUpdateHandler(scope.row.id)" v-if="isAuth('news','修改')">修改</el-button>
            <el-button type="danger" link :icon="Delete" @click="deleteHandler(scope.row.id)" v-if="isAuth('news','删除')">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页栏 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageIndex"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalPage"
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
          background
        />
      </div>
    </div>

    <!-- 弹窗 -->
    <add-or-update 
      v-if="addOrUpdateVisible" 
      ref="addOrUpdateRef" 
      @refreshDataList="getDataList"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { Search, Plus, Delete, Edit, InfoFilled } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AddOrUpdate from './add-or-update.vue'

const { proxy } = getCurrentInstance()

const searchForm = reactive({
  newsName: '',
  newsTypes: ''
})

const newsTypesOptions = ref([])
const dataList = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const totalPage = ref(0)
const dataListLoading = ref(false)
const dataListSelections = ref([])
const addOrUpdateVisible = ref(false)
const addOrUpdateRef = ref(null)

const search = () => {
  pageIndex.value = 1
  getDataList()
}

const getDataList = async () => {
  dataListLoading.value = true
  try {
    const params = {
      page: pageIndex.value,
      limit: pageSize.value,
      sort: 'id'
    }
    if (searchForm.newsName) params.newsName = '%' + searchForm.newsName + '%'
    if (searchForm.newsTypes) params.newsTypes = searchForm.newsTypes
    
    // 逻辑删除过滤
    params.newsDelete = 1

    const { data: res } = await proxy.$http.get('news/page', { params })
    if (res && res.code === 0) {
      dataList.value = res.data.list
      totalPage.value = res.data.total
    } else {
      dataList.value = []
      totalPage.value = 0
    }
  } catch (err) {
    ElMessage.error('获取数据失败')
  } finally {
    dataListLoading.value = false
  }
}

const getTypes = async () => {
  try {
    const { data: res } = await proxy.$http.get('dictionary/page', {
      params: { dicCode: 'news_types', page: 1, limit: 100 }
    })
    if (res && res.code === 0) {
      newsTypesOptions.value = res.data.list
    }
  } catch (err) {}
}

const selectionChangeHandler = (val) => {
  dataListSelections.value = val
}

const sizeChangeHandle = (val) => {
  pageSize.value = val
  pageIndex.value = 1
  getDataList()
}

const currentChangeHandle = (val) => {
  pageIndex.value = val
  getDataList()
}

const addOrUpdateHandler = (id, type) => {
  addOrUpdateVisible.value = true
  proxy.$nextTick(() => {
    addOrUpdateRef.value.init(id, type)
  })
}

const deleteHandler = (id) => {
  const ids = id ? [id] : dataListSelections.value.map(item => item.id)
  
  ElMessageBox.confirm(`确定进行${id ? '删除' : '批量删除'}操作?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data: res } = await proxy.$http.post('news/delete', ids)
      if (res && res.code === 0) {
        ElMessage.success('操作成功')
        getDataList()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (err) {
      ElMessage.error('系统繁忙')
    }
  })
}

onMounted(() => {
  getTypes()
  getDataList()
})
</script>

<style scoped>
.main-content {
  padding: 0;
}
.search-form {
  background: #fff;
  padding: 24px 24px 0;
  border-radius: 8px;
  margin-bottom: 20px;
}
.table-container {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
:deep(.el-table__header) {
  background-color: #f5f7fa;
}
</style>
