<template>
  <div class="main-content">
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-row :gutter="20">
          <el-form-item label="图书名称">
            <el-input v-model="searchForm.tushuName" placeholder="图书名称" clearable />
          </el-form-item>
          <el-form-item label="图书类型">
            <el-select v-model="searchForm.tushuTypes" placeholder="请选择图书类型" clearable>
              <el-option
                v-for="item in tushuTypesOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="上下架">
            <el-select v-model="searchForm.shangxiaTypes" placeholder="请选择上下架状态" clearable>
              <el-option
                v-for="item in shangxiaTypesOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="getDataList">查询</el-button>
            <el-button type="success" @click="addOrUpdateHandler()">新增</el-button>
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
        <el-table-column prop="tushuName" label="图书名称" align="center" />
        <el-table-column label="图书图片" align="center" width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.tushuPhoto"
              style="width: 50px; height: 50px"
              :src="proxy.$base.url + scope.row.tushuPhoto"
              :preview-src-list="[proxy.$base.url + scope.row.tushuPhoto]"
              preview-teleported
            />
            <span v-else>无</span>
          </template>
        </el-table-column>
        <el-table-column prop="tushuValue" label="图书类型" align="center" />
        <el-table-column prop="tushuZuozhe" label="作者" align="center" />
        <el-table-column prop="tushuChubanshe" label="出版社" align="center" />
        <el-table-column prop="tushuKucunNumber" label="图书库存" align="center" />
        <el-table-column prop="tushuNewMoney" label="价格" align="center" />
        <el-table-column prop="shangxiaValue" label="上下架" align="center" />
        <el-table-column fixed="right" label="操作" width="200" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="addOrUpdateHandler(scope.row.id, 'info')">详情</el-button>
            <el-button link type="primary" @click="addOrUpdateHandler(scope.row.id)">修改</el-button>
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

const tushuTypesOptions = ref([])
const shangxiaTypesOptions = ref([])

const searchForm = reactive({
  tushuName: '',
  tushuTypes: '',
  shangxiaTypes: ''
})

const getOptions = async () => {
    try {
        const { data: res1 } = await proxy.$http.get('dictionary/page', {
            params: { page: 1, limit: 100, dicCode: 'tushu_types' }
        })
        if (res1 && res1.code === 0) tushuTypesOptions.value = res1.data.list

        const { data: res2 } = await proxy.$http.get('dictionary/page', {
            params: { page: 1, limit: 100, dicCode: 'shangxia_types' }
        })
        if (res2 && res2.code === 0) shangxiaTypesOptions.value = res2.data.list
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
      tushuName: searchForm.tushuName || undefined,
      tushuTypes: searchForm.tushuTypes || undefined,
      shangxiaTypes: searchForm.shangxiaTypes || undefined,
      tushuDelete: 1
    }
    const { data: res } = await proxy.$http.get('tushu/page', { params })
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

const closeAddOrUpdate = () => {
  showFlag.value = true
  addOrUpdateFlag.value = false
}

const deleteHandler = (id) => {
  const ids = id ? [id] : dataListSelections.value.map(item => item.id)
  ElMessageBox.confirm(`确定进行[${id ? '删除' : '批量删除'}]操作?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { data: res } = await proxy.$http.post('tushu/delete', ids)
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
