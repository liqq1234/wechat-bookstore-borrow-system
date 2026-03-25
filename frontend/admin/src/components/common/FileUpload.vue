<template>
  <div class="file-upload-container">
    <el-upload
      ref="uploadRef"
      :action="uploadUrl"
      list-type="picture-card"
      :multiple="multiple"
      :limit="limit"
      :headers="headers"
      :file-list="fileList"
      :on-exceed="handleExceed"
      :on-preview="handlePreview"
      :on-remove="handleRemove"
      :on-success="handleSuccess"
      :on-error="handleError"
    >
      <el-icon><Plus /></el-icon>
      <template #tip>
        <div class="el-upload__tip" v-if="tip">{{ tip }}</div>
      </template>
    </el-upload>
    
    <el-dialog v-model="dialogVisible" append-to-body>
      <img w-full :src="dialogImageUrl" alt="Preview Image" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import storage from '../../utils/storage'
import base from '../../utils/base'

const props = defineProps({
  tip: String,
  action: {
    type: String,
    default: 'file/upload'
  },
  limit: {
    type: Number,
    default: 1
  },
  multiple: {
    type: Boolean,
    default: false
  },
  fileUrls: String
})

const emit = defineEmits(['change'])

const uploadRef = ref(null)
const dialogVisible = ref(false)
const dialogImageUrl = ref('')
const fileList = ref([])

const headers = computed(() => ({
  Token: storage.get('Token')
}))

const uploadUrl = computed(() => {
  return `${import.meta.env.VITE_APP_BASE_API || '/' + base.getProjectName().projectName + '/'}${props.action}`
})

const init = () => {
  if (props.fileUrls) {
    const urls = props.fileUrls.split(',')
    fileList.value = urls.map((url, index) => ({
      name: index,
      url: url
    }))
  } else {
    fileList.value = []
  }
}

const handleSuccess = (res, file, files) => {
  if (res && res.code === 0) {
    const newUrl = base.get().url + 'upload/' + res.file
    // 更新 fileList 中的 url
    const targetFile = files.find(f => f.uid === file.uid)
    if (targetFile) targetFile.url = newUrl
    
    const urlString = files.map(f => f.url).join(',')
    emit('change', urlString)
  } else {
    ElMessage.error(res.msg || '上传失败')
  }
}

const handleError = () => {
  ElMessage.error('文件上传失败')
}

const handleRemove = (file, files) => {
  const urlString = files.map(f => f.url).join(',')
  emit('change', urlString)
}

const handlePreview = (file) => {
  dialogImageUrl.value = file.url
  dialogVisible.value = true
}

const handleExceed = () => {
  ElMessage.warning(`最多上传${props.limit}个文件`)
}

watch(() => props.fileUrls, () => {
  init()
}, { immediate: true })

onMounted(() => {
  init()
})
</script>

<style scoped>
.file-upload-container :deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
  line-height: 110px;
}
.file-upload-container :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}
</style>
