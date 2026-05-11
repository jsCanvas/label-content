<template>
  <div class="profile-page" v-loading="loading">
    <!-- 个人资料头部 -->
    <div class="profile-banner">
      <div class="banner-bg"></div>
      <div class="banner-content">
        <div class="avatar-section">
          <el-avatar :size="96" :src="user?.avatar || defaultAvatar">
            {{ user?.nickname?.charAt(0) || 'U' }}
          </el-avatar>
        </div>
        <div class="user-section">
          <h1>{{ user?.nickname || user?.username }}</h1>
          <p class="user-email">{{ user?.email || '未设置邮箱' }}</p>
        </div>
        <div class="balance-section">
          <div class="balance-card">
            <div class="balance-info">
              <span class="balance-label">账户余额</span>
              <span class="balance-amount">¥{{ parseFloat(user?.balance || 0).toFixed(2) }}</span>
            </div>
            <el-button class="recharge-btn" size="small" round @click="showRechargeDialog = true">
              <i class="el-icon-coin"></i> 充值
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 内容区 -->
    <div class="profile-content">
      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane label="个人资料" name="info">
          <div class="form-section">
            <h3 class="section-title">
              <i class="el-icon-user"></i> 基本信息
            </h3>
            <el-form :model="form" label-width="80px" class="profile-form">
              <el-form-item label="昵称">
                <el-input v-model="form.nickname" placeholder="请输入你的昵称" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" placeholder="请输入邮箱地址" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" class="save-btn" @click="updateProfile" :loading="updating">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <div class="form-section">
            <h3 class="section-title">
              <i class="el-icon-lock"></i> 安全设置
            </h3>
            <el-form :model="passwordForm" label-width="100px" class="profile-form">
              <el-form-item label="新密码">
                <el-input v-model="passwordForm.password" type="password" show-password placeholder="请输入新密码" />
              </el-form-item>
              <el-form-item label="确认密码">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" class="save-btn" @click="updatePassword" :loading="updating">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 充值弹窗 -->
    <el-dialog title="" :visible.sync="showRechargeDialog" width="440px" custom-class="recharge-dialog" :show-close="true">
      <div class="recharge-header">
        <div class="recharge-icon">
          <i class="el-icon-coin"></i>
        </div>
        <h2>账户充值</h2>
        <p>当前余额：<span>¥{{ parseFloat(user?.balance || 0).toFixed(2) }}</span></p>
      </div>
      
      <div class="recharge-body">
        <div class="amount-grid">
          <div 
            v-for="amount in rechargeAmounts" 
            :key="amount"
            :class="['amount-option', { active: rechargeAmount === amount }]"
            @click="rechargeAmount = amount"
          >
            <span class="amount-value">¥{{ amount }}</span>
          </div>
        </div>
        <div class="custom-amount">
          <span class="custom-label">自定义金额</span>
          <el-input v-model="rechargeAmount" type="number" placeholder="输入金额" :min="1">
            <template slot="prepend">¥</template>
          </el-input>
        </div>
      </div>
      
      <div class="recharge-footer">
        <el-button round @click="showRechargeDialog = false">取消</el-button>
        <el-button type="primary" round class="confirm-btn" :loading="recharging" @click="handleRecharge">
          确认充值 ¥{{ rechargeAmount || 0 }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { userApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'Profile',
  data() {
    return {
      loading: false,
      updating: false,
      recharging: false,
      activeTab: 'info',
      form: {
        nickname: '',
        email: '',
        phone: ''
      },
      passwordForm: {
        password: '',
        confirmPassword: ''
      },
      showRechargeDialog: false,
      rechargeAmount: 100,
      rechargeAmounts: [50, 100, 200, 500, 1000],
      defaultAvatar: "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' fill='%23e8e8e8'/%3E%3Ccircle cx='50' cy='38' r='18' fill='%23bdbdbd'/%3E%3Cellipse cx='50' cy='85' rx='32' ry='24' fill='%23bdbdbd'/%3E%3C/svg%3E"
    }
  },
  computed: {
    ...mapState(['user'])
  },
  created() {
    this.form.nickname = this.user?.nickname || ''
    this.form.email = this.user?.email || ''
    this.form.phone = this.user?.phone || ''
  },
  methods: {
    async updateProfile() {
      this.updating = true
      try {
        await userApi.update(this.user.id, this.form)
        this.$message.success('修改成功')
        const updatedUser = { ...this.user, ...this.form }
        this.$store.dispatch('login', updatedUser)
      } catch (error) {
        console.error('修改失败:', error)
      } finally {
        this.updating = false
      }
    },
    async updatePassword() {
      if (!this.passwordForm.password) {
        this.$message.warning('请输入新密码')
        return
      }
      if (this.passwordForm.password !== this.passwordForm.confirmPassword) {
        this.$message.warning('两次密码不一致')
        return
      }
      
      this.updating = true
      try {
        await userApi.update(this.user.id, { password: this.passwordForm.password })
        this.$message.success('密码修改成功')
        this.passwordForm = { password: '', confirmPassword: '' }
      } catch (error) {
        console.error('修改失败:', error)
      } finally {
        this.updating = false
      }
    },
    async handleRecharge() {
      if (!this.rechargeAmount || this.rechargeAmount <= 0) {
        this.$message.warning('请输入有效金额')
        return
      }
      
      this.recharging = true
      try {
        await userApi.recharge(this.user.id, parseFloat(this.rechargeAmount))
        this.$message.success('充值成功')
        this.$store.dispatch('updateBalance', parseFloat(this.rechargeAmount))
        this.showRechargeDialog = false
      } catch (error) {
        console.error('充值失败:', error)
      } finally {
        this.recharging = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
  
  .profile-banner {
    position: relative;
    border-radius: 20px;
    overflow: hidden;
    margin-bottom: 28px;
    
    .banner-bg {
      height: 120px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      position: relative;
      
      &::before {
        content: '';
        position: absolute;
        top: -40%;
        right: -10%;
        width: 250px;
        height: 250px;
        background: rgba(255, 255, 255, 0.06);
        border-radius: 50%;
      }
      
      &::after {
        content: '';
        position: absolute;
        bottom: -50%;
        left: 15%;
        width: 180px;
        height: 180px;
        background: rgba(255, 255, 255, 0.04);
        border-radius: 50%;
      }
    }
    
    .banner-content {
      background: #fff;
      padding: 0 36px 28px;
      display: flex;
      align-items: flex-end;
      gap: 24px;
      margin-top: -40px;
      position: relative;
      
      .avatar-section {
        flex-shrink: 0;
        
        ::v-deep .el-avatar {
          border: 4px solid #fff;
          box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
          font-size: 32px !important;
        }
      }
      
      .user-section {
        flex: 1;
        padding-bottom: 4px;
        
        h1 {
          font-size: 22px;
          font-weight: 700;
          color: #1a1a2e;
          margin-bottom: 4px;
        }
        
        .user-email {
          font-size: 14px;
          color: #999;
        }
      }
      
      .balance-section {
        flex-shrink: 0;
        
        .balance-card {
          display: flex;
          align-items: center;
          gap: 16px;
          background: linear-gradient(135deg, #f8f9ff 0%, #f3f0ff 100%);
          padding: 12px 20px;
          border-radius: 14px;
          border: 1px solid rgba(102, 126, 234, 0.1);
          
          .balance-info {
            .balance-label {
              display: block;
              font-size: 11px;
              color: #999;
              margin-bottom: 2px;
            }
            
            .balance-amount {
              font-size: 20px;
              font-weight: 700;
              color: #667eea;
            }
          }
          
          .recharge-btn {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            color: #fff;
            
            &:hover {
              opacity: 0.9;
            }
          }
        }
      }
    }
  }
  
  .profile-content {
    background: #fff;
    border-radius: 20px;
    padding: 28px 36px 36px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
    
    .custom-tabs {
      ::v-deep .el-tabs__nav-wrap::after {
        height: 1px;
        background: #f0f0f5;
      }
      
      ::v-deep .el-tabs__active-bar {
        background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
        height: 3px;
        border-radius: 2px;
      }
      
      ::v-deep .el-tabs__item {
        font-size: 15px;
        font-weight: 500;
        color: #999;
        
        &.is-active {
          color: #1a1a2e;
        }
        
        &:hover {
          color: #667eea;
        }
      }
    }
    
    .form-section {
      padding-top: 8px;
      
      .section-title {
        font-size: 15px;
        font-weight: 600;
        color: #1a1a2e;
        margin-bottom: 24px;
        display: flex;
        align-items: center;
        gap: 8px;
        
        i {
          color: #667eea;
        }
      }
    }
    
    .profile-form {
      max-width: 480px;
      
      ::v-deep .el-form-item__label {
        font-weight: 500;
        color: #666;
      }
      
      ::v-deep .el-input__inner {
        border-radius: 10px;
        border-color: #e8e8ee;
        
        &:focus {
          border-color: #667eea;
          box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
        }
      }
      
      .save-btn {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        border-radius: 10px;
        padding: 10px 36px;
        
        &:hover {
          opacity: 0.9;
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(102, 126, 234, 0.35);
        }
      }
    }
  }
}

// 充值弹窗样式
::v-deep .recharge-dialog {
  border-radius: 20px !important;
  overflow: hidden;
  
  .el-dialog__header {
    padding: 0;
  }
  
  .el-dialog__body {
    padding: 0;
  }
}

.recharge-header {
  text-align: center;
  padding: 32px 24px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  
  .recharge-icon {
    width: 56px;
    height: 56px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12px;
    
    i {
      font-size: 28px;
    }
  }
  
  h2 {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 6px;
  }
  
  p {
    font-size: 13px;
    opacity: 0.85;
    
    span {
      font-weight: 600;
      font-size: 15px;
    }
  }
}

.recharge-body {
  padding: 24px;
  
  .amount-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    margin-bottom: 20px;
    
    .amount-option {
      text-align: center;
      padding: 16px 8px;
      border: 2px solid #eef0f5;
      border-radius: 14px;
      cursor: pointer;
      transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
      
      .amount-value {
        font-size: 16px;
        font-weight: 600;
        color: #333;
      }
      
      &:hover {
        border-color: #667eea;
        background: #f8f9ff;
        
        .amount-value {
          color: #667eea;
        }
      }
      
      &.active {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-color: transparent;
        transform: scale(1.02);
        box-shadow: 0 4px 16px rgba(102, 126, 234, 0.35);
        
        .amount-value {
          color: #fff;
        }
      }
    }
  }
  
  .custom-amount {
    .custom-label {
      display: block;
      font-size: 13px;
      color: #999;
      margin-bottom: 8px;
    }
    
    ::v-deep .el-input__inner {
      border-radius: 10px;
    }
    
    ::v-deep .el-input-group__prepend {
      border-radius: 10px 0 0 10px;
    }
  }
}

.recharge-footer {
  padding: 0 24px 24px;
  display: flex;
  gap: 12px;
  
  .el-button {
    flex: 1;
    
    &.confirm-btn {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      
      &:hover {
        opacity: 0.9;
      }
    }
  }
}

@media (max-width: 768px) {
  .profile-page {
    .profile-banner .banner-content {
      flex-direction: column;
      align-items: center;
      text-align: center;
      padding: 0 20px 20px;
    }
    
    .profile-content {
      padding: 20px;
    }
  }
}
</style>
