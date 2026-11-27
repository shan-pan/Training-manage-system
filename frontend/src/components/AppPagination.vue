<template>
  <div class="pagination-wrap">
    <el-pagination
      background
      :layout="layout"
      :total="total"
      :current-page="pageNum"
      :page-size="pageSize"
      :page-sizes="pageSizes"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  pageSizes: { type: Array, default: () => [5, 10, 20, 50] },
  layout: { type: String, default: 'total, sizes, prev, pager, next, jumper' }
})

const emit = defineEmits(['update:pageNum', 'update:pageSize', 'change'])

function handlePageChange(page) {
  emit('update:pageNum', page)
  emit('change', { pageNum: page, pageSize: props.pageSize })
}

function handleSizeChange(size) {
  emit('update:pageSize', size)
  emit('update:pageNum', 1)
  emit('change', { pageNum: 1, pageSize: size })
}
</script>

<style scoped>
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
