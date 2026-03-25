<template>
  <el-dialog
    v-model="visible"
    :title="!ruleForm.id ? '新增' : '修改'"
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
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="配置参数名称" prop="name">
            <el-input v-model="ruleForm.name" placeholder="配置参数名称" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="配置参数值" prop="value">
            <file-upload
              tip="点击上传图片"
              action="file/upload"
              :limit="1"
              :multiple="false"
              :fileUrls="ruleForm.value"
              @change="valueUploadChange"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="onSubmit">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import FileUpload from '@/components/common/FileUpload.vue'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const ruleFormRef = ref(null)

const ruleForm = reactive({
  id: null,
  name: '',
  value: ''
})

const rules = {
  name: [{ required: true, message: '配置参数名称不能为空', trigger: 'blur' }],
  value: [{ required: true, message: '配置参数值不能为空', trigger: 'blur' }]
}

const init = (id) => {
  visible.value = true
  loading.value = false
  
  Object.assign(ruleForm, {
    id: null,
    name: '',
    value: ''
  })

  if (id) {
    getInfo(id)
  }
}

const getInfo = async (id) => {
  try {
    const { data: res } = await proxy.$http.get(`config/info/${id}`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
}

const valueUploadChange = (fileUrl) => {
  ruleForm.value = fileUrl
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const url = `config/${!ruleForm.id ? 'save' : 'update'}`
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
