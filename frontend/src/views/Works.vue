<template>
  <div class="works-page">
    <div class="page-header">
      <h1>发现作品</h1>
      <p>探索优质创作内容，支持你喜欢的创作者</p>
    </div>
    
    <!-- 搜索筛选 -->
    <div class="filter-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索作品..."
        prefix-icon="el-icon-search"
        clearable
        @clear="handleSearch"
        @keyup.enter.native="handleSearch"
      />
      <el-select v-model="isPaid" placeholder="内容类型" clearable @change="handleSearch">
        <el-option label="全部" :value="null" />
        <el-option label="免费" :value="0" />
        <el-option label="付费" :value="1" />
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
    </div>
    
    <!-- 作品列表 -->
    <div class="works-grid" v-loading="loading">
      <div 
        v-for="work in works" 
        :key="work.id" 
        class="work-card"
        @click="$router.push(`/work/${work.id}`)"
      >
        <div class="work-cover">
          <img :src="work.coverUrl || defaultCover" :alt="work.title">
          <span v-if="work.isPaid && isOwnWork(work)" class="own-tag">
            <i class="el-icon-user"></i> 我的作品
          </span>
          <span v-else-if="work.isPaid" class="paid-tag">
            <i class="el-icon-lock"></i> ¥{{ work.price }}
          </span>
          <span v-else class="free-tag">
            <i class="el-icon-unlock"></i> 免费
          </span>
        </div>
        <div class="work-info">
          <h3>{{ work.title }}</h3>
          <p class="content-preview">{{ formatPreview(work.content) }}</p>
          <div class="work-meta">
            <div class="author" @click.stop="$router.push(`/creators/${work.creatorId}`)">
              <el-avatar :size="28" :src="work.creatorUser?.avatar || defaultAvatar">
                {{ work.creatorUser?.nickname?.charAt(0) || 'C' }}
              </el-avatar>
              <span>{{ work.creatorUser?.nickname || '匿名' }}</span>
            </div>
            <div class="stats">
              <span><i class="el-icon-view"></i> {{ work.viewCount || 0 }}</span>
              <span><i class="el-icon-star-off"></i> {{ work.likeCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div v-if="!loading && works.length === 0" class="empty-state">
      <i class="el-icon-document empty-icon"></i>
      <p class="empty-text">暂无作品</p>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        background
        layout="prev, pager, next"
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
  name: 'Works',
  data() {
    return {
      works: [],
      loading: false,
      keyword: '',
      isPaid: null,
      page: 1,
      pageSize: 12,
      total: 0,
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e5e7eb'/%3E%3Ccircle cx='50' cy='35' r='18' fill='%239ca3af'/%3E%3Cellipse cx='50' cy='85' rx='30' ry='25' fill='%239ca3af'/%3E%3Ctext x='50' y='50' font-size='24' fill='%236b7280' text-anchor='middle' dominant-baseline='middle'%3E头像%3C/text%3E%3C/svg%3E",
      defaultCover: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='400' height='225' viewBox='0 0 400 225'%3E%3Crect width='400' height='225' fill='%23f3f4f6'/%3E%3Crect x='155' y='60' width='90' height='70' rx='4' fill='%23d1d5db'/%3E%3Ccircle cx='175' cy='80' r='10' fill='%23f3f4f6'/%3E%3Cpolygon points='245,130 155,130 175,105 195,115 225,85' fill='%239ca3af'/%3E%3Ctext x='200' y='165' font-size='16' fill='%236b7280' text-anchor='middle'%3ENo Cover%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user'])
  },
  created() {
    this.loadWorks()
  },
  methods: {
    async loadWorks() {
      this.loading = true
      try {
        const res = await workApi.list({
          keyword: this.keyword,
          isPaid: this.isPaid,
          status: 1,
          page: this.page,
          size: this.pageSize
        })
        this.works = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载作品失败:', error)
      } finally {
        this.loading = false
      }
    },
    isOwnWork(work) {
      return !!(this.user && work && work.creatorUser && this.user.id === work.creatorUser.id)
    },
    formatPreview(content) {
      if (!content) return '暂无简介'
      return content.length > 60 ? `${content.substring(0, 60)}...` : content
    },
    handleSearch() {
      this.page = 1
      this.loadWorks()
    }
  }
}
</script>

<style lang="scss" scoped>
.works-page {
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 32px;
    
    .el-input {
      width: 300px;
    }
    
    .el-select {
      width: 140px;
    }
  }
  
  .works-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 24px;
    min-height: 200px;
  }
  
  .work-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    cursor: pointer;
    display: flex;
    flex-direction: column;
    transition: all 0.3s ease;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
      
      .work-cover img {
        transform: scale(1.05);
      }
    }
    
    .work-cover {
      position: relative;
      padding-top: 56.25%;
      overflow: hidden;
      
      img {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform 0.3s ease;
      }
      
      .paid-tag, .free-tag, .own-tag {
        position: absolute;
        top: 12px;
        right: 12px;
        padding: 4px 12px;
        border-radius: 12px;
        font-size: 12px;
      }
      
      .paid-tag {
        background: rgba(0, 0, 0, 0.7);
        color: #ffd700;
      }
      
      .free-tag {
        background: rgba(16, 185, 129, 0.9);
        color: #fff;
      }

      .own-tag {
        background: rgba(102, 126, 234, 0.92);
        color: #fff;
      }
    }
    
    .work-info {
      padding: 16px;
      display: flex;
      flex: 1;
      flex-direction: column;
      
      h3 {
        font-size: 16px;
        color: #333;
        margin-bottom: 8px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .content-preview {
        font-size: 13px;
        color: #999;
        margin-bottom: 12px;
        min-height: 40px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .work-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: auto;
        
        .author {
          display: flex;
          align-items: center;
          gap: 8px;
          min-width: 0;
          
          ::v-deep .el-avatar {
            display: inline-flex !important;
            justify-content: center !important;
            align-items: center !important;
            font-size: 12px !important;
            font-weight: 500 !important;
            color: #fff !important;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
          }
          
          span {
            font-size: 13px;
            color: #666;
            line-height: 20px;
            display: inline-flex;
            align-items: center;
          }
          
          &:hover span {
            color: #667eea;
          }
        }
        
        .stats {
          display: flex;
          gap: 12px;
          font-size: 12px;
          color: #999;
          
          i {
            margin-right: 4px;
          }
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 40px;
  }
}

@media (max-width: 768px) {
  .works-page {
    .filter-bar {
      flex-wrap: wrap;
      
      .el-input {
        width: 100%;
      }
      
      .el-select {
        flex: 1;
      }
    }
    
    .works-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
