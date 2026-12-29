<template>
  <div class="err-page">
    <el-result icon="warning" title="403" sub-title="抱歉，您没有权限访问该页面">
      <template #extra>
        <el-button type="primary" @click="$router.replace('/dashboard')">返回工作台</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.err-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #f4f6fa; }
</style>
