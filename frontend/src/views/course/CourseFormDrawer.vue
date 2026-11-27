<template>
  <el-drawer
    :model-value="visible"
    :title="isEdit ? '编辑课程' : '新增课程'"
    size="480px"
    :close-on-click-modal="false"
    @update:model-value="$emit('update:visible', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="课程名称（≤20字）" prop="couName">
        <el-input
          v-model="form.couName"
          maxlength="20"
          show-word-limit
          placeholder="例如：SpringBoot实战项目开发"
        />
      </el-form-item>

      <el-form-item label="课程简介" prop="couIntroduction">
        <el-input
          v-model="form.couIntroduction"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          placeholder="简要说明课程内容与适合人群"
        />
      </el-form-item>

      <el-form-item label="课程封面">
        <ImageUploader v-model="form.couPic" type="image" auth="teacher" />
      </el-form-item>

      <el-form-item label="课程分类" prop="couTypePath">
        <el-cascader
          v-model="form.couTypePath"
          :options="typeOptions"
          :props="cascaderProps"
          placeholder="请选择分类"
          clearable
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="课程价格（元，整数）" prop="couPrice">
        <el-input-number
          v-model="form.couPrice"
          :min="0"
          :precision="0"
          :step="1"
          style="width: 100%"
        />
        <div class="drawer-tip">
          数据库 cou_price 为 bigint，价格按整数元录入；学生端积分 = 价格 × 10。
        </div>
      </el-form-item>

      <el-form-item label="授课教师" prop="teaId">
        <el-select v-model="form.teaId" placeholder="请选择教师" style="width: 100%">
          <el-option
            v-for="item in teachers"
            :key="item.id"
            :label="item.teaName"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="课程状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="0">草稿</el-radio>
          <el-radio :value="1">上架</el-radio>
          <el-radio :value="2">下架</el-radio>
        </el-radio-group>
      </el-form-item>

    </el-form>

    <template #footer>
      <el-button @click="close">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
    </template>
  </el-drawer>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { saveCourse, updateCourse } from '@/api/course'
import ImageUploader from '@/components/ImageUploader.vue'
import { useTeacherStore } from '@/stores/teacher'

const teacherStore = useTeacherStore()

const props = defineProps({
  visible: { type: Boolean, default: false },
  course: { type: Object, default: null },
  typeOptions: { type: Array, default: () => [] },
  teachers: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:visible', 'saved'])

const formRef = ref()
const saving = ref(false)

const cascaderProps = {
  value: 'value',
  label: 'label',
  children: 'children',
  emitPath: true,
  // 只允许选择二级叶子分类
  checkStrictly: false
}

const form = reactive({
  id: null,
  couName: '',
  couIntroduction: '',
  couPic: '',
  couTypePath: [],
  couPrice: 0,
  teaId: null,
  status: 1
})

const isEdit = computed(() => Boolean(form.id))

const rules = {
  couName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  couTypePath: [
    {
      validator: (rule, value, callback) => {
        if (!value || !value.length) callback(new Error('请选择课程分类'))
        else callback()
      },
      trigger: 'change'
    }
  ]
}

watch(
  () => props.visible,
  (visible) => {
    if (visible) initForm()
  }
)

function initForm() {
  const course = props.course
  form.id = course && course.id ? course.id : null
  form.couName = (course && course.couName) || ''
  form.couIntroduction = (course && course.couIntroduction) || ''
  form.couPic = (course && course.couPic) || ''
  form.couTypePath =
    course && course.couTypeId
      ? course.couParTypeId
        ? [course.couParTypeId, course.couTypeId]
        : [course.couTypeId]
      : []
  form.couPrice = course && course.couPrice != null ? Number(course.couPrice) : 0
  form.status = course && course.status != null ? Number(course.status) : 1
  form.teaId =
    (course && course.teaId) ||
    (teacherStore.state.profile && teacherStore.state.profile.id) ||
    (props.teachers && props.teachers[0] && props.teachers[0].id) ||
    2001

  if (formRef.value) formRef.value.clearValidate()
}

async function handleSubmit() {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  saving.value = true
  try {
    const path = form.couTypePath || []
    const payload = {
      couName: form.couName.trim(),
      couIntroduction: form.couIntroduction,
      couPic: form.couPic,
      couTypeId: path.length ? path[path.length - 1] : null,
      couParTypeId: path.length > 1 ? path[0] : 0,
      couPrice: form.couPrice,
      teaId: form.teaId,
      status: form.status
    }

    if (isEdit.value) {
      await updateCourse({ ...props.course, ...payload, id: form.id })
      ElMessage.success('课程已更新')
    } else {
      await saveCourse(payload)
      ElMessage.success('课程已创建')
    }

    emit('saved')
    close()
  } catch (e) {
    // request 拦截器已提示
  } finally {
    saving.value = false
  }
}

function close() {
  emit('update:visible', false)
}
</script>

<style scoped>
.drawer-tip {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.7;
  color: #64748b;
}
</style>
