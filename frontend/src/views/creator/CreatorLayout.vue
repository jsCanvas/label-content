<template>
  <div class="creator-layout">
    <el-container>
      <el-aside width="220px">
        <div class="sidebar">
          <div class="sidebar-header">
            <router-link to="/" class="brand">
              <i class="el-icon-video-camera-solid"></i>
              <span>创作者中心</span>
            </router-link>
          </div>
          
          <el-menu 
            :default-active="$route.path" 
            router
            background-color="#1a1a2e"
            text-color="#a0a0b0"
            active-text-color="#fff"
          >
            <el-menu-item index="/creator/dashboard">
              <i class="el-icon-data-analysis"></i>
              <span>数据看板</span>
            </el-menu-item>
            <el-menu-item index="/creator/works">
              <i class="el-icon-document"></i>
              <span>我的作品</span>
            </el-menu-item>
            <el-menu-item index="/creator/work/create">
              <i class="el-icon-edit"></i>
              <span>发布作品</span>
            </el-menu-item>
            <el-menu-item index="/creator/fans">
              <i class="el-icon-user"></i>
              <span>粉丝管理</span>
            </el-menu-item>
            <el-menu-item index="/creator/income">
              <i class="el-icon-money"></i>
              <span>收入明细</span>
            </el-menu-item>
          </el-menu>
          
          <div class="sidebar-footer">
            <el-button type="text" @click="$router.push('/')">
              <i class="el-icon-back"></i> 返回首页
            </el-button>
          </div>
        </div>
      </el-aside>
      
      <el-main>
        <div class="main-content">
          <div v-if="creatorLoading" v-loading="true" style="min-height: 200px"></div>
          <router-view v-else />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { creatorApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'CreatorLayout',
  data() {
    return {
      creatorLoading: false
    }
  },
  computed: {
    ...mapState(['user', 'creator'])
  },
  async created() {
    // 进入创作者中心时，确保 creator 数据已加载
    if (!this.creator && this.user) {
      this.creatorLoading = true
      try {
        const res = await creatorApi.getByUserId(this.user.id)
        if (res.data) {
          this.$store.dispatch('setCreator', res.data)
        }
      } catch (e) {
        console.error('获取创作者信息失败:', e)
      } finally {
        this.creatorLoading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.creator-layout {
  min-height: 100vh;
  background: #f5f7fa;
  
  .el-container {
    min-height: 100vh;
  }
  
  .el-aside {
    background: #1a1a2e;
  }
  
  .sidebar {
    height: 100%;
    display: flex;
    flex-direction: column;
    
    .sidebar-header {
      padding: 20px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      
      .brand {
        display: flex;
        align-items: center;
        gap: 8px;
        color: #fff;
        font-size: 18px;
        font-weight: 600;
        
        i {
          font-size: 24px;
          color: #667eea;
        }
      }
    }
    
    .el-menu {
      border-right: none;
      flex: 1;
      
      .el-menu-item {
        &.is-active {
          background: linear-gradient(90deg, #667eea 0%, transparent 100%) !important;
        }
        
        &:hover {
          background: rgba(255, 255, 255, 0.05) !important;
        }
        
        i {
          margin-right: 8px;
        }
      }
    }
    
    .sidebar-footer {
      padding: 20px;
      border-top: 1px solid rgba(255, 255, 255, 0.1);
      
      .el-button {
        color: #a0a0b0;
        
        &:hover {
          color: #fff;
        }
      }
    }
  }
  
  .el-main {
    padding: 24px;
  }
  
  .main-content {
    max-width: 1200px;
    margin: 0 auto;
  }
}
</style>
