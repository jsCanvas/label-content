<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="220px">
        <div class="sidebar">
          <div class="sidebar-header">
            <router-link to="/" class="brand">
              <i class="el-icon-setting"></i>
              <span>管理后台</span>
            </router-link>
          </div>
          
          <el-menu 
            :default-active="$route.path" 
            router
            background-color="#1a1a2e"
            text-color="#a0a0b0"
            active-text-color="#fff"
          >
            <el-menu-item index="/admin">
              <i class="el-icon-data-analysis"></i>
              <span>数据概览</span>
            </el-menu-item>
            <el-menu-item index="/admin/users">
              <i class="el-icon-user"></i>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/creators">
              <i class="el-icon-user-solid"></i>
              <span>创作者审核</span>
            </el-menu-item>
            <el-menu-item index="/admin/works">
              <i class="el-icon-document"></i>
              <span>作品管理</span>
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
          <router-view />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'AdminLayout'
}
</script>

<style lang="scss" scoped>
.admin-layout {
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
          color: #f56c6c;
        }
      }
    }
    
    .el-menu {
      border-right: none;
      flex: 1;
      
      .el-menu-item {
        &.is-active {
          background: linear-gradient(90deg, #f56c6c 0%, transparent 100%) !important;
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
    max-width: 1400px;
    margin: 0 auto;
  }
}
</style>
