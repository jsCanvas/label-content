<template>
  <div class="home">
    <!-- Hero区域 -->
    <section class="hero">
      <div class="hero-content">
        <h1>发现创作的无限可能</h1>
        <p>加入创作者平台，分享你的创意，连接你的粉丝</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="$router.push('/creators')">
            探索创作者
          </el-button>
          <el-button size="large" round @click="$router.push('/apply-creator')">
            成为创作者
          </el-button>
        </div>
      </div>
    </section>
    
    <!-- 热门创作者 -->
    <section class="section">
      <div class="section-header">
        <h2>热门创作者</h2>
        <router-link to="/creators" class="view-all">查看全部 →</router-link>
      </div>
      <div class="creator-grid" v-loading="loadingCreators">
        <div 
          v-for="creator in popularCreators" 
          :key="creator.id" 
          class="creator-card"
          @click="$router.push(`/creators/${creator.id}`)"
        >
          <el-avatar :size="72" :src="creator.user?.avatar || defaultAvatar">
            {{ creator.user?.nickname?.charAt(0) || 'C' }}
          </el-avatar>
          <h3>{{ creator.user?.nickname || '创作者' }}</h3>
          <p class="category">{{ creator.category || '未分类' }}</p>
          <p class="intro">{{ creator.introduction || '这个创作者很神秘~' }}</p>
          <div class="stats">
            <span><i class="el-icon-user"></i> {{ creator.fansCount || 0 }} 粉丝</span>
            <span><i class="el-icon-document"></i> {{ creator.worksCount || 0 }} 作品</span>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 最新作品 -->
    <section class="section">
      <div class="section-header">
        <h2>最新作品</h2>
        <router-link to="/works" class="view-all">查看全部 →</router-link>
      </div>
      <div class="works-grid" v-loading="loadingWorks">
        <div 
          v-for="work in latestWorks" 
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
          </div>
          <div class="work-info">
            <h3>{{ work.title }}</h3>
            <div class="work-meta">
              <div class="author">
                <el-avatar :size="24" :src="work.creatorUser?.avatar || defaultAvatar">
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
    </section>
    
    <!-- 热门作品 -->
    <section class="section">
      <div class="section-header">
        <h2>热门作品</h2>
        <router-link to="/works?sort=popular" class="view-all">查看全部 →</router-link>
      </div>
      <div class="works-grid" v-loading="loadingPopular">
        <div 
          v-for="work in popularWorks" 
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
          </div>
          <div class="work-info">
            <h3>{{ work.title }}</h3>
            <div class="work-meta">
              <div class="author">
                <el-avatar :size="24" :src="work.creatorUser?.avatar || defaultAvatar">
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
    </section>
  </div>
</template>

<script>
import { creatorApi, workApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'Home',
  data() {
    return {
      popularCreators: [],
      latestWorks: [],
      popularWorks: [],
      loadingCreators: false,
      loadingWorks: false,
      loadingPopular: false,
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e5e7eb'/%3E%3Ccircle cx='50' cy='35' r='18' fill='%239ca3af'/%3E%3Cellipse cx='50' cy='85' rx='30' ry='25' fill='%239ca3af'/%3E%3Ctext x='50' y='50' font-size='24' fill='%236b7280' text-anchor='middle' dominant-baseline='middle'%3E头像%3C/text%3E%3C/svg%3E",
      defaultCover: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='400' height='225' viewBox='0 0 400 225'%3E%3Crect width='400' height='225' fill='%23f3f4f6'/%3E%3Crect x='155' y='60' width='90' height='70' rx='4' fill='%23d1d5db'/%3E%3Ccircle cx='175' cy='80' r='10' fill='%23f3f4f6'/%3E%3Cpolygon points='245,130 155,130 175,105 195,115 225,85' fill='%239ca3af'/%3E%3Ctext x='200' y='165' font-size='16' fill='%236b7280' text-anchor='middle'%3ENo Cover%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user'])
  },
  created() {
    this.loadData()
  },
  methods: {
    isOwnWork(work) {
      return !!(this.user && work && work.creatorUser && this.user.id === work.creatorUser.id)
    },
    async loadData() {
      this.loadingCreators = true
      this.loadingWorks = true
      this.loadingPopular = true
      
      try {
        const [creatorsRes, latestRes, popularRes] = await Promise.all([
          creatorApi.popular(6),
          workApi.latest(8),
          workApi.popular(8)
        ])
        
        this.popularCreators = creatorsRes.data || []
        this.latestWorks = latestRes.data || []
        this.popularWorks = popularRes.data || []
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        this.loadingCreators = false
        this.loadingWorks = false
        this.loadingPopular = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.home {
  .hero {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 16px;
    padding: 80px 40px;
    text-align: center;
    color: #fff;
    margin-bottom: 48px;
    
    h1 {
      font-size: 42px;
      font-weight: 700;
      margin-bottom: 16px;
    }
    
    p {
      font-size: 18px;
      opacity: 0.9;
      margin-bottom: 32px;
    }
    
    .hero-actions {
      display: flex;
      justify-content: center;
      gap: 16px;
    }
  }
  
  .section {
    margin-bottom: 48px;
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
      
      h2 {
        font-size: 22px;
        font-weight: 600;
        color: #1a1a2e;
      }
      
      .view-all {
        color: #667eea;
        font-size: 14px;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
  }
  
  .creator-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 24px;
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
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 22px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
    
    h3 {
      font-size: 16px;
      margin: 12px 0 4px;
      color: #333;
    }
    
    .category {
      font-size: 12px;
      color: #667eea;
      margin-bottom: 8px;
    }
    
    .intro {
      font-size: 13px;
      color: #999;
      margin-bottom: 12px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    
    .stats {
      display: flex;
      justify-content: center;
      gap: 16px;
      font-size: 12px;
      color: #666;
      
      i {
        margin-right: 4px;
      }
    }
  }
  
  .works-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 24px;
  }
  
  .work-card {
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    cursor: pointer;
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
      
      .paid-tag,
      .own-tag {
        position: absolute;
        top: 12px;
        right: 12px;
        padding: 4px 10px;
        border-radius: 12px;
        font-size: 12px;
      }

      .paid-tag {
        background: rgba(0, 0, 0, 0.7);
        color: #ffd700;
      }

      .own-tag {
        background: rgba(102, 126, 234, 0.92);
        color: #fff;
      }
    }
    
    .work-info {
      padding: 16px;
      
      h3 {
        font-size: 15px;
        color: #333;
        margin-bottom: 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .work-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        .author {
          display: flex;
          align-items: center;
          gap: 8px;
          
          span {
            font-size: 13px;
            color: #666;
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
}

@media (max-width: 768px) {
  .home {
    .hero {
      padding: 48px 24px;
      
      h1 {
        font-size: 28px;
      }
      
      p {
        font-size: 14px;
      }
      
      .hero-actions {
        flex-direction: column;
      }
    }
    
    .creator-grid {
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
    }
    
    .works-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
