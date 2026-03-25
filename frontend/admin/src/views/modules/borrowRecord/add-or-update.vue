<template>
  <el-dialog
    v-model="visible"
    :title="type === 'info' ? '详情' : id ? '修改' : '新增'"
    width="50%"
    destroy-on-close
    append-to-body
    @close="$emit('close')"
  >
    <el-form
      ref="ruleFormRef"
      :model="ruleForm"
      :rules="rules"
      label-width="120px"
      :disabled="type === 'info'"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="图书" prop="tushuId">
            <el-select v-model="ruleForm.tushuId" placeholder="请选择图书" style="width: 100%">
              <el-option
                v-for="item in tushuOptions"
                :key="item.id"
                :label="item.tushuName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用户" prop="yonghuId">
            <el-select v-model="ruleForm.yonghuId" placeholder="请选择用户" style="width: 100%">
              <el-option
                v-for="item in yonghuOptions"
                :key="item.id"
                :label="item.yonghuName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="借阅时间" prop="borrowTime">
            <el-date-picker
              v-model="ruleForm.borrowTime"
              type="datetime"
              placeholder="借阅时间"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="应还时间" prop="dueTime">
            <el-date-picker
              v-model="ruleForm.dueTime"
              type="datetime"
              placeholder="应还时间"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button v-if="type !== 'info'" type="primary" :loading="loading" @click="onSubmit">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const type = ref('')
const ruleFormRef = ref(null)

const tushuOptions = ref([])
const yonghuOptions = ref([])

const ruleForm = reactive({
  id: null,
  borrowRecordUuidNumber: '',
  tushuId: '',
  yonghuId: '',
  borrowTime: '',
  dueTime: '',
  borrowStatusTypes: 1
})

const rules = {
  tushuId: [{ required: true, message: '请选择图书', trigger: 'change' }],
  yonghuId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  borrowTime: [{ required: true, message: '请选择借阅时间', trigger: 'change' }],
  dueTime: [{ required: true, message: '请选择应还时间', trigger: 'change' }]
}

const getOptions = async () => {
    try {
        const { data: res1 } = await proxy.$http.get('tushu/page', {
            params: { page: 1, limit: 1000 }
        })
        if (res1 && res1.code === 0) tushuOptions.value = res1.data.list

        const { data: res2 } = await proxy.$http.get('yonghu/page', {
            params: { page: 1, limit: 1000 }
        })
        if (res2 && res2.code === 0) yonghuOptions.value = res2.data.list
    } catch (err) {
        console.error(err)
    }
}

const init = (targetId, targetType) => {
  id.value = targetId
  type.value = targetType
  visible.value = true
  
  Object.assign(ruleForm, {
    id: null,
    borrowRecordUuidNumber: '',
    tushuId: '',
    yonghuId: '',
    borrowTime: '',
    dueTime: '',
    borrowStatusTypes: 1
  })

  getOptions()

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`borrowRecord/info/${id.value}`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const url = `borrowRecord/${!ruleForm.id ? 'save' : 'update'}`
        const { data: res } = await proxy.$http.post(url, ruleForm)
        if (res && res.code === 0) {
          ElMessage.success('操作成功')
          visible.value = false
          emit('refreshDataList')
        } else {
          ElMessage.error(res.msg || '操作失败')
        }
      } catch (err) {
        ElMessage.error('系统繁忙')
      } finally {
        loading.value = false
      }
    }
  })
}

defineExpose({ init })
</script>
