<template>
  <div class="page-header">
    <div class="left">
      <el-button v-if="back" class="back-btn" text @click="$emit('back')">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <div>
        <div class="title-row">
          <h2>{{ title }}</h2>
          <el-tag v-if="badge" size="small" type="info" effect="plain">{{ badge }}</el-tag>
        </div>
        <p v-if="description" class="desc">{{ description }}</p>
      </div>
    </div>
    <div class="actions">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  description: { type: String, default: '' },
  badge: { type: String, default: '' },
  back: { type: Boolean, default: false }
})

defineEmits(['back'])
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.left {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  min-width: 0;
}

.back-btn {
  margin-top: 2px;
  font-size: 18px;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

h2 {
  margin: 0;
  font-size: 20px;
  line-height: 1.4;
  font-weight: 600;
  color: var(--text-main);
}

.desc {
  margin: 4px 0 0;
  color: var(--text-muted);
  font-size: 13px;
  line-height: 1.5;
}

.actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}
</style>
