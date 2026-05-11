<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="brand">
          <i class="el-icon-video-camera-solid"></i>
          <h1>创作者平台</h1>
        </div>
        <p>发现创作的无限可能，连接每一位创作者与粉丝</p>
      </div>
      
      <div class="login-right">
        <div class="login-form-container">
          <h2>欢迎回来</h2>
          <p class="subtitle">登录你的账号继续使用</p>
          
          <el-form ref="form" :model="form" :rules="rules" @submit.native.prevent="handleLogin">
            <el-form-item prop="username">
              <el-input 
                v-model="form.username" 
                prefix-icon="el-icon-user"
                placeholder="请输入用户名"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="form.password" 
                type="password"
                prefix-icon="el-icon-lock"
                placeholder="请输入密码"
                size="large"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                :loading="loading"
                class="login-btn"
                native-type="submit"
              >
                登录
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { userApi } from '@/api'

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    fillTestAccount(username) {
      this.form.username = username
      this.form.password = '123456'
    },
    async handleLogin() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }
      
      this.loading = true
      try {
        const res = await userApi.login(this.form)
        await this.$store.dispatch('login', res.data)
        
        this.$message.success('登录成功')
        
        const redirect = this.$route.query.redirect || '/'
        this.$router.push(redirect)
      } catch (error) {
        console.error('登录失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-container {
  display: flex;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  max-width: 900px;
  width: 100%;
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: #fff;
  
  .brand {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 24px;
    
    i {
      font-size: 40px;
    }
    
    h1 {
      font-size: 28px;
      font-weight: 600;
    }
  }
  
  p {
    font-size: 16px;
    line-height: 1.6;
    opacity: 0.9;
  }
}

.login-right {
  flex: 1;
  padding: 60px 40px;
  display: flex;
  align-items: center;
  
  .login-form-container {
    width: 100%;
    max-width: 360px;
    margin: 0 auto;
    
    h2 {
      font-size: 28px;
      font-weight: 600;
      color: #333;
      margin-bottom: 8px;
    }
    
    .subtitle {
      color: #999;
      margin-bottom: 32px;
    }
    
    .login-btn {
      width: 100%;
      height: 48px;
      font-size: 16px;
      border-radius: 8px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      
      &:hover {
        opacity: 0.9;
      }
    }
    
    .login-footer {
      text-align: center;
      margin-top: 24px;
      color: #999;
      
      a {
        color: #667eea;
        margin-left: 8px;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
    
    .test-accounts {
      margin-top: 32px;
      padding-top: 24px;
      border-top: 1px dashed #eee;
      
      p {
        font-size: 12px;
        color: #999;
        margin-bottom: 12px;
      }
      
      .el-tag {
        margin-right: 8px;
        margin-bottom: 8px;
        cursor: pointer;
        
        &:hover {
          opacity: 0.8;
        }
      }
      
      .hint {
        margin-top: 8px;
        font-size: 12px;
        color: #999;
      }
    }
  }
}

@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
  }
  
  .login-left {
    padding: 40px 24px;
    
    .brand h1 {
      font-size: 22px;
    }
    
    p {
      font-size: 14px;
    }
  }
  
  .login-right {
    padding: 40px 24px;
  }
}
</style>
