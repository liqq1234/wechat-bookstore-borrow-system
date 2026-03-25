<template>
  <div class="main-content">
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-row :gutter="20">
          <el-form-item label="充值编号">
            <el-input v-model="searchForm.rechargeRecordUuidNumber" placeholder="充值编号" clearable />
          </el-form-item>
          <el-form-item label="用户姓名">
            <el-input v-model="searchForm.yonghuName" placeholder="用户姓名" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getDataList">查询</el-button>
            <el-button
              type="danger"
              :disabled="dataListSelections.length <= 0"
              @click="deleteHandler()"
            >批量删除</el-button>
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
        <el-table-column prop="rechargeRecordUuidNumber" label="充值编号" align="center" />
        <el-table-column prop="yonghuName" label="用户姓名" align="center" />
        <el-table-column label="用户头像" align="center" width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.yonghuPhoto"
              style="width: 50px; height: 50px"
              :src="proxy.$base.url + scope.row.yonghuPhoto"
              :preview-src-list="[proxy.$base.url + scope.row.yonghuPhoto]"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="rechargeMoney" label="充值金额" align="center" />
        <el-table-column prop="insertTime" label="充值时间" align="center" />
        <el-table-column fixed="right" label="操作" width="150" align="center">
          <template #default="scope">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const { proxy } = getCurrentInstance()

const showFlag = ref(true)
const dataList = ref([])
const pageIndex = ref(1)
const pageSize = ref(10)
const totalPage = ref(0)
const dataListLoading = ref(false)
const dataListSelections = ref([])

const searchForm = reactive({
  rechargeRecordUuidNumber: '',
  yonghuName: ''
})

const getDataList = async () => {
  dataListLoading.value = true
  try {
    const params = {
      page: pageIndex.value,
      limit: pageSize.value,
      orderBy: 'id',
      rechargeRecordUuidNumber: searchForm.rechargeRecordUuidNumber || undefined,
      yonghuName: searchForm.yonghuName || undefined
    }
    const { data: res } = await proxy.$http.get('rechargeRecord/page', { params })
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

const deleteHandler = (id) => {
  const ids = id ? [id] : dataListSelections.value.map(item => item.id)
  ElMessageBox.confirm(`确定进行删除操作?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data: res } = await proxy.$http.post('rechargeRecord/delete', ids)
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
