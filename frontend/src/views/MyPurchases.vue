<template>
  <div class="my-purchases-page">
    <!-- 精致页头 -->
    <div class="page-header">
      <div class="header-decoration">
        <div class="header-icon">
          <i class="el-icon-shopping-bag-1"></i>
        </div>
        <div class="header-text">
          <h1>已购内容</h1>
          <p>你购买的付费精选内容</p>
        </div>
      </div>
      <div class="header-stats" v-if="purchases.length > 0">
        <div class="stat-item">
          <span class="stat-num">{{ total }}</span>
          <span class="stat-label">已购内容</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-item">
          <span class="stat-num">¥{{ totalSpent }}</span>
          <span class="stat-label">累计消费</span>
        </div>
      </div>
    </div>
    
    <!-- 购买列表 -->
    <div class="purchases-list" v-show="purchases && purchases.length" v-loading="loading">
      <div 
        v-for="(purchase, index) in purchases" 
        :key="purchase.id" 
        class="purchase-card"
        :style="{ animationDelay: index * 0.05 + 's' }"
        @click="$router.push(`/work/${purchase.workId}`)"
      >
        <div class="cover-wrapper">
          <img :src="purchase.work?.coverUrl || defaultCover" class="cover" :alt="purchase.work?.title">
          <div class="cover-overlay">
            <i class="el-icon-video-play"></i>
          </div>
        </div>
        <div class="purchase-info">
          <h3>{{ purchase.work?.title || '未知作品' }}</h3>
          <div class="purchase-meta">
            <span class="meta-item">
              <i class="el-icon-time"></i>
              {{ formatTime(purchase.createdAt) }}
            </span>
            <span class="meta-item price">
              <i class="el-icon-coin"></i>
              ¥{{ purchase.amount }}
            </span>
          </div>
        </div>
        <div class="purchase-action">
          <el-button type="primary" size="small" round icon="el-icon-right" @click.stop="$router.push(`/work/${purchase.workId}`)">
            查看
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 精致空状态 -->
    <div v-if="!loading && purchases.length === 0" class="empty-state">
      <div class="empty-illustration">
        <div class="illustration-circle">
          <div class="illustration-inner">
            <i class="el-icon-shopping-bag-2"></i>
          </div>
        </div>
        <div class="floating-dot dot-1"></div>
        <div class="floating-dot dot-2"></div>
        <div class="floating-dot dot-3"></div>
      </div>
      <h3 class="empty-title">还没有购买记录</h3>
      <p class="empty-desc">浏览创作者的精彩付费内容，发现更多灵感</p>
      <el-button type="primary" round icon="el-icon-discover" @click="$router.push('/works')">
        去发现作品
      </el-button>
    </div>
    
    <div class="pagination" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="page"
        @current-change="loadPurchases"
      />
    </div>
  </div>
</template>

<script>
import { purchaseApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'MyPurchases',
  data() {
    return {
      purchases: [],
      loading: false,
      page: 1,
      pageSize: 10,
      total: 0,
      defaultCover: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 120 80'%3E%3Cdefs%3E%3ClinearGradient id='g' x1='0' y1='0' x2='1' y2='1'%3E%3Cstop offset='0%25' stop-color='%23667eea'/%3E%3Cstop offset='100%25' stop-color='%23764ba2'/%3E%3C/linearGradient%3E%3C/defs%3E%3Crect width='120' height='80' fill='url(%23g)' opacity='0.15'/%3E%3Crect x='42' y='18' width='36' height='28' rx='3' fill='%23667eea' opacity='0.3'/%3E%3Ccircle cx='52' cy='28' r='6' fill='%23667eea' opacity='0.2'/%3E%3Ctext x='60' y='62' text-anchor='middle' font-family='Arial' font-size='10' fill='%23667eea' opacity='0.5'%3E暂无封面%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user']),
    totalSpent() {
      return this.purchases.reduce((sum, p) => sum + parseFloat(p.amount || 0), 0).toFixed(2)
    }
  },
  created() {
    this.loadPurchases()
  },
  methods: {
    async loadPurchases() {
      this.loading = true
      try {
        const res = await purchaseApi.listByUser(this.user.id, {
          page: this.page,
          size: this.pageSize
        })
        this.purchases = res.data.list || []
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
.my-purchases-page {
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
    
    &::after {
      content: '';
      position: absolute;
      bottom: -60%;
      left: 10%;
      width: 200px;
      height: 200px;
      background: rgba(255, 255, 255, 0.04);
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
          letter-spacing: 0.5px;
        }
        
        p {
          font-size: 14px;
          opacity: 0.85;
        }
      }
    }
    
    .header-stats {
      display: flex;
      align-items: center;
      gap: 24px;
      position: relative;
      z-index: 1;
      
      .stat-item {
        text-align: center;
        
        .stat-num {
          display: block;
          font-size: 22px;
          font-weight: 700;
          margin-bottom: 2px;
        }
        
        .stat-label {
          font-size: 12px;
          opacity: 0.8;
        }
      }
      
      .stat-divider {
        width: 1px;
        height: 36px;
        background: rgba(255, 255, 255, 0.25);
      }
    }
  }
  
  .purchases-list {
    background: #fff;
    border-radius: 20px;
    padding: 8px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
    min-height: 200px;
  }
  
  .purchase-card {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 18px 20px;
    border-radius: 14px;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    animation: fadeInUp 0.4s ease-out both;
    
    &:hover {
      background: linear-gradient(135deg, #f8f9ff 0%, #f3f0ff 100%);
      transform: translateX(4px);
      
      .cover-wrapper .cover-overlay {
        opacity: 1;
      }
    }
    
    & + .purchase-card {
      border-top: 1px solid #f5f5f8;
    }
    
    .cover-wrapper {
      position: relative;
      flex-shrink: 0;
      border-radius: 12px;
      overflow: hidden;
      
      .cover {
        width: 130px;
        height: 78px;
        object-fit: cover;
        display: block;
      }
      
      .cover-overlay {
        position: absolute;
        inset: 0;
        background: rgba(102, 126, 234, 0.4);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s;
        
        i {
          font-size: 28px;
          color: #fff;
        }
      }
    }
    
    .purchase-info {
      flex: 1;
      min-width: 0;
      
      h3 {
        font-size: 15px;
        font-weight: 600;
        color: #1a1a2e;
        margin-bottom: 10px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      
      .purchase-meta {
        display: flex;
        gap: 20px;
        
        .meta-item {
          font-size: 13px;
          color: #999;
          display: flex;
          align-items: center;
          gap: 4px;
          
          i {
            font-size: 14px;
          }
          
          &.price {
            color: #667eea;
            font-weight: 600;
          }
        }
      }
    }
    
    .purchase-action {
      flex-shrink: 0;
      
      .el-button {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        
        &:hover {
          opacity: 0.9;
          transform: scale(1.02);
        }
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
          animation-delay: 0s;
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
      font-size: 14px;
      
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
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

@media (max-width: 768px) {
  .my-purchases-page {
    .page-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 20px;
      padding: 24px;
      
      .header-stats {
        width: 100%;
        justify-content: center;
      }
    }
    
    .purchase-card {
      flex-wrap: wrap;
      
      .cover-wrapper .cover {
        width: 100px;
        height: 60px;
      }
      
      .purchase-action {
        width: 100%;
        
        .el-button {
          width: 100%;
        }
      }
    }
  }
}
</style>
