<template>
  <AdminLayout>
    <div class="manage-page">
      <el-card>
        <h3>用户管理</h3>
        <el-table :data="[]" border stripe v-loading="loading" style="width:100%;margin-top:15px">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="createTime" label="注册时间" width="160" />
        </el-table>
        <el-empty description="用户管理功能开发中，请联系后端提供用户管理接口" />
      </el-card>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref } from 'vue'
import AdminLayout from '../components/AdminLayout.vue'

const loading = ref(false)
</script>
