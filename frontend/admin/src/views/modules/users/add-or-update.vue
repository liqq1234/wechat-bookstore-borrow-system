<template>
  <el-dialog
    v-model="visible"
    :title="!id ? '新增' : '修改'"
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
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="ruleForm.username" placeholder="用户名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="密码" prop="password">
            <el-input v-model="ruleForm.password" placeholder="密码" type="password" show-password />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="角色" prop="role">
            <el-input v-model="ruleForm.role" placeholder="角色" disabled />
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

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const ruleFormRef = ref(null)

const ruleForm = reactive({
  id: null,
  username: '',
  password: '',
  role: '管理员'
})

const rules = {
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }]
}

const init = (targetId) => {
  id.value = targetId
  visible.value = true
  
  Object.assign(ruleForm, {
    id: null,
    username: '',
    password: '',
    role: '管理员'
  })

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`users/info/${id.value}`)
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
        const url = `users/${!id.value ? 'save' : 'update'}`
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
