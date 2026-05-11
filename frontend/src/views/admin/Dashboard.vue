<template>
  <div class="admin-dashboard">
    <div class="page-header">
      <h1>管理后台</h1>
      <p>平台数据概览</p>
    </div>
    
    <div class="stats-grid" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon"><i class="el-icon-user"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalUsers || 0 }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card green">
        <div class="stat-icon"><i class="el-icon-user-solid"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalCreators || 0 }}</div>
          <div class="stat-label">创作者数</div>
        </div>
      </div>
      <div class="stat-card orange">
        <div class="stat-icon"><i class="el-icon-time"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.pendingCreators || 0 }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </div>
      <div class="stat-card blue">
        <div class="stat-icon"><i class="el-icon-document"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalWorks || 0 }}</div>
          <div class="stat-label">作品数</div>
        </div>
      </div>
    </div>
    
    <div class="data-sections">
      <div class="section">
        <h2>热门创作者</h2>
        <el-table :data="data.popularCreators || []" size="small">
          <el-table-column label="创作者" min-width="150">
            <template slot-scope="{ row }">
              {{ row.user?.nickname || '创作者' }}
            </template>
          </el-table-column>
          <el-table-column prop="category" label="领域" width="100" />
          <el-table-column prop="fansCount" label="粉丝" width="80" />
          <el-table-column prop="worksCount" label="作品" width="80" />
        </el-table>
      </div>
      
      <div class="section">
        <h2>热门作品</h2>
        <el-table :data="data.popularWorks || []" size="small">
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="viewCount" label="浏览" width="80" />
          <el-table-column prop="likeCount" label="点赞" width="80" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script>
import { dashboardApi } from '@/api'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      data: {},
      loading: false
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await dashboardApi.adminData()
        this.data = res.data || {}
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-dashboard {
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
    margin-bottom: 32px;
  }
  
  .stat-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 16px;
    padding: 24px;
    color: #fff;
    display: flex;
    align-items: center;
    gap: 16px;
    
    &.green { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); }
    &.orange { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
    &.blue { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
    
    .stat-icon {
      width: 56px;
      height: 56px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      i { font-size: 28px; }
    }
    
    .stat-value { font-size: 28px; font-weight: 700; }
    .stat-label { font-size: 14px; opacity: 0.9; }
  }
  
  .data-sections {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
    
    .section {
      background: #fff;
      border-radius: 16px;
      padding: 24px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
      
      h2 {
        font-size: 16px;
        margin-bottom: 16px;
      }
    }
  }
}

@media (max-width: 1024px) {
  .admin-dashboard {
    .stats-grid { grid-template-columns: repeat(2, 1fr); }
    .data-sections { grid-template-columns: 1fr; }
  }
}
</style>
