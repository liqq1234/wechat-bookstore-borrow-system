<template>
  <el-dialog
    v-model="visible"
    :title="type === 'info' ? '详情' : id ? '修改' : '新增'"
    width="60%"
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
          <el-form-item label="图书名称" prop="tushuName">
            <el-input v-model="ruleForm.tushuName" placeholder="图书名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="ISBN码" prop="isbn">
            <el-input v-model="ruleForm.isbn" placeholder="ISBN码" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="图书类型" prop="tushuTypes">
            <el-select v-model="ruleForm.tushuTypes" placeholder="请选择类型" style="width: 100%">
              <el-option
                v-for="item in tushuTypesOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="作者" prop="tushuZuozhe">
            <el-input v-model="ruleForm.tushuZuozhe" placeholder="作者" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出版社" prop="tushuChubanshe">
            <el-input v-model="ruleForm.tushuChubanshe" placeholder="出版社" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="价格" prop="tushuNewMoney">
            <el-input-number v-model="ruleForm.tushuNewMoney" :precision="2" :step="0.1" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库存" prop="tushuKucunNumber">
            <el-input-number v-model="ruleForm.tushuKucunNumber" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="上下架" prop="shangxiaTypes">
            <el-select v-model="ruleForm.shangxiaTypes" placeholder="请选择状态" style="width: 100%">
              <el-option
                v-for="item in shangxiaTypesOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="图书图片" prop="tushuPhoto">
            <file-upload
              tip="点击上传图片"
              action="file/upload"
              :limit="1"
              :multiple="false"
              :fileUrls="ruleForm.tushuPhoto"
              @change="tushuPhotoUploadChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="图书下载" prop="tushuFile">
            <file-upload
              tip="点击上传文件"
              action="file/upload"
              :limit="1"
              :multiple="false"
              :fileUrls="ruleForm.tushuFile"
              @change="tushuFileUploadChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="图书简介" prop="tushuContent">
            <el-input
              v-model="ruleForm.tushuContent"
              type="textarea"
              :rows="5"
              placeholder="图书简介"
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
import FileUpload from '@/components/common/FileUpload.vue'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const type = ref('')
const ruleFormRef = ref(null)

const tushuTypesOptions = ref([])
const shangxiaTypesOptions = ref([])

const ruleForm = reactive({
  id: null,
  tushuName: '',
  isbn: '',
  tushuPhoto: '',
  tushuZuozhe: '',
  tushuChubanshe: '',
  tushuFile: '',
  tushuTypes: '',
  tushuKucunNumber: 0,
  tushuNewMoney: 0,
  shangxiaTypes: 1,
  tushuContent: '',
  tushuDelete: 1
})

const rules = {
  tushuName: [{ required: true, message: '图书名称不能为空', trigger: 'blur' }],
  tushuTypes: [{ required: true, message: '类型不能为空', trigger: 'change' }]
}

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

const init = (targetId, targetType) => {
  id.value = targetId
  type.value = targetType
  visible.value = true
  
  Object.assign(ruleForm, {
    id: null,
    tushuName: '',
    isbn: '',
    tushuPhoto: '',
    tushuZuozhe: '',
    tushuChubanshe: '',
    tushuFile: '',
    tushuTypes: '',
    tushuKucunNumber: 0,
    tushuNewMoney: 0,
    shangxiaTypes: 1,
    tushuContent: '',
    tushuDelete: 1
  })

  getOptions()

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`tushu/info/${id.value}`)
    if (res && res.code === 0) {
      Object.assign(ruleForm, res.data)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
}

const tushuPhotoUploadChange = (fileUrl) => {
  ruleForm.tushuPhoto = fileUrl
}

const tushuFileUploadChange = (fileUrl) => {
  ruleForm.tushuFile = fileUrl
}

const onSubmit = () => {
  ruleFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const url = `tushu/${!ruleForm.id ? 'save' : 'update'}`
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
