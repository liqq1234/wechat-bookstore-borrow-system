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
          <el-form-item label="账户" prop="username">
            <el-input v-model="ruleForm.username" placeholder="账户" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="用户姓名" prop="yonghuName">
            <el-input v-model="ruleForm.yonghuName" placeholder="用户姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="头像" prop="yonghuPhoto">
            <file-upload
              tip="点击上传头像"
              action="file/upload"
              :limit="1"
              :multiple="false"
              :fileUrls="ruleForm.yonghuPhoto"
              @change="yonghuPhotoUploadChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="sexTypes">
            <el-select v-model="ruleForm.sexTypes" placeholder="请选择性别" style="width: 100%">
              <el-option
                v-for="item in sexOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系方式" prop="yonghuPhone">
            <el-input v-model="ruleForm.yonghuPhone" placeholder="联系方式" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="邮箱" prop="yonghuEmail">
            <el-input v-model="ruleForm.yonghuEmail" placeholder="邮箱" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="余额" prop="newMoney">
            <el-input-number v-model="ruleForm.newMoney" :precision="2" :step="0.1" style="width: 100%" />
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
import FileUpload from '@/components/common/FileUpload.vue'
import { isEmail, isMobile } from '@/utils/validate'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const type = ref('')
const ruleFormRef = ref(null)

const sexOptions = ref([])

const ruleForm = reactive({
  id: null,
  username: '',
  yonghuName: '',
  yonghuPhoto: '',
  sexTypes: '',
  yonghuPhone: '',
  yonghuEmail: '',
  newMoney: 0
})

const validateMobile = (rule, value, callback) => {
  if (!value) {
    callback()
  } else if (!isMobile(value)) {
    callback(new Error('手机号码格式不正确'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback()
  } else if (!isEmail(value)) {
    callback(new Error('邮箱格式不正确'))
  } else {
    callback()
  }
}

const rules = {
  username: [{ required: true, message: '账户不能为空', trigger: 'blur' }],
  yonghuName: [{ required: true, message: '用户姓名不能为空', trigger: 'blur' }],
  yonghuPhone: [{ validator: validateMobile, trigger: 'blur' }],
  yonghuEmail: [{ validator: validateEmail, trigger: 'blur' }]
}

const getOptions = async () => {
  try {
    const { data: res } = await proxy.$http.get('dictionary/page', {
      params: { page: 1, limit: 100, dicCode: 'sex_types' }
    })
    if (res && res.code === 0) {
      sexOptions.value = res.data.list
    }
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
    username: '',
    yonghuName: '',
    yonghuPhoto: '',
    sexTypes: '',
    yonghuPhone: '',
    yonghuEmail: '',
    newMoney: 0
  })

  getOptions()

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`yonghu/info/${id.value}`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
}

const yonghuPhotoUploadChange = (fileUrl) => {
  ruleForm.yonghuPhoto = fileUrl
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const url = `yonghu/${!ruleForm.id ? 'save' : 'update'}`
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
