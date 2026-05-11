<template>
  <div class="my-works-page">
    <div class="page-header">
      <h1>我的作品</h1>
      <el-button type="primary" icon="el-icon-plus" @click="$router.push('/creator/work/create')">
        发布作品
      </el-button>
    </div>
    
    <el-table :data="works" v-loading="loading" style="width: 100%">
      <el-table-column prop="title" label="标题" min-width="200">
        <template slot-scope="{ row }">
          <div class="work-title">
            <img :src="row.coverUrl || defaultCover" class="cover" />
            <span>{{ row.title }}</span>
          </div>
        </template>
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
      <el-table-column prop="commentCount" label="评论" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="{ row }">
          <el-tag :type="statusType(row.status)" size="small">
            {{ statusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="160">
        <template slot-scope="{ row }">
          {{ formatTime(row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="{ row }">
          <el-button type="text" size="small" @click="$router.push(`/work/${row.id}`)">
            查看
          </el-button>
          <el-button type="text" size="small" @click="$router.push(`/creator/work/edit/${row.id}`)">
            编辑
          </el-button>
          <el-button 
            type="text" 
            size="small" 
            :style="{ color: row.status === 1 ? '#f56c6c' : '#67c23a' }"
            @click="toggleStatus(row)"
          >
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="page"
        @current-change="loadWorks"
      />
    </div>
  </div>
</template>

<script>
import { workApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'MyWorks',
  data() {
    return {
      works: [],
      loading: false,
      page: 1,
      pageSize: 10,
      total: 0,
      // SVG封面占位符 - 图片图标+文字
      defaultCover: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 60 40'%3E%3Crect width='60' height='40' fill='%23f5f5f5'/%3E%3Crect x='20' y='8' width='20' height='16' rx='2' fill='%23bdbdbd'/%3E%3Ccircle cx='25' cy='13' r='3' fill='%23f5f5f5'/%3E%3Cpolygon points='22,22 28,16 32,20 36,14 38,22' fill='%23f5f5f5'/%3E%3Ctext x='30' y='34' text-anchor='middle' font-family='Arial' font-size='6' fill='%23999'%3E封面%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['creator'])
  },
  created() {
    this.loadWorks()
  },
  methods: {
    async loadWorks() {
      if (!this.creator) return
      
      this.loading = true
      try {
        const res = await workApi.list({
          creatorId: this.creator.id,
          page: this.page,
          size: this.pageSize
        })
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
    statusText(status) {
      const map = { 0: '草稿', 1: '已发布', 2: '已下架' }
      return map[status] || '未知'
    },
    statusType(status) {
      const map = { 0: 'info', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleDateString('zh-CN')
    }
  }
}
</script>

<style lang="scss" scoped>
.my-works-page {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
  }
  
  .work-title {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .cover {
      width: 60px;
      height: 40px;
      object-fit: cover;
      border-radius: 4px;
    }
  }
  
  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 24px;
  }
}
</style>
