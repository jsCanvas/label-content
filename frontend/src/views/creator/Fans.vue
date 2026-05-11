<template>
  <div class="fans-page">
    <div class="page-header">
      <h1>粉丝管理</h1>
      <p>共 {{ total }} 位粉丝</p>
    </div>
    
    <div class="fans-list" v-loading="loading">
      <div v-for="fan in fans" :key="fan.id" class="fan-card">
        <el-avatar :size="50" :src="fan.user?.avatar || defaultAvatar">
          {{ fan.user?.nickname?.charAt(0) || 'U' }}
        </el-avatar>
        <div class="fan-info">
          <h3>{{ fan.user?.nickname || '用户' }}</h3>
          <p>关注时间：{{ formatTime(fan.createdAt) }}</p>
        </div>
      </div>
    </div>
    
    <div v-if="!loading && fans.length === 0" class="empty-state">
      <i class="el-icon-user empty-icon"></i>
      <p class="empty-text">暂无粉丝</p>
    </div>
    
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="page"
        @current-change="loadFans"
      />
    </div>
  </div>
</template>

<script>
import { followApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'Fans',
  data() {
    return {
      fans: [],
      loading: false,
      page: 1,
      pageSize: 20,
      total: 0,
      // SVG头像占位符 - 用户图标
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3Ctext x='50' y='50' text-anchor='middle' dominant-baseline='middle' font-family='Arial' font-size='24' fill='%23999'%3E头像%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['creator'])
  },
  created() {
    this.loadFans()
  },
  methods: {
    async loadFans() {
      if (!this.creator) return
      
      this.loading = true
      try {
        const res = await followApi.listByCreator(this.creator.id, {
          page: this.page,
          size: this.pageSize
        })
        this.fans = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    formatTime(time) {
      if (!time) return ''
      return new Date(time).toLocaleDateString('zh-CN')
    }
  }
}
</script>

<style lang="scss" scoped>
.fans-page {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .page-header {
    margin-bottom: 24px;
    
    p {
      color: #999;
      margin-top: 8px;
    }
  }
  
  .fans-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }
  
  .fan-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: #f9f9f9;
    border-radius: 12px;
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 18px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
    
    .fan-info {
      h3 {
        font-size: 15px;
        margin-bottom: 4px;
      }
      
      p {
        font-size: 12px;
        color: #999;
      }
    }
  }
  
  .empty-state {
    text-align: center;
    padding: 60px 20px;
    
    .empty-icon {
      font-size: 64px;
      color: #ddd;
      margin-bottom: 16px;
      display: block;
    }
    
    .empty-text {
      color: #999;
      font-size: 14px;
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }
}
</style>
