<template>
  <div class="creator-detail" v-loading="loading">
    <template v-if="creator">
      <!-- 创作者信息 -->
      <div class="creator-header">
        <div class="creator-info">
          <el-avatar :size="100" :src="creator.user?.avatar || defaultAvatar">
            {{ creator.user?.nickname?.charAt(0) || 'C' }}
          </el-avatar>
          <div class="info-content">
            <h1>{{ creator.user?.nickname || '创作者' }}</h1>
            <el-tag size="small" v-if="creator.category">{{ creator.category }}</el-tag>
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
              <div class="stat-item">
                <span class="value">¥{{ creator.totalIncome || 0 }}</span>
                <span class="label">收入</span>
              </div>
            </div>
          </div>
        </div>
        <div class="creator-actions">
          <el-button 
            :type="isFollowing ? 'default' : 'primary'" 
            round
            :loading="followLoading"
            @click="toggleFollow"
          >
            <i :class="isFollowing ? 'el-icon-check' : 'el-icon-plus'"></i>
            {{ isFollowing ? '已关注' : '关注' }}
          </el-button>
          <el-button round @click="showTipDialog = true">
            <i class="el-icon-present"></i> 打赏
          </el-button>
        </div>
      </div>
      
      <!-- 作品列表 -->
      <div class="works-section">
        <h2>TA的作品</h2>
        <div class="works-grid" v-loading="worksLoading">
          <div 
            v-for="work in works" 
            :key="work.id" 
            class="work-card"
            @click="$router.push(`/work/${work.id}`)"
          >
            <div class="work-cover">
              <img :src="work.coverUrl || defaultCover" :alt="work.title">
              <span v-if="work.isPaid" class="paid-tag">
                <i class="el-icon-lock"></i> ¥{{ work.price }}
              </span>
            </div>
            <div class="work-info">
              <h3>{{ work.title }}</h3>
              <div class="work-stats">
                <span><i class="el-icon-view"></i> {{ work.viewCount || 0 }}</span>
                <span><i class="el-icon-star-off"></i> {{ work.likeCount || 0 }}</span>
                <span><i class="el-icon-chat-dot-square"></i> {{ work.commentCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="!worksLoading && works.length === 0" class="empty-state">
          <i class="el-icon-document empty-icon"></i>
          <p class="empty-text">暂无作品</p>
        </div>
        
        <div class="pagination" v-if="worksTotal > pageSize">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="worksTotal"
            :page-size="pageSize"
            :current-page.sync="page"
            @current-change="loadWorks"
          />
        </div>
      </div>
    </template>
    
    <!-- 打赏弹窗 -->
    <el-dialog title="打赏创作者" :visible.sync="showTipDialog" width="400px">
      <div class="tip-dialog">
        <div class="tip-amounts">
          <div 
            v-for="amount in tipAmounts" 
            :key="amount"
            :class="['tip-amount', { active: tipAmount === amount }]"
            @click="tipAmount = amount"
          >
            ¥{{ amount }}
          </div>
        </div>
        <el-input 
          v-model="tipAmount" 
          type="number" 
          placeholder="自定义金额"
          :min="1"
        >
          <template slot="prepend">¥</template>
        </el-input>
        <el-input 
          v-model="tipMessage" 
          type="textarea"
          :rows="2"
          placeholder="留言（选填）"
          style="margin-top: 16px"
        />
      </div>
      <span slot="footer">
        <el-button @click="showTipDialog = false">取消</el-button>
        <el-button type="primary" :loading="tipLoading" @click="handleTip">
          确认打赏
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { creatorApi, workApi, followApi, tipApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'CreatorDetail',
  data() {
    return {
      creator: null,
      works: [],
      loading: false,
      worksLoading: false,
      followLoading: false,
      isFollowing: false,
      page: 1,
      pageSize: 12,
      worksTotal: 0,
      showTipDialog: false,
      tipAmount: 10,
      tipMessage: '',
      tipLoading: false,
      tipAmounts: [5, 10, 20, 50, 100],
      // SVG头像占位符 - 用户图标
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3Ctext x='50' y='50' text-anchor='middle' dominant-baseline='middle' font-family='Arial' font-size='24' fill='%23999'%3E头像%3C/text%3E%3C/svg%3E",
      // SVG封面占位符 - 图片图标+文字
      defaultCover: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 400 225'%3E%3Crect width='400' height='225' fill='%23f5f5f5'/%3E%3Crect x='170' y='70' width='60' height='50' rx='4' fill='%23bdbdbd'/%3E%3Ccircle cx='185' cy='85' r='8' fill='%23f5f5f5'/%3E%3Cpolygon points='180,115 195,100 205,110 215,95 225,115' fill='%23f5f5f5'/%3E%3Ctext x='200' y='150' text-anchor='middle' font-family='Arial' font-size='14' fill='%23999'%3E暂无封面%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user']),
    creatorId() {
      return this.$route.params.id
    }
  },
  watch: {
    creatorId: {
      immediate: true,
      handler() {
        this.loadCreator()
        this.loadWorks()
      }
    }
  },
  methods: {
    async loadCreator() {
      this.loading = true
      try {
        const res = await creatorApi.getById(this.creatorId)
        this.creator = res.data
        
        // 检查是否已关注
        if (this.user) {
          const followRes = await followApi.check(this.creatorId)
          this.isFollowing = followRes.data
        }
      } catch (error) {
        console.error('加载创作者失败:', error)
        this.$message.error('创作者不存在')
        this.$router.push('/creators')
      } finally {
        this.loading = false
      }
    },
    async loadWorks() {
      this.worksLoading = true
      try {
        const res = await workApi.list({
          creatorId: this.creatorId,
          status: 1,
          page: this.page,
          size: this.pageSize
        })
        this.works = res.data.list || []
        this.worksTotal = res.data.total || 0
      } catch (error) {
        console.error('加载作品失败:', error)
      } finally {
        this.worksLoading = false
      }
    },
    async toggleFollow() {
      if (!this.user) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      this.followLoading = true
      try {
        if (this.isFollowing) {
          await followApi.unfollow(this.creatorId)
          this.isFollowing = false
          this.creator.fansCount--
          this.$message.success('已取消关注')
        } else {
          await followApi.follow(this.creatorId)
          this.isFollowing = true
          this.creator.fansCount++
          this.$message.success('关注成功')
        }
      } catch (error) {
        console.error('操作失败:', error)
      } finally {
        this.followLoading = false
      }
    },
    async handleTip() {
      if (!this.user) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      if (!this.tipAmount || this.tipAmount <= 0) {
        this.$message.warning('请输入有效金额')
        return
      }
      
      this.tipLoading = true
      try {
        await tipApi.tip({
          creatorId: parseInt(this.creatorId),
          amount: parseFloat(this.tipAmount),
          message: this.tipMessage
        })
        this.$message.success('打赏成功')
        this.showTipDialog = false
        this.tipMessage = ''
        this.$store.dispatch('updateBalance', -this.tipAmount)
      } catch (error) {
        console.error('打赏失败:', error)
      } finally {
        this.tipLoading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.creator-detail {
  .creator-header {
    background: #fff;
    border-radius: 16px;
    padding: 32px;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 32px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    
    .creator-info {
      display: flex;
      gap: 24px;
      
      ::v-deep .el-avatar {
        display: inline-flex !important;
        justify-content: center !important;
        align-items: center !important;
        font-size: 32px !important;
        font-weight: 500 !important;
        color: #fff !important;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
      }
      
      .info-content {
        h1 {
          font-size: 24px;
          font-weight: 600;
          margin-bottom: 8px;
          color: #333;
        }
        
        .el-tag {
          margin-bottom: 12px;
        }
        
        .intro {
          color: #666;
          font-size: 14px;
          max-width: 500px;
          margin-bottom: 16px;
        }
        
        .stats {
          display: flex;
          gap: 32px;
          
          .stat-item {
            .value {
              display: block;
              font-size: 22px;
              font-weight: 600;
              color: #333;
            }
            
            .label {
              font-size: 12px;
              color: #999;
            }
          }
        }
      }
    }
    
    .creator-actions {
      display: flex;
      gap: 12px;
    }
  }
  
  .works-section {
    h2 {
      font-size: 20px;
      font-weight: 600;
      margin-bottom: 24px;
      color: #333;
    }
  }
  
  .works-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 24px;
    min-height: 200px;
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
    }
    
    .work-cover {
      position: relative;
      padding-top: 56.25%;
      
      img {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
      
      .paid-tag {
        position: absolute;
        top: 12px;
        right: 12px;
        background: rgba(0, 0, 0, 0.7);
        color: #ffd700;
        padding: 4px 10px;
        border-radius: 12px;
        font-size: 12px;
      }
    }
    
    .work-info {
      padding: 16px;
      
      h3 {
        font-size: 15px;
        margin-bottom: 12px;
        color: #333;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .work-stats {
        display: flex;
        gap: 16px;
        font-size: 12px;
        color: #999;
        
        i {
          margin-right: 4px;
        }
      }
    }
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 40px;
  }
  
  .tip-dialog {
    .tip-amounts {
      display: flex;
      gap: 12px;
      margin-bottom: 16px;
      flex-wrap: wrap;
      
      .tip-amount {
        padding: 12px 24px;
        border: 1px solid #dcdfe6;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          border-color: #667eea;
          color: #667eea;
        }
        
        &.active {
          background: #667eea;
          border-color: #667eea;
          color: #fff;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .creator-detail {
    .creator-header {
      flex-direction: column;
      gap: 24px;
      
      .creator-info {
        flex-direction: column;
        text-align: center;
        
        .info-content {
          .stats {
            justify-content: center;
          }
        }
      }
      
      .creator-actions {
        width: 100%;
        justify-content: center;
      }
    }
    
    .works-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
