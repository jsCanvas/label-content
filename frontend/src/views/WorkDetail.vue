<template>
  <div class="work-detail" v-loading="loading">
    <template v-if="work">
      <div class="work-main">
        <!-- 作品内容 -->
        <div class="work-content-card">
          <div class="work-header">
            <h1>{{ work.title }}</h1>
            <div class="work-meta">
              <div class="author" @click="$router.push(`/creators/${work.creatorId}`)">
                <el-avatar :size="40" :src="work.creatorUser?.avatar || defaultAvatar">
                  {{ work.creatorUser?.nickname?.charAt(0) || 'C' }}
                </el-avatar>
                <div class="author-info">
                  <span class="name">{{ work.creatorUser?.nickname || '匿名' }}</span>
                  <span class="time">{{ formatTime(work.createdAt) }}</span>
                </div>
              </div>
              <div class="stats">
                <span><i class="el-icon-view"></i> {{ work.viewCount || 0 }}</span>
                <span><i class="el-icon-star-off"></i> {{ work.likeCount || 0 }}</span>
                <span><i class="el-icon-chat-dot-square"></i> {{ work.commentCount || 0 }}</span>
              </div>
            </div>
          </div>
          
          <!-- 付费内容提示 -->
          <div v-if="work.isPaid && !canView" class="paid-notice">
            <div class="paid-content">
              <i class="el-icon-lock"></i>
              <h3>付费内容</h3>
              <p>解锁后可查看完整内容</p>
              <div class="price">¥{{ work.price }}</div>
              <el-button type="primary" size="large" @click="handlePurchase" :loading="purchaseLoading">
                立即解锁
              </el-button>
            </div>
          </div>
          
          <!-- 作品正文 -->
          <div v-else class="work-body">
            <img v-if="work.coverUrl" :src="work.coverUrl" class="cover-image" :alt="work.title">
            <div class="content" v-html="formatContent(work.content)"></div>
          </div>
          
          <!-- 操作栏 -->
          <div class="work-actions">
            <el-button 
              :type="work.isLiked ? 'danger' : 'default'" 
              round
              @click="handleLike"
            >
              <i :class="work.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
              {{ work.isLiked ? '已点赞' : '点赞' }} ({{ work.likeCount || 0 }})
            </el-button>
            <el-button round @click="showTipDialog = true">
              <i class="el-icon-present"></i> 打赏
            </el-button>
            <el-button round @click="shareWork">
              <i class="el-icon-share"></i> 分享
            </el-button>
          </div>
        </div>
        
        <!-- 评论区 -->
        <div class="comments-section">
          <h2>评论 ({{ commentsTotal }})</h2>
          
          <!-- 发表评论 -->
          <div class="comment-input">
            <div v-if="replyTo" class="reply-banner">
              <span>正在回复：{{ replyTo.user?.nickname || '匿名用户' }}</span>
              <el-button type="text" @click="cancelReply">取消回复</el-button>
            </div>
            <el-input 
              ref="commentInput"
              v-model="commentContent" 
              type="textarea" 
              :rows="3"
              :placeholder="replyTo ? `回复 ${replyTo.user?.nickname || '匿名用户'}...` : '说点什么...'"
              maxlength="500"
              show-word-limit
            />
            <el-button type="primary" @click="submitComment" :loading="commentLoading">
              {{ replyTo ? '发送回复' : '发表评论' }}
            </el-button>
          </div>
          
          <!-- 评论列表 -->
          <div class="comments-list" v-loading="commentsLoading">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <el-avatar :size="40" :src="comment.user?.avatar || defaultAvatar">
                {{ comment.user?.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="username">{{ comment.user?.nickname || '匿名用户' }}</span>
                  <span class="time">{{ formatTime(comment.createdAt) }}</span>
                </div>
                <p class="comment-text">{{ comment.content }}</p>
                <div class="comment-actions">
                  <span @click="handleCommentLike(comment)">
                    <i :class="comment.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
                    {{ comment.likeCount || 0 }}
                  </span>
                  <span @click="startReply(comment)">
                    <i class="el-icon-chat-dot-round"></i> 回复
                  </span>
                </div>
                
                <!-- 回复列表 -->
                <div v-if="comment.replies && comment.replies.length" class="replies">
                  <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                    <el-avatar :size="28" :src="reply.user?.avatar || defaultAvatar">
                      {{ reply.user?.nickname?.charAt(0) || 'U' }}
                    </el-avatar>
                    <div class="reply-content">
                      <div class="reply-main">
                        <span class="username">{{ reply.user?.nickname || '匿名用户' }}</span>
                        <span class="reply-text">{{ reply.content }}</span>
                      </div>
                      <div class="reply-actions">
                        <span @click="startReply(reply, comment)">
                          <i class="el-icon-chat-dot-round"></i> 回复
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="!commentsLoading && comments.length === 0" class="empty-state">
            <p class="empty-text">暂无评论，快来抢沙发吧~</p>
          </div>
          
          <div class="pagination" v-if="commentsTotal > commentsPageSize">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="commentsTotal"
              :page-size="commentsPageSize"
              :current-page.sync="commentsPage"
              @current-change="loadComments"
            />
          </div>
        </div>
      </div>
      
      <!-- 侧边栏 -->
      <div class="work-sidebar">
        <div class="sidebar-card creator-card">
          <h3>创作者</h3>
          <div class="creator-info" @click="$router.push(`/creators/${work.creatorId}`)">
            <el-avatar :size="60" :src="work.creatorUser?.avatar || defaultAvatar">
              {{ work.creatorUser?.nickname?.charAt(0) || 'C' }}
            </el-avatar>
            <div class="info">
              <span class="name">{{ work.creatorUser?.nickname || '匿名' }}</span>
              <span class="category">{{ work.creator?.category || '创作者' }}</span>
            </div>
          </div>
          <p class="intro">{{ work.creator?.introduction || '这个创作者很神秘~' }}</p>
          <el-button type="primary" round block @click="$router.push(`/creators/${work.creatorId}`)">
            查看主页
          </el-button>
        </div>
      </div>
    </template>
    
    <!-- 打赏弹窗 -->
    <el-dialog title="打赏作者" :visible.sync="showTipDialog" width="400px">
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
        <el-input v-model="tipAmount" type="number" placeholder="自定义金额" :min="1">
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
        <el-button type="primary" :loading="tipLoading" @click="handleTip">确认打赏</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { workApi, commentApi, likeApi, purchaseApi, tipApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'WorkDetail',
  data() {
    return {
      work: null,
      comments: [],
      loading: false,
      commentsLoading: false,
      commentLoading: false,
      purchaseLoading: false,
      tipLoading: false,
      commentsPage: 1,
      commentsPageSize: 10,
      commentsTotal: 0,
      commentContent: '',
      replyTo: null,
      replyParent: null,
      showTipDialog: false,
      tipAmount: 10,
      tipMessage: '',
      tipAmounts: [5, 10, 20, 50, 100],
      // SVG头像占位符 - 用户图标
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3Ctext x='50' y='50' text-anchor='middle' dominant-baseline='middle' font-family='Arial' font-size='24' fill='%23999'%3E头像%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user']),
    workId() {
      return this.$route.params.id
    },
    canView() {
      if (!this.work.isPaid) return true
      if (this.work.isPurchased) return true
      // 创作者本人可以查看
      if (this.user && this.work.creatorUser && this.work.creatorUser.id === this.user.id) return true
      return false
    }
  },
  watch: {
    workId: {
      immediate: true,
      handler() {
        this.loadWork()
        this.loadComments()
      }
    }
  },
  methods: {
    async loadWork() {
      this.loading = true
      try {
        const res = await workApi.getById(this.workId)
        this.work = res.data
      } catch (error) {
        console.error('加载作品失败:', error)
        this.$message.error('作品不存在')
        this.$router.push('/works')
      } finally {
        this.loading = false
      }
    },
    async loadComments() {
      this.commentsLoading = true
      try {
        const res = await commentApi.listByWork(this.workId, {
          page: this.commentsPage,
          size: this.commentsPageSize
        })
        this.comments = res.data.list || []
        this.commentsTotal = res.data.total || 0
      } catch (error) {
        console.error('加载评论失败:', error)
      } finally {
        this.commentsLoading = false
      }
    },
    async handleLike() {
      if (!this.user) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      try {
        const res = await likeApi.toggle(this.work.id, 1)
        this.work.isLiked = res.data
        this.work.likeCount += res.data ? 1 : -1
      } catch (error) {
        console.error('操作失败:', error)
      }
    },
    async handleCommentLike(comment) {
      if (!this.user) {
        this.$message.warning('请先登录')
        return
      }
      
      try {
        const res = await likeApi.toggle(comment.id, 2)
        comment.isLiked = res.data
        comment.likeCount += res.data ? 1 : -1
      } catch (error) {
        console.error('操作失败:', error)
      }
    },
    async submitComment() {
      if (!this.user) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      if (!this.commentContent.trim()) {
        this.$message.warning('请输入评论内容')
        return
      }
      
      this.commentLoading = true
      try {
        await commentApi.create({
          workId: parseInt(this.workId),
          parentId: this.replyParent?.id || 0,
          content: this.commentContent
        })
        this.$message.success('评论成功')
        this.commentContent = ''
        this.replyTo = null
        this.replyParent = null
        this.loadComments()
        this.work.commentCount++
      } catch (error) {
        console.error('评论失败:', error)
      } finally {
        this.commentLoading = false
      }
    },
    startReply(comment, parentComment = null) {
      this.replyTo = comment
      this.replyParent = parentComment || comment
      this.$nextTick(() => {
        this.focusCommentInput()
      })
    },
    cancelReply() {
      this.replyTo = null
      this.replyParent = null
    },
    focusCommentInput() {
      const input = this.$refs.commentInput
      if (!input || !input.$el) return

      input.$el.scrollIntoView({ behavior: 'smooth', block: 'center' })

      const textarea = input.$el.querySelector('textarea')
      if (textarea) {
        textarea.focus()
      } else if (typeof input.focus === 'function') {
        input.focus()
      }
    },
    async handlePurchase() {
      if (!this.user) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      this.$confirm(`确定花费 ¥${this.work.price} 解锁该内容吗？`, '确认购买', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async () => {
        this.purchaseLoading = true
        try {
          await purchaseApi.purchase(this.work.id)
          this.$message.success('购买成功')
          this.work.isPurchased = true
          this.$store.dispatch('updateBalance', -this.work.price)
        } catch (error) {
          console.error('购买失败:', error)
        } finally {
          this.purchaseLoading = false
        }
      }).catch(() => {})
    },
    async handleTip() {
      if (!this.user) {
        this.$message.warning('请先登录')
        return
      }
      
      if (!this.tipAmount || this.tipAmount <= 0) {
        this.$message.warning('请输入有效金额')
        return
      }
      
      this.tipLoading = true
      try {
        await tipApi.tip({
          creatorId: this.work.creatorId,
          workId: parseInt(this.workId),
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
    },
    shareWork() {
      const url = window.location.href
      navigator.clipboard.writeText(url).then(() => {
        this.$message.success('链接已复制到剪贴板')
      }).catch(() => {
        this.$message.info('请手动复制链接分享')
      })
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br>')
    }
  }
}
</script>

<style lang="scss" scoped>
.work-detail {
  display: flex;
  gap: 24px;
  
  .work-main {
    flex: 1;
    min-width: 0;
  }
  
  .work-sidebar {
    width: 320px;
    flex-shrink: 0;
  }
}

.work-content-card {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .work-header {
    margin-bottom: 24px;
    
    h1 {
      font-size: 24px;
      font-weight: 600;
      color: #333;
      margin-bottom: 16px;
    }
    
    .work-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .author {
        display: flex;
        align-items: center;
        gap: 12px;
        cursor: pointer;
        
        .author-info {
          display: flex;
          flex-direction: column;
          
          .name {
            font-weight: 500;
            color: #333;
          }
          
          .time {
            font-size: 12px;
            color: #999;
          }
        }
        
        &:hover .name {
          color: #667eea;
        }
      }
      
      .stats {
        display: flex;
        gap: 16px;
        font-size: 13px;
        color: #999;
        
        i {
          margin-right: 4px;
        }
      }
    }
  }
  
  .paid-notice {
    background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
    border-radius: 12px;
    padding: 60px 20px;
    text-align: center;
    
    .paid-content {
      i {
        font-size: 48px;
        color: #667eea;
        margin-bottom: 16px;
      }
      
      h3 {
        font-size: 20px;
        margin-bottom: 8px;
      }
      
      p {
        color: #666;
        margin-bottom: 16px;
      }
      
      .price {
        font-size: 32px;
        font-weight: 700;
        color: #f56c6c;
        margin-bottom: 24px;
      }
    }
  }
  
  .work-body {
    .cover-image {
      width: 100%;
      max-height: 400px;
      object-fit: cover;
      border-radius: 12px;
      margin-bottom: 24px;
    }
    
    .content {
      font-size: 16px;
      line-height: 1.8;
      color: #333;
    }
  }
  
  .work-actions {
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #eee;
    display: flex;
    gap: 12px;
  }
}

.comments-section {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  h2 {
    font-size: 18px;
    margin-bottom: 24px;
  }
  
  .comment-input {
    margin-bottom: 32px;

    .reply-banner {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 12px;
      padding: 10px 14px;
      background: #f5f7ff;
      border: 1px solid #dbe4ff;
      border-radius: 10px;
      color: #667eea;
    }
    
    .el-button {
      margin-top: 12px;
    }
  }
  
  .comment-item {
    display: flex;
    gap: 12px;
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 14px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
    
    .comment-content {
      flex: 1;
      
      .comment-header {
        margin-bottom: 8px;
        
        .username {
          font-weight: 500;
          color: #333;
          margin-right: 12px;
        }
        
        .time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .comment-text {
        color: #666;
        line-height: 1.6;
        margin-bottom: 8px;
      }
      
      .comment-actions {
        display: flex;
        gap: 16px;
        font-size: 12px;
        color: #999;
        
        span {
          cursor: pointer;
          
          &:hover {
            color: #667eea;
          }
          
          i {
            margin-right: 4px;
          }
        }
      }
      
      .replies {
        margin-top: 12px;
        padding-left: 16px;
        border-left: 2px solid #f0f0f0;
        
        .reply-item {
          display: flex;
          gap: 8px;
          padding: 8px 0;
          
          .reply-content {
            flex: 1;

            .reply-main {
              line-height: 1.6;

              .username {
                font-weight: 500;
                color: #667eea;
                margin-right: 8px;
              }
              
              .reply-text {
                color: #666;
              }
            }

            .reply-actions {
              margin-top: 4px;
              font-size: 12px;
              color: #999;

              span {
                cursor: pointer;

                &:hover {
                  color: #667eea;
                }
              }
            }
          }
        }
      }
    }
  }
}

.sidebar-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  h3 {
    font-size: 16px;
    margin-bottom: 16px;
    color: #333;
  }
}

.creator-card {
  .creator-info {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    margin-bottom: 12px;
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 16px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
    
    .info {
      display: flex;
      flex-direction: column;
      
      .name {
        font-weight: 500;
        color: #333;
      }
      
      .category {
        font-size: 12px;
        color: #999;
      }
    }
    
    &:hover .name {
      color: #667eea;
    }
  }
  
  .intro {
    font-size: 13px;
    color: #666;
    margin-bottom: 16px;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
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

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 1024px) {
  .work-detail {
    flex-direction: column;
    
    .work-sidebar {
      width: 100%;
    }
  }
}

@media (max-width: 768px) {
  .work-content-card {
    padding: 20px;
    
    .work-header {
      h1 {
        font-size: 20px;
      }
      
      .work-meta {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;
      }
    }
    
    .work-actions {
      flex-wrap: wrap;
    }
  }
}
</style>
