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
      label-width="100px"
      :disabled="type === 'info'"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="字段" prop="dicCode">
            <el-input v-model="ruleForm.dicCode" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="字段名" prop="dicName">
            <el-input v-model="ruleForm.dicName" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="编码" prop="codeIndex">
            <el-input v-model.number="ruleForm.codeIndex" placeholder="请输入编码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="编码名字" prop="indexName">
            <el-input v-model="ruleForm.indexName" placeholder="请输入编码名字" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="beizhu">
            <el-input v-model="ruleForm.beizhu" type="textarea" :rows="3" placeholder="请输入备注" />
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

const ruleForm = reactive({
  id: null,
  dicCode: '',
  dicName: '',
  codeIndex: '',
  indexName: '',
  superId: -1,
  beizhu: ''
})

const rules = {
  codeIndex: [
    { required: true, message: '编码不能为空', trigger: 'blur' },
    { type: 'number', message: '只能是数字', trigger: 'blur' }
  ],
  indexName: [{ required: true, message: '编码名字不能为空', trigger: 'blur' }]
}

const init = (targetId, targetType, dicCode, dicName) => {
  id.value = targetId
  type.value = targetType
  visible.value = true
  
  // 重置表单
  Object.assign(ruleForm, {
    id: null,
    dicCode: dicCode,
    dicName: dicName,
    codeIndex: '',
    indexName: '',
    superId: -1,
    beizhu: ''
  })

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`dictionary/info/${id.value}`)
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
        const url = `dictionary/${!ruleForm.id ? 'save' : 'update'}`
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
