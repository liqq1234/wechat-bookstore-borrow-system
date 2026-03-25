<template>
  <el-dialog
    v-model="visible"
    title="回复留言"
    width="40%"
    destroy-on-close
    append-to-body
    @close="$emit('close')"
  >
    <el-form
      ref="ruleFormRef"
      :model="ruleForm"
      :rules="rules"
      label-width="100px"
    >
      <el-form-item label="留言内容">
        <el-input v-model="ruleForm.tushuLiuyanText" type="textarea" readonly :rows="4" />
      </el-form-item>
      <el-form-item label="回复内容" prop="replyText">
        <el-input v-model="ruleForm.replyText" type="textarea" placeholder="请输入回复内容" :rows="4" />
      </el-form-item>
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

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const ruleFormRef = ref(null)

const ruleForm = reactive({
  id: null,
  tushuLiuyanText: '',
  replyText: ''
})

const rules = {
  replyText: [{ required: true, message: '回复内容不能为空', trigger: 'blur' }]
}

const init = (targetId) => {
  id.value = targetId
  visible.value = true
  
  Object.assign(ruleForm, {
    id: null,
    tushuLiuyanText: '',
    replyText: ''
  })

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`tushuLiuyan/info/${id.value}`)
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
        const { data: res } = await proxy.$http.post('tushuLiuyan/update', ruleForm)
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
