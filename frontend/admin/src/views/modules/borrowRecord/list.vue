<template>
  <div class="main-content">
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-row :gutter="20">
          <el-form-item label="借阅编号">
            <el-input v-model="searchForm.borrowRecordUuidNumber" placeholder="借阅记录编号" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.borrowStatusTypes" placeholder="请选择状态" clearable>
              <el-option
                v-for="item in borrowStatusOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getDataList">查询</el-button>
            <el-button type="success" @click="addOrUpdateHandler()">新增</el-button>
          </el-form-item>
        </el-row>
      </el-form>

      <el-table
        v-loading="dataListLoading"
        :data="dataList"
        border
        style="width: 100%"
        @selection-change="selectionChangeHandler"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="索引" width="70" align="center" />
        <el-table-column prop="borrowRecordUuidNumber" label="借阅记录编号" align="center" />
        <el-table-column prop="tushuName" label="图书名称" align="center" />
        <el-table-column prop="yonghuName" label="用户姓名" align="center" />
        <el-table-column prop="borrowTime" label="借阅时间" align="center" />
        <el-table-column prop="dueTime" label="应还时间" align="center" />
        <el-table-column prop="returnTime" label="实际归还时间" align="center">
          <template #default="scope">
            {{ scope.row.returnTime || '未归还' }}
          </template>
        </el-table-column>
        <el-table-column prop="borrowStatusValue" label="借阅状态" align="center" />
        <el-table-column fixed="right" label="操作" width="200" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="addOrUpdateHandler(scope.row.id, 'info')">详情</el-button>
            <el-button
              v-if="scope.row.borrowStatusTypes == 1"
              link
              type="success"
              @click="returnBookHandler(scope.row.id)"
            >归还</el-button>
            <el-button link type="danger" @click="deleteHandler(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pageIndex"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalPage"
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
        />
      </div>
    </div>

    <add-or-update
      v-if="addOrUpdateFlag"
      ref="addOrUpdateRef"
      @refreshDataList="getDataList"
      @close="closeAddOrUpdate"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AddOrUpdate from './add-or-update.vue'

const { proxy } = getCurrentInstance()

const showFlag = ref(true)
const addOrUpdateFlag = ref(false)
const addOrUpdateRef = ref(null)

const dataList = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const totalPage = ref(0)
const dataListLoading = ref(false)
const dataListSelections = ref([])

const borrowStatusOptions = ref([])

const searchForm = reactive({
  borrowRecordUuidNumber: '',
  borrowStatusTypes: ''
})

const getOptions = async () => {
    try {
        const { data: res } = await proxy.$http.get('dictionary/page', {
            params: { page: 1, limit: 100, dicCode: 'borrow_status_types' }
        })
        if (res && res.code === 0) borrowStatusOptions.value = res.data.list
    } catch (err) {
        console.error(err)
    }
}

const getDataList = async () => {
  dataListLoading.value = true
  try {
    const params = {
      page: pageIndex.value,
      limit: pageSize.value,
      orderBy: 'id',
      borrowRecordUuidNumber: searchForm.borrowRecordUuidNumber || undefined,
      borrowStatusTypes: searchForm.borrowStatusTypes || undefined
    }
    const { data: res } = await proxy.$http.get('borrowRecord/page', { params })
    if (res && res.code === 0) {
      dataList.value = res.data.list
      totalPage.value = res.data.total
    } else {
      dataList.value = []
      totalPage.value = 0
    }
  } catch (err) {
    ElMessage.error('查询失败')
  } finally {
    dataListLoading.value = false
  }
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

const selectionChangeHandler = (val) => {
  dataListSelections.value = val
}

const addOrUpdateHandler = (id, type) => {
  showFlag.value = false
  addOrUpdateFlag.value = true
  proxy.$nextTick(() => {
    addOrUpdateRef.value.init(id, type)
  })
}

const returnBookHandler = (id) => {
  ElMessageBox.confirm('确定归还该图书?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data: res } = await proxy.$http.post('borrowRecord/return', { id })
      if (res && res.code === 0) {
        ElMessage.success('归还成功')
        getDataList()
      } else {
        ElMessage.error(res.msg || '归还失败')
      }
    } catch (err) {
      ElMessage.error('系统繁忙')
    }
  })
}

const closeAddOrUpdate = () => {
  showFlag.value = true
  addOrUpdateFlag.value = false
}

const deleteHandler = (id) => {
  const ids = id ? [id] : dataListSelections.value.map(item => item.id)
  ElMessageBox.confirm(`确定进行删除操作?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data: res } = await proxy.$http.post('borrowRecord/delete', ids)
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
  getOptions()
  getDataList()
})
</script>

<style scoped>
.main-content {
  padding: 20px;
}
.form-content {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05);
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
