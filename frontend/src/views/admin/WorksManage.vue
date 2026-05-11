<template>
  <div class="works-manage-page">
    <div class="page-header">
      <h1>作品管理</h1>
    </div>
    
    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索作品" prefix-icon="el-icon-search" clearable @keyup.enter.native="loadWorks" />
      <el-select v-model="isPaid" placeholder="内容类型" clearable @change="loadWorks">
        <el-option label="全部" :value="null" />
        <el-option label="免费" :value="0" />
        <el-option label="付费" :value="1" />
      </el-select>
      <el-button type="primary" @click="loadWorks">搜索</el-button>
    </div>
    
    <el-table :data="works" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column label="创作者" width="120">
        <template slot-scope="{ row }">{{ row.creatorUser?.nickname || '匿名' }}</template>
      </el-table-column>
      <el-table-column prop="isPaid" label="类型" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="row.isPaid ? 'warning' : 'success'" size="small">
            {{ row.isPaid ? `¥${row.price}` : '免费' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="80" />
      <el-table-column prop="likeCount" label="点赞" width="80" />
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template slot-scope="{ row }">
          <el-button type="text" size="small" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button type="text" size="small" style="color: #f56c6c" @click="deleteWork(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" :current-page.sync="page" @current-change="loadWorks" />
    </div>
  </div>
</template>

<script>
import { workApi } from '@/api'

export default {
  name: 'WorksManage',
  data() {
    return {
      works: [],
      loading: false,
      keyword: '',
      isPaid: null,
      page: 1,
      pageSize: 10,
      total: 0
    }
  },
  created() {
    this.loadWorks()
  },
  methods: {
    async loadWorks() {
      this.loading = true
      try {
        const res = await workApi.list({ keyword: this.keyword, isPaid: this.isPaid, page: this.page, size: this.pageSize })
        this.works = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    async toggleStatus(work) {
      const newStatus = work.status === 1 ? 2 : 1
      try {
        await workApi.updateStatus(work.id, newStatus)
        this.$message.success(newStatus === 1 ? '已上架' : '已下架')
        work.status = newStatus
      } catch (error) {
        console.error('操作失败:', error)
      }
    },
    async deleteWork(work) {
      this.$confirm('确定删除该作品吗？', '提示', { type: 'warning' }).then(async () => {
        try {
          await workApi.delete(work.id)
          this.$message.success('已删除')
          this.loadWorks()
        } catch (error) {
          console.error('删除失败:', error)
        }
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.works-manage-page {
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
}
</style>
