<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-header">
        <router-link to="/" class="brand">
          <i class="el-icon-video-camera-solid"></i>
          <span>创作者平台</span>
        </router-link>
      </div>
      
      <div class="register-form-container">
        <h2>创建新账号</h2>
        <p class="subtitle">加入我们，开启创作之旅</p>
        
        <el-form ref="form" :model="form" :rules="rules" @submit.native.prevent="handleRegister">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              prefix-icon="el-icon-user"
              placeholder="用户名"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="nickname">
            <el-input 
              v-model="form.nickname" 
              prefix-icon="el-icon-postcard"
              placeholder="昵称"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input 
              v-model="form.email" 
              prefix-icon="el-icon-message"
              placeholder="邮箱"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password"
              prefix-icon="el-icon-lock"
              placeholder="密码"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input 
              v-model="form.confirmPassword" 
              type="password"
              prefix-icon="el-icon-lock"
              placeholder="确认密码"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              :loading="loading"
              class="register-btn"
              native-type="submit"
            >
              注册
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { userApi } from '@/api'

export default {
  name: 'Register',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.form.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      form: {
        username: '',
        nickname: '',
        email: '',
        password: '',
        confirmPassword: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        nickname: [
          { required: true, message: '请输入昵称', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  methods: {
    async handleRegister() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }
      
      this.loading = true
      try {
        const { confirmPassword, ...data } = this.form
        await userApi.register(data)
        this.$message.success('注册成功，请登录')
        this.$router.push('/login')
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-container {
  background: #fff;
  border-radius: 20px;
  padding: 48px;
  width: 100%;
  max-width: 440px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.register-header {
  text-align: center;
  margin-bottom: 32px;
  
  .brand {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    color: #667eea;
    font-size: 24px;
    font-weight: 600;
    
    i {
      font-size: 32px;
    }
  }
}

.register-form-container {
  h2 {
    font-size: 24px;
    font-weight: 600;
    color: #333;
    text-align: center;
    margin-bottom: 8px;
  }
  
  .subtitle {
    color: #999;
    text-align: center;
    margin-bottom: 32px;
  }
  
  .register-btn {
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
  
  .register-footer {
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
}

@media (max-width: 768px) {
  .register-container {
    padding: 32px 24px;
  }
}
</style>
