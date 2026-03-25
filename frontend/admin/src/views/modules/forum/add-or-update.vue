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
        <el-col :span="24">
          <el-form-item label="帖子标题" prop="forumName">
            <el-input v-model="ruleForm.forumName" placeholder="帖子标题" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="类型" prop="forumStateTypes">
            <el-select v-model="ruleForm.forumStateTypes" placeholder="请选择类型" style="width: 100%">
              <el-option
                v-for="item in forumStateOptions"
                :key="item.codeIndex"
                :label="item.indexName"
                :value="item.codeIndex"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="发布内容" prop="forumContent">
            <el-input
              v-model="ruleForm.forumContent"
              type="textarea"
              :rows="10"
              placeholder="发布内容"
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
import { ref, reactive, getCurrentInstance, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const { proxy } = getCurrentInstance()
const emit = defineEmits(['refreshDataList', 'close'])

const visible = ref(false)
const loading = ref(false)
const id = ref('')
const type = ref('')
const ruleFormRef = ref(null)

const forumStateOptions = ref([])

const ruleForm = reactive({
  id: null,
  forumName: '',
  forumContent: '',
  forumStateTypes: 1, // 默认发帖
  superIds: 0 // 主贴
})

const rules = {
  forumName: [{ required: true, message: '帖子标题不能为空', trigger: 'blur' }],
  forumContent: [{ required: true, message: '内容不能为空', trigger: 'blur' }],
  forumStateTypes: [{ required: true, message: '类型不能为空', trigger: 'change' }]
}

const getOptions = async () => {
    try {
        const { data: res } = await proxy.$http.get('dictionary/page', {
            params: { page: 1, limit: 100, dicCode: 'forum_state_types' }
        })
        if (res && res.code === 0) {
            forumStateOptions.value = res.data.list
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
    forumName: '',
    forumContent: '',
    forumStateTypes: 1,
    superIds: 0
  })

  getOptions()

  if (id.value) {
    getInfo()
  }
}

const getInfo = async () => {
  try {
    const { data: res } = await proxy.$http.get(`forum/info/${id.value}`)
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
        const url = `forum/${!ruleForm.id ? 'save' : 'update'}`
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
