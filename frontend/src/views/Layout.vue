<template>
  <div class="layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <i class="el-icon-video-camera-solid"></i>
          <span>创作者平台</span>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/creators" class="nav-item">创作者</router-link>
          <router-link to="/works" class="nav-item">作品</router-link>
        </nav>
        
        <div class="header-right">
          <template v-if="user">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="36" :src="user.avatar || defaultAvatar">
                  {{ user.nickname ? user.nickname.charAt(0) : 'U' }}
                </el-avatar>
                <span class="user-name">{{ user.nickname || user.username }}</span>
                <i class="el-icon-arrow-down"></i>
              </div>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile">
                  <i class="el-icon-user"></i> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="follows">
                  <i class="el-icon-star-off"></i> 我的关注
                </el-dropdown-item>
                <el-dropdown-item command="purchases">
                  <i class="el-icon-shopping-bag-1"></i> 已购内容
                </el-dropdown-item>
                <el-dropdown-item divided v-if="user.role === 1" command="creator">
                  <i class="el-icon-data-analysis"></i> 创作者中心
                </el-dropdown-item>
                <el-dropdown-item divided v-if="user.role === 0" command="apply">
                  <i class="el-icon-edit"></i> 申请成为创作者
                </el-dropdown-item>
                <el-dropdown-item divided v-if="user.role === 2" command="admin">
                  <i class="el-icon-setting"></i> 管理后台
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <i class="el-icon-switch-button"></i> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="text" @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" size="small" round @click="$router.push('/register')">
              注册
            </el-button>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
    
    <!-- 底部 -->
    <footer class="footer">
      <p>© 2024 创作者平台 - Creator Platform. All rights reserved.</p>
    </footer>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'Layout',
  data() {
    return {
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='100' height='100' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e5e7eb'/%3E%3Ccircle cx='50' cy='35' r='18' fill='%239ca3af'/%3E%3Cellipse cx='50' cy='85' rx='30' ry='25' fill='%239ca3af'/%3E%3Ctext x='50' y='50' font-size='24' fill='%236b7280' text-anchor='middle' dominant-baseline='middle'%3E头像%3C/text%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user'])
  },
  methods: {
    async handleCommand(command) {
      switch (command) {
        case 'profile':
          this.$router.push('/profile')
          break
        case 'follows':
          this.$router.push('/my-follows')
          break
        case 'purchases':
          this.$router.push('/my-purchases')
          break
        case 'creator':
          this.$router.push('/creator/dashboard')
          break
        case 'apply':
          this.$router.push('/apply-creator')
          break
        case 'admin':
          this.$router.push('/admin')
          break
        case 'logout':
          await this.$store.dispatch('logout')
          this.$message.success('已退出登录')
          this.$router.push('/')
          break
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-content {
    max-width: 1400px;
    margin: 0 auto;
    padding: 0 24px;
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: 600;
    color: #667eea;
    cursor: pointer;
    
    i {
      font-size: 28px;
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 32px;
    
    .nav-item {
      color: #666;
      font-size: 15px;
      transition: color 0.3s;
      
      &:hover, &.router-link-active {
        color: #667eea;
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 4px 8px;
    border-radius: 20px;
    transition: background 0.3s;
    
    &:hover {
      background: #f5f7fa;
    }
    
    ::v-deep .el-avatar {
      display: inline-flex !important;
      justify-content: center !important;
      align-items: center !important;
      font-size: 14px !important;
      font-weight: 500 !important;
      color: #fff !important;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
    }
    
    .user-name {
      font-size: 14px;
      color: #333;
      max-width: 100px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

.footer {
  background: #fff;
  padding: 24px;
  text-align: center;
  color: #999;
  font-size: 13px;
  margin-top: auto;
}

@media (max-width: 768px) {
  .header {
    .header-content {
      padding: 0 16px;
    }
    
    .nav-menu {
      display: none;
    }
    
    .user-info .user-name {
      display: none;
    }
  }
  
  .main-content {
    padding: 16px;
  }
}
</style>
