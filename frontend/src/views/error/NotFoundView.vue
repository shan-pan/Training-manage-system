<template>
  <div class="not-found">
    <el-result icon="warning" title="404" sub-title="你访问的页面不存在或已被移除">
      <template #extra>
        <el-button @click="$router.back()">返回上一页</el-button>
        <el-button type="primary" @click="$router.push('/dashboard')">回到首页看板</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f4f6f9;
}
</style>
