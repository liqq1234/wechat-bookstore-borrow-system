<template>
  <div class="page-container">
    <div class="glass-card center-box">
      <h3 class="title">个人信息</h3>
      <el-form
        ref="ruleFormRef"
        :model="ruleForm"
        label-width="100px"
        class="center-form"
      >
        <el-row :gutter="20">
          <!-- 用户特定字段 -->
          <template v-if="flag === 'yonghu'">
            <el-col :span="12">
              <el-form-item label="用户姓名" prop="yonghuName">
                <el-input v-model="ruleForm.yonghuName" placeholder="用户姓名" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系方式" prop="yonghuPhone">
                <el-input v-model="ruleForm.yonghuPhone" placeholder="联系方式" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邮箱" prop="yonghuEmail">
                <el-input v-model="ruleForm.yonghuEmail" placeholder="邮箱" clearable />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="余额" prop="newMoney">
                <el-input v-model="ruleForm.newMoney" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="头像" prop="yonghuPhoto">
                <file-upload :fileUrls="ruleForm.yonghuPhoto" @change="(url) => ruleForm.yonghuPhoto = url" />
              </el-form-item>
            </el-col>
          </template>

          <!-- 管理员特定字段 -->
          <template v-if="flag === 'users'">
            <el-col :span="12">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="ruleForm.username" placeholder="用户名" />
              </el-form-item>
            </el-col>
          </template>

          <!-- 通用字段 -->
          <el-col :span="12" v-if="flag !== 'users'">
            <el-form-item label="性别" prop="sexTypes">
              <el-select v-model="ruleForm.sexTypes" placeholder="请选择性别" style="width: 100%">
                <el-option
                  v-for="item in sexTypesOptions"
                  :key="item.codeIndex"
                  :label="item.indexName"
                  :value="item.codeIndex"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" :loading="loading" @click="onUpdateHandler">更 新</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import storage from '../utils/storage'
import FileUpload from '../components/common/FileUpload.vue'
import { isEmail, isMobile } from '../utils/validate'

const { proxy } = getCurrentInstance()
const ruleFormRef = ref(null)
const loading = ref(false)
const flag = ref(storage.get('sessionTable'))
const sexTypesOptions = ref([])

const ruleForm = reactive({
  id: null,
  username: '',
  yonghuName: '',
  yonghuPhone: '',
  yonghuEmail: '',
  yonghuPhoto: '',
  newMoney: '',
  sexTypes: ''
})

const getSession = async () => {
  try {
    const { data: res } = await proxy.$http.get(`${flag.value}/session`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {}
}

const getSexTypes = async () => {
  if (flag.value === 'users') return
  try {
    const { data: res } = await proxy.$http.get('dictionary/page', {
      params: { dicCode: 'sex_types', page: 1, limit: 100 }
    })
    if (res && res.code === 0) {
      sexTypesOptions.value = res.data.list
    }
  } catch (err) {}
}

const onUpdateHandler = async () => {
  // 简易校验
  if (flag.value === 'yonghu') {
    if (!ruleForm.yonghuName) return ElMessage.error('用户姓名不能为空')
    if (ruleForm.yonghuPhone && !isMobile(ruleForm.yonghuPhone)) return ElMessage.error('手机号格式不正确')
    if (ruleForm.yonghuEmail && !isEmail(ruleForm.yonghuEmail)) return ElMessage.error('邮箱格式不正确')
  }
  if (flag.value === 'users') {
    if (!ruleForm.username) return ElMessage.error('用户名不能为空')
  }

  loading.value = true
  try {
    const { data: res } = await proxy.$http.post(`${flag.value}/update`, ruleForm)
    if (res && res.code === 0) {
      ElMessage.success('修改个人信息成功')
      getSession()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (err) {
    ElMessage.error('系统繁忙')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  getSexTypes()
  getSession()
})
</script>

<style scoped>
.page-container {
  display: flex;
  justify-content: center;
  padding: 24px;
}
.center-box {
  width: 100%;
  max-width: 800px;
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
.center-form {
  margin: 0 auto;
}
</style>
