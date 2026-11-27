<template>
  <div class="uploader" v-loading="uploading">
    <div v-if="multiple" class="multi-grid">
      <div v-for="(url, index) in urls" :key="url + index" class="multi-item">
        <img :src="url" alt="预览" class="image" />
        <el-button class="remove" link type="danger" size="small" @click.stop="removeAt(index)">
          移除
        </el-button>
      </div>
      <el-upload
        class="uploader-trigger"
        :auto-upload="false"
        :show-file-list="false"
        :accept="accept"
        :multiple="true"
        :on-change="handleChange"
      >
        <div class="placeholder small">
          <el-icon :size="20"><Plus /></el-icon>
          <span>添加图片</span>
        </div>
      </el-upload>
    </div>

    <el-upload
      v-else
      class="uploader-trigger"
      :auto-upload="false"
      :show-file-list="false"
      :accept="accept"
      :on-change="handleChange"
    >
      <div v-if="urls.length" class="preview">
        <video v-if="isVideo" :src="urls[0]" class="video" controls />
        <img v-else :src="urls[0]" class="image" alt="预览" />
      </div>
      <div v-else class="placeholder">
        <el-icon :size="24"><Plus /></el-icon>
        <span>{{ isVideo ? '选择视频' : '选择图片' }}</span>
      </div>
    </el-upload>

    <div class="footer">
      <span class="hint">{{ tip || defaultTip }}</span>
      <el-button v-if="!multiple && urls.length" link type="danger" size="small" @click.stop="removeAt(0)">
        移除
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  deleteUpload,
  parseUploadUrl,
  uploadAvatar,
  uploadImage,
  uploadVideo
} from '@/api/upload'

const props = defineProps({
  modelValue: { type: [String, Array], default: '' },
  type: { type: String, default: 'image' }, // image | video | avatar
  auth: { type: String, default: 'teacher' }, // teacher | student
  multiple: { type: Boolean, default: false },
  tip: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue'])
const uploading = ref(false)
// 当前组件会话内新上传的文件；移除/替换时尝试删除，已保存的文件由后端引用检查兜底
const sessionUploads = new Set()

const isVideo = computed(() => props.type === 'video')
const accept = computed(() => {
  if (isVideo.value) return '.mp4,.webm,.mov,.avi'
  if (props.type === 'avatar') return '.jpg,.jpeg,.png,.gif,.bmp'
  return '.jpg,.jpeg,.png,.gif'
})
const maxSize = computed(() => {
  if (isVideo.value) return 500 * 1024 * 1024
  if (props.type === 'avatar') return 2 * 1024 * 1024
  return 5 * 1024 * 1024
})
const urls = computed(() => {
  if (props.multiple) return Array.isArray(props.modelValue) ? props.modelValue : []
  return props.modelValue ? [props.modelValue] : []
})
const defaultTip = computed(() =>
  isVideo.value
    ? '支持 mp4/webm/mov/avi，≤500MB'
    : props.type === 'avatar'
      ? '支持 jpg/png/gif/bmp，≤2MB'
      : '支持 jpg/jpeg/png/gif，≤5MB'
)

function removeSessionUpload(url) {
  const parsed = parseUploadUrl(url)
  if (!parsed) return
  sessionUploads.delete(url)
  deleteUpload(parsed.type, parsed.filename, props.auth).catch(() => {
    // 引用校验失败或已被清理时不阻塞表单
  })
}

async function handleChange(uploadFile) {
  const file = uploadFile && uploadFile.raw
  if (!file) return

  if (isVideo.value && !file.type.startsWith('video/')) {
    ElMessage.error('请选择视频文件')
    return
  }
  if (!isVideo.value && !file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  if (file.size > maxSize.value) {
    ElMessage.error(`文件大小不能超过${Math.round(maxSize.value / 1024 / 1024)}MB`)
    return
  }

  uploading.value = true
  try {
    let result
    if (isVideo.value) {
      result = await uploadVideo(file, props.auth)
    } else if (props.type === 'avatar') {
      result = await uploadAvatar(file, props.auth)
    } else {
      result = await uploadImage(file, props.auth)
    }
    const url = typeof result === 'string' ? result : result && result.url
    if (!url) {
      throw new Error('上传接口未返回文件地址')
    }

    if (props.multiple) {
      emit('update:modelValue', [...urls.value, url])
    } else {
      const oldValue = props.modelValue
      if (oldValue && oldValue !== url && sessionUploads.has(oldValue)) {
        removeSessionUpload(oldValue)
      }
      emit('update:modelValue', url)
    }
    sessionUploads.add(url)
  } catch (e) {
    // 请求拦截器已提示
  } finally {
    uploading.value = false
  }
}

function removeAt(index) {
  const removed = urls.value[index]
  if (removed && sessionUploads.has(removed)) {
    removeSessionUpload(removed)
  }
  if (props.multiple) {
    emit('update:modelValue', urls.value.filter((_, i) => i !== index))
  } else {
    emit('update:modelValue', '')
  }
}
</script>

<style scoped>
.uploader {
  width: 100%;
}

.uploader-trigger {
  width: 100%;
}

.preview,
.placeholder {
  width: 100%;
  height: 140px;
  border-radius: 8px;
  border: 1px dashed #cbd5e1;
  background: #f8fafc;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.2s ease, background 0.2s ease;
}

.preview:hover,
.placeholder:hover {
  border-color: var(--brand);
  background: var(--brand-soft);
}

.placeholder {
  flex-direction: column;
  gap: 6px;
  color: #94a3b8;
  font-size: 13px;
}

.placeholder.small {
  height: 96px;
}

.image,
.video {
  width: 100%;
  height: 100%;
  object-fit: contain;
  background: #0f172a;
}

.multi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(110px, 1fr));
  gap: 10px;
}

.multi-item {
  position: relative;
  height: 96px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
}

.multi-item .image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  background: #f1f5f9;
}

.multi-item .remove {
  position: absolute;
  right: 4px;
  bottom: 2px;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 4px;
}

.footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 6px;
  gap: 8px;
}

.hint {
  color: var(--text-muted);
  font-size: 12px;
  line-height: 1.4;
}
</style>
