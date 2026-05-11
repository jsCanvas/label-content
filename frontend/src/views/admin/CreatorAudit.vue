<template>
  <div class="creator-audit-page">
    <div class="page-header">
      <h1>创作者审核</h1>
    </div>
    
    <el-tabs v-model="status" @tab-click="loadCreators">
      <el-tab-pane label="待审核" name="0" />
      <el-tab-pane label="已通过" name="1" />
      <el-tab-pane label="已拒绝" name="2" />
    </el-tabs>
    
    <el-table :data="creators" v-loading="loading" style="width: 100%">
      <el-table-column label="申请人" min-width="150">
        <template slot-scope="{ row }">
          <div class="user-info">
            <el-avatar :size="32" :src="row.user?.avatar || defaultAvatar">
              {{ row.user?.nickname?.charAt(0) || 'U' }}
            </el-avatar>
            <span>{{ row.user?.nickname || '用户' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="realName" label="真实姓名" width="100" />
      <el-table-column prop="category" label="创作领域" width="100" />
      <el-table-column prop="introduction" label="个人简介" min-width="200">
        <template slot-scope="{ row }">
          <el-tooltip :content="row.introduction" placement="top">
            <span class="ellipsis">{{ row.introduction }}</span>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column prop="applyReason" label="申请理由" min-width="150" />
      <el-table-column prop="createdAt" label="申请时间" width="160">
        <template slot-scope="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" v-if="status === '0'">
        <template slot-scope="{ row }">
          <el-button type="text" size="small" style="color: #67c23a" @click="approve(row)">通过</el-button>
          <el-button type="text" size="small" style="color: #f56c6c" @click="showReject(row)">拒绝</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="拒绝原因" width="150" v-if="status === '2'" />
    </el-table>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination background layout="total, prev, pager, next" :total="total" :page-size="pageSize" :current-page.sync="page" @current-change="loadCreators" />
    </div>
    
    <el-dialog title="拒绝申请" :visible.sync="rejectDialogVisible" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <span slot="footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="reject">确认拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { creatorApi } from '@/api'

export default {
  name: 'CreatorAudit',
  data() {
    return {
      creators: [],
      loading: false,
      status: '0',
      page: 1,
      pageSize: 10,
      total: 0,
      rejectDialogVisible: false,
      rejectReason: '',
      currentCreator: null,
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
        const res = await creatorApi.list({ status: parseInt(this.status), page: this.page, size: this.pageSize })
        this.creators = res.data.list || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载失败:', error)
      } finally {
        this.loading = false
      }
    },
    async approve(creator) {
      try {
        await creatorApi.approve(creator.id)
        this.$message.success('已通过审核')
        this.loadCreators()
      } catch (error) {
        console.error('操作失败:', error)
      }
    },
    showReject(creator) {
      this.currentCreator = creator
      this.rejectReason = ''
      this.rejectDialogVisible = true
    },
    async reject() {
      if (!this.rejectReason.trim()) {
        this.$message.warning('请输入拒绝原因')
        return
      }
      try {
        await creatorApi.reject(this.currentCreator.id, this.rejectReason)
        this.$message.success('已拒绝')
        this.rejectDialogVisible = false
        this.loadCreators()
      } catch (error) {
        console.error('操作失败:', error)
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
.creator-audit-page {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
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
  
  .ellipsis {
    display: block;
    max-width: 200px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .pagination { display: flex; justify-content: flex-end; margin-top: 24px; }
}
</style>
