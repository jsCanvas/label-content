<template>
  <div class="my-follows-page">
    <!-- 精致页头 -->
    <div class="page-header">
      <div class="header-decoration">
        <div class="header-icon">
          <i class="el-icon-star-on"></i>
        </div>
        <div class="header-text">
          <h1>我的关注</h1>
          <p>你关注的创作者</p>
        </div>
      </div>
      <div class="header-stats" v-if="follows.length > 0">
        <div class="stat-item">
          <span class="stat-num">{{ total }}</span>
          <span class="stat-label">已关注</span>
        </div>
      </div>
    </div>
    
    <!-- 关注列表 -->
    <div class="follows-list" v-if="follows && follows.length" v-loading="loading">
      <div 
        v-for="(follow, index) in follows" 
        :key="follow.id" 
        class="follow-card"
        :style="{ animationDelay: index * 0.05 + 's' }"
        @click="$router.push(`/creators/${follow.creatorId}`)"
      >
        <div class="avatar-wrapper">
          <el-avatar :size="56" :src="follow.user?.avatar || defaultAvatar">
            {{ follow.user?.nickname?.charAt(0) || 'C' }}
          </el-avatar>
          <div class="avatar-badge">
            <i class="el-icon-check"></i>
          </div>
        </div>
        <div class="follow-info">
          <h3>{{ follow.user?.nickname || '创作者' }}</h3>
          <span class="category-tag">{{ follow.creator?.category || '创作者' }}</span>
          <div class="follow-stats">
            <span><i class="el-icon-user"></i> {{ follow.creator?.fansCount || 0 }} 粉丝</span>
            <span><i class="el-icon-document"></i> {{ follow.creator?.worksCount || 0 }} 作品</span>
          </div>
        </div>
        <el-button 
          class="unfollow-btn"
          size="small" 
          round
          @click.stop="unfollow(follow)"
        >
          已关注
        </el-button>
      </div>
    </div>
    
    <!-- 精致空状态 -->
    <div v-if="!loading && follows.length === 0" class="empty-state">
      <div class="empty-illustration">
        <div class="illustration-circle">
          <div class="illustration-inner">
            <i class="el-icon-star-off"></i>
          </div>
        </div>
        <div class="floating-dot dot-1"></div>
        <div class="floating-dot dot-2"></div>
        <div class="floating-dot dot-3"></div>
      </div>
      <h3 class="empty-title">还没有关注任何创作者</h3>
      <p class="empty-desc">发现优质创作者，关注并获取最新内容更新</p>
      <el-button type="primary" round icon="el-icon-discover" @click="$router.push('/creators')">
        去发现创作者
      </el-button>
    </div>
    
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="page"
        @current-change="loadFollows"
      />
    </div>
  </div>
</template>

<script>
import { followApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'MyFollows',
  data() {
    return {
      follows: [],
      loading: false,
      page: 1,
      pageSize: 10,
      total: 0,
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user'])
  },
  created() {
    this.loadFollows()
  },
  methods: {
    async loadFollows() {
      this.loading = true
      try {
        const res = await followApi.listByUser(this.user.id, {
          page: this.page,
          size: this.pageSize
        })
        this.follows = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    async unfollow(follow) {
      try {
        await followApi.unfollow(follow.creatorId)
        this.$message.success('已取消关注')
        this.loadFollows()
      } catch (error) {
        console.error('操作失败:', error)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.my-follows-page {
  max-width: 900px;
  margin: 0 auto;
  
  .page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 20px;
    padding: 32px 36px;
    margin-bottom: 28px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: #fff;
    position: relative;
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      top: -50%;
      right: -20%;
      width: 300px;
      height: 300px;
      background: rgba(255, 255, 255, 0.06);
      border-radius: 50%;
    }
    
    .header-decoration {
      display: flex;
      align-items: center;
      gap: 20px;
      position: relative;
      z-index: 1;
      
      .header-icon {
        width: 56px;
        height: 56px;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        backdrop-filter: blur(10px);
        
        i {
          font-size: 28px;
        }
      }
      
      .header-text {
        h1 {
          font-size: 22px;
          font-weight: 700;
          margin-bottom: 4px;
        }
        
        p {
          font-size: 14px;
          opacity: 0.85;
        }
      }
    }
    
    .header-stats {
      position: relative;
      z-index: 1;
      
      .stat-item {
        text-align: center;
        
        .stat-num {
          display: block;
          font-size: 24px;
          font-weight: 700;
          margin-bottom: 2px;
        }
        
        .stat-label {
          font-size: 12px;
          opacity: 0.8;
        }
      }
    }
  }
  
  .follows-list {
    background: #fff;
    border-radius: 20px;
    padding: 8px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
    min-height: 200px;
  }
  
  .follow-card {
    display: flex;
    align-items: center;
    gap: 18px;
    padding: 18px 20px;
    border-radius: 14px;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    animation: fadeInUp 0.4s ease-out both;
    
    &:hover {
      background: linear-gradient(135deg, #f8f9ff 0%, #f3f0ff 100%);
      transform: translateX(4px);
    }
    
    & + .follow-card {
      border-top: 1px solid #f5f5f8;
    }
    
    .avatar-wrapper {
      position: relative;
      flex-shrink: 0;
      
      .avatar-badge {
        position: absolute;
        bottom: -2px;
        right: -2px;
        width: 20px;
        height: 20px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        border: 2px solid #fff;
        
        i {
          font-size: 10px;
          color: #fff;
        }
      }
    }
    
    .follow-info {
      flex: 1;
      min-width: 0;
      
      h3 {
        font-size: 15px;
        font-weight: 600;
        color: #1a1a2e;
        margin-bottom: 6px;
      }
      
      .category-tag {
        display: inline-block;
        font-size: 11px;
        color: #667eea;
        background: rgba(102, 126, 234, 0.08);
        padding: 2px 10px;
        border-radius: 10px;
        margin-bottom: 8px;
      }
      
      .follow-stats {
        display: flex;
        gap: 16px;
        font-size: 12px;
        color: #999;
        
        i {
          margin-right: 3px;
        }
      }
    }
    
    .unfollow-btn {
      flex-shrink: 0;
      border-color: #667eea;
      color: #667eea;
      font-size: 12px;
      
      &:hover {
        background: #667eea;
        color: #fff;
      }
    }
  }
  
  .empty-state {
    background: #fff;
    border-radius: 20px;
    padding: 80px 40px;
    text-align: center;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
    
    .empty-illustration {
      position: relative;
      width: 140px;
      height: 140px;
      margin: 0 auto 32px;
      
      .illustration-circle {
        width: 140px;
        height: 140px;
        background: linear-gradient(135deg, #f0ecff 0%, #e8f0fe 100%);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .illustration-inner {
          width: 90px;
          height: 90px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          box-shadow: 0 8px 32px rgba(102, 126, 234, 0.35);
          
          i {
            font-size: 40px;
            color: #fff;
          }
        }
      }
      
      .floating-dot {
        position: absolute;
        border-radius: 50%;
        animation: float 3s ease-in-out infinite;
        
        &.dot-1 {
          width: 12px;
          height: 12px;
          background: #667eea;
          opacity: 0.3;
          top: 10px;
          right: 5px;
        }
        
        &.dot-2 {
          width: 8px;
          height: 8px;
          background: #764ba2;
          opacity: 0.25;
          bottom: 15px;
          left: 5px;
          animation-delay: 1s;
        }
        
        &.dot-3 {
          width: 6px;
          height: 6px;
          background: #667eea;
          opacity: 0.2;
          top: 50%;
          left: -5px;
          animation-delay: 2s;
        }
      }
    }
    
    .empty-title {
      font-size: 18px;
      font-weight: 600;
      color: #1a1a2e;
      margin-bottom: 8px;
    }
    
    .empty-desc {
      font-size: 14px;
      color: #999;
      margin-bottom: 28px;
    }
    
    .el-button {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      padding: 12px 32px;
      
      &:hover {
        opacity: 0.9;
        transform: translateY(-1px);
        box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 28px;
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}
</style>
