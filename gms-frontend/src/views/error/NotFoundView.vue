<template>
  <div class="err-page">
    <el-result icon="info" title="404" sub-title="您访问的页面不存在或已被移除">
      <template #extra>
        <el-button type="primary" @click="$router.replace('/dashboard')">返回工作台</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.err-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #f4f6fa; }
</style>
