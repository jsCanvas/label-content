<template>
  <div class="income-page">
    <div class="page-header">
      <h1>收入明细</h1>
    </div>
    
    <el-tabs v-model="activeTab" @tab-click="handleTabChange">
      <el-tab-pane label="打赏收入" name="tips">
        <el-table :data="tips" v-loading="loading" style="width: 100%">
          <el-table-column label="打赏用户" min-width="150">
            <template slot-scope="{ row }">
              <div class="user-info">
                <el-avatar :size="32" :src="row.user?.avatar || defaultAvatar">
                  {{ row.user?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <span>{{ row.user?.nickname || '用户' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="关联作品" min-width="200">
            <template slot-scope="{ row }">
              {{ row.work?.title || '无' }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="100">
            <template slot-scope="{ row }">
              <span class="amount">+¥{{ row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="留言" min-width="150" />
          <el-table-column prop="createdAt" label="时间" width="160">
            <template slot-scope="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination" v-if="tipsTotal > pageSize">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="tipsTotal"
            :page-size="pageSize"
            :current-page.sync="tipsPage"
            @current-change="loadTips"
          />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="付费内容收入" name="purchases">
        <el-table :data="purchases" v-loading="loading" style="width: 100%">
          <el-table-column label="购买用户" min-width="150">
            <template slot-scope="{ row }">
              <div class="user-info">
                <el-avatar :size="32" :src="row.user?.avatar || defaultAvatar">
                  {{ row.user?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <span>{{ row.user?.nickname || '用户' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="购买作品" min-width="200">
            <template slot-scope="{ row }">
              {{ row.work?.title || '未知作品' }}
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="100">
            <template slot-scope="{ row }">
              <span class="amount">+¥{{ row.amount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="160">
            <template slot-scope="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { tipApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'Income',
  data() {
    return {
      activeTab: 'tips',
      tips: [],
      purchases: [],
      loading: false,
      tipsPage: 1,
      purchasesPage: 1,
      pageSize: 10,
      tipsTotal: 0,
      purchasesTotal: 0,
      // SVG头像占位符 - 用户图标
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3Ctext x='50' y='50' text-anchor='middle' dominant-baseline='middle' font-family='Arial' font-size='24' fill='%23999'%3E头像%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['creator'])
  },
  created() {
    this.loadTips()
  },
  methods: {
    handleTabChange(tab) {
      if (tab.name === 'tips') {
        this.loadTips()
      } else {
        this.loadPurchases()
      }
    },
    async loadTips() {
      if (!this.creator) return
      
      this.loading = true
      try {
        const res = await tipApi.listByCreator(this.creator.id, {
          page: this.tipsPage,
          size: this.pageSize
        })
        this.tips = res.data.list || []
        this.tipsTotal = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadPurchases() {
      // 这里可以添加购买记录API
      this.purchases = []
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    }
  }
}
</script>

<style lang="scss" scoped>
.income-page {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .page-header {
    margin-bottom: 24px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 14px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
  }
  
  .amount {
    color: #67c23a;
    font-weight: 600;
  }
  
  .pagination {
    display: flex;
    justify-content: flex-end;
    margin-top: 24px;
  }
}
</style>
