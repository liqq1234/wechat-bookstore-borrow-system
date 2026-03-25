<template>
  <el-dialog
    v-model="visible"
    :title="type === 'info' ? '详情' : id ? '修改' : '新增'"
    width="60%"
    destroy-on-close
    append-to-body
  >
    <el-form
      ref="ruleFormRef"
      :model="ruleForm"
      :rules="rules"
      label-width="100px"
      :disabled="type === 'info'"
    >
      <el-row>
        <el-col :span="24">
          <el-form-item label="公告标题" prop="newsName">
            <el-input v-model="ruleForm.newsName" placeholder="公告标题" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="公告类型" prop="newsTypes">
            <el-select v-model="ruleForm.newsTypes" placeholder="请选择公告类型" style="width: 100%">
              <el-option
                v-for="item in newsTypesOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="公告图片" prop="newsPhoto">
            <file-upload
              :fileUrls="ruleForm.newsPhoto"
              @change="handlePhotoChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="公告内容" prop="newsContent">
            <!-- 临时使用 textarea 替代富文本编辑器 -->
            <el-input
              v-model="ruleForm.newsContent"
              type="textarea"
              :rows="8"
              placeholder="公告内容"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button v-if="type !== 'info'" type="primary" @click="onSubmit" :loading="loading">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import FileUpload from '../../../components/common/FileUpload.vue'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const type = ref('')
const ruleFormRef = ref(null)

const ruleForm = reactive({
  id: null,
  newsName: '',
  newsTypes: '',
  newsPhoto: '',
  newsContent: ''
})

const newsTypesOptions = ref([])

const rules = {
  newsName: [{ required: true, message: '公告标题不能为空', trigger: 'blur' }],
  newsTypes: [{ required: true, message: '公告类型不能为空', trigger: 'change' }],
  newsPhoto: [{ required: true, message: '公告图片不能为空', trigger: 'change' }],
  newsContent: [{ required: true, message: '公告内容不能为空', trigger: 'blur' }]
}

const init = (targetId, targetType) => {
  id.value = targetId
  type.value = targetType
  visible.value = true
  
  // 重置表单
  Object.assign(ruleForm, {
    id: null,
    newsName: '',
    newsTypes: '',
    newsPhoto: '',
    newsContent: ''
  })

  getTypes()

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`news/info/${id.value}`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
}

const getTypes = async () => {
  try {
    const { data: res } = await proxy.$http.get('dictionary/page', {
      params: { dicCode: 'news_types', page: 1, limit: 100 }
    })
    if (res && res.code === 0) {
      newsTypesOptions.value = res.data.list
    }
  } catch (err) {}
}

const handlePhotoChange = (url) => {
  ruleForm.newsPhoto = url
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const url = `news/${!ruleForm.id ? 'save' : 'update'}`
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
