<template>
  <div class="creators-page">
    <div class="page-header">
      <h1>发现创作者</h1>
      <p>找到你喜欢的创作者，关注他们获取最新作品</p>
    </div>
    
    <!-- 搜索筛选 -->
    <div class="filter-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索创作者..."
        prefix-icon="el-icon-search"
        clearable
        @clear="handleSearch"
        @keyup.enter.native="handleSearch"
      />
      <el-select v-model="category" placeholder="创作领域" clearable @change="handleSearch">
        <el-option label="科技数码" value="科技数码" />
        <el-option label="艺术绘画" value="艺术绘画" />
        <el-option label="摄影" value="摄影" />
        <el-option label="音乐" value="音乐" />
        <el-option label="美食" value="美食" />
        <el-option label="游戏" value="游戏" />
        <el-option label="生活" value="生活" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
    </div>
    
    <!-- 创作者列表 -->
    <div class="creators-grid" v-loading="loading">
      <div 
        v-for="creator in creators" 
        :key="creator.id" 
        class="creator-card"
        @click="$router.push(`/creators/${creator.id}`)"
      >
        <div class="card-header">
          <el-avatar :size="80" :src="creator.user?.avatar || defaultAvatar">
            {{ creator.user?.nickname?.charAt(0) || 'C' }}
          </el-avatar>
          <el-tag size="small" v-if="creator.category">{{ creator.category }}</el-tag>
        </div>
        <h3>{{ creator.user?.nickname || '创作者' }}</h3>
        <p class="intro">{{ creator.introduction || '这个创作者很神秘~' }}</p>
        <div class="stats">
          <div class="stat-item">
            <span class="value">{{ creator.fansCount || 0 }}</span>
            <span class="label">粉丝</span>
          </div>
          <div class="stat-item">
            <span class="value">{{ creator.worksCount || 0 }}</span>
            <span class="label">作品</span>
          </div>
        </div>
        <el-button type="primary" size="small" round class="follow-btn">
          <i class="el-icon-plus"></i> 关注
        </el-button>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-if="!loading && creators.length === 0" class="empty-state">
      <i class="el-icon-user empty-icon"></i>
      <p class="empty-text">暂无创作者</p>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="page"
        @current-change="loadCreators"
      />
    </div>
  </div>
</template>

<script>
import { creatorApi } from '@/api'

export default {
  name: 'Creators',
  data() {
    return {
      creators: [],
      loading: false,
      keyword: '',
      category: '',
      page: 1,
      pageSize: 12,
      total: 0,
      // SVG头像占位符 - 用户图标
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3Ctext x='50' y='50' text-anchor='middle' dominant-baseline='middle' font-family='Arial' font-size='24' fill='%23999'%3E头像%3C/text%3E%3C/svg%3E"
    }
  },
  created() {
    this.loadCreators()
  },
  methods: {
    async loadCreators() {
      this.loading = true
      try {
        const res = await creatorApi.list({
          keyword: this.keyword,
          category: this.category,
          status: 1, // 只显示已通过审核的创作者
          page: this.page,
          size: this.pageSize
        })
        this.creators = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载创作者失败:', error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.page = 1
      this.loadCreators()
    }
  }
}
</script>

<style lang="scss" scoped>
.creators-page {
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 32px;
    
    .el-input {
      width: 300px;
    }
    
    .el-select {
      width: 160px;
    }
  }
  
  .creators-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    gap: 24px;
    min-height: 200px;
  }
  
  .creator-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    text-align: center;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }
    
    .card-header {
      position: relative;
      display: inline-block;
      
      ::v-deep .el-avatar {
        display: inline-flex !important;
        justify-content: center !important;
        align-items: center !important;
        font-size: 24px !important;
        font-weight: 500 !important;
        color: #fff !important;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
      }
      
      .el-tag {
        position: absolute;
        bottom: -4px;
        left: 50%;
        transform: translateX(-50%);
        white-space: nowrap;
      }
    }
    
    h3 {
      font-size: 18px;
      margin: 16px 0 8px;
      color: #333;
    }
    
    .intro {
      font-size: 13px;
      color: #999;
      margin-bottom: 16px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      min-height: 36px;
    }
    
    .stats {
      display: flex;
      justify-content: center;
      gap: 32px;
      margin-bottom: 16px;
      
      .stat-item {
        .value {
          display: block;
          font-size: 20px;
          font-weight: 600;
          color: #333;
        }
        
        .label {
          font-size: 12px;
          color: #999;
        }
      }
    }
    
    .follow-btn {
      width: 120px;
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 40px;
  }
}

@media (max-width: 768px) {
  .creators-page {
    .filter-bar {
      flex-wrap: wrap;
      
      .el-input {
        width: 100%;
      }
      
      .el-select {
        flex: 1;
      }
    }
    
    .creators-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
    }
    
    .creator-card {
      padding: 16px;
      
      .stats {
        gap: 16px;
        
        .stat-item .value {
          font-size: 16px;
        }
      }
    }
  }
}
</style>
