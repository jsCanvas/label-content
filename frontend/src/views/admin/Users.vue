<template>
  <div class="users-page">
    <div class="page-header">
      <h1>用户管理</h1>
    </div>
    
    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索用户" prefix-icon="el-icon-search" clearable @keyup.enter.native="loadUsers" />
      <el-select v-model="role" placeholder="用户角色" clearable @change="loadUsers">
        <el-option label="全部" :value="null" />
        <el-option label="普通用户" :value="0" />
        <el-option label="创作者" :value="1" />
        <el-option label="管理员" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadUsers">搜索</el-button>
    </div>
    
    <el-table :data="users" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="nickname" label="昵称" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="role" label="角色" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="roleType(row.role)" size="small">{{ roleText(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="balance" label="余额" width="100">
        <template slot-scope="{ row }">¥{{ row.balance || 0 }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="{ row }">
          <el-tag :type="row.status ? 'success' : 'danger'" size="small">
            {{ row.status ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template slot-scope="{ row }">
          <span v-if="row.role === 2" class="protected-text">管理员不可禁用</span>
          <el-button v-else type="text" size="small" @click="toggleStatus(row)">
            {{ row.status ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" :current-page.sync="page" @current-change="loadUsers" />
    </div>
  </div>
</template>

<script>
import { userApi } from '@/api'

export default {
  name: 'AdminUsers',
  data() {
    return {
      users: [],
      loading: false,
      keyword: '',
      role: null,
      page: 1,
      pageSize: 10,
      total: 0
    }
  },
  created() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      this.loading = true
      try {
        const res = await userApi.list({ keyword: this.keyword, role: this.role, page: this.page, size: this.pageSize })
        this.users = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    async toggleStatus(user) {
      if (user.role === 2) {
        this.$message.warning('管理员账号不允许在此处禁用')
        return
      }
      try {
        await userApi.update(user.id, { status: user.status ? 0 : 1 })
        this.$message.success('操作成功')
        user.status = user.status ? 0 : 1
      } catch (error) {
        console.error('操作失败:', error)
      }
    },
    roleText(role) {
      const map = { 0: '普通用户', 1: '创作者', 2: '管理员' }
      return map[role] || '未知'
    },
    roleType(role) {
      const map = { 0: 'info', 1: 'success', 2: 'danger' }
      return map[role] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
.users-page {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 24px;
    .el-input { width: 240px; }
    .el-select { width: 140px; }
  }
  
  .pagination { display: flex; justify-content: flex-end; margin-top: 24px; }

  .protected-text {
    color: #909399;
    font-size: 12px;
  }
}
</style>
