<template>
  <div class="page-container">
    <div class="glass-card update-password-box">
      <h3 class="title">修改密码</h3>
      <el-form
        ref="ruleFormRef"
        :model="ruleForm"
        :rules="rules"
        label-width="100px"
        class="password-form"
      >
        <el-form-item label="原密码" prop="password">
          <el-input v-model="ruleForm.password" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newpassword">
          <el-input v-model="ruleForm.newpassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="repassword">
          <el-input v-model="ruleForm.repassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">确 定</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import storage from '../utils/storage'

const { proxy } = getCurrentInstance()
const ruleFormRef = ref(null)
const loading = ref(false)
const user = ref({})

const ruleForm = reactive({
  password: '',
  newpassword: '',
  repassword: ''
})

const rules = {
  password: [{ required: true, message: '原密码不能为空', trigger: 'blur' }],
  newpassword: [{ required: true, message: '新密码不能为空', trigger: 'blur' }],
  repassword: [{ required: true, message: '确认密码不能为空', trigger: 'blur' }]
}

const getSession = async () => {
  try {
    const table = storage.get('sessionTable')
    const { data: res } = await proxy.$http.get(`${table}/session`)
    if (res && res.code === 0) {
      user.value = res.data
    }
  } catch (err) {}
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      const oldPwd = user.value.mima || user.value.password
      if (ruleForm.password !== oldPwd) {
        return ElMessage.error('原密码错误')
      }
      if (ruleForm.newpassword !== ruleForm.repassword) {
        return ElMessage.error('两次输入的密码不一致')
      }

      loading.value = true
      try {
        const table = storage.get('sessionTable')
        const updateData = { ...user.value }
        updateData.password = ruleForm.newpassword
        updateData.mima = ruleForm.newpassword
        
        const { data: res } = await proxy.$http.post(`${table}/update`, updateData)
        if (res && res.code === 0) {
          ElMessage.success('修改密码成功，下次登录生效')
          ruleFormRef.value.resetFields()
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

onMounted(() => {
  getSession()
})
</script>

<style scoped>
.page-container {
  display: flex;
  justify-content: center;
  padding-top: 50px;
}
.update-password-box {
  width: 500px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
}
.title {
  margin-bottom: 30px;
  text-align: center;
  color: #333;
}
.password-form {
  max-width: 400px;
  margin: 0 auto;
}
</style>
