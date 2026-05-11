<template>
  <div class="apply-creator-page">
    <div class="apply-container">
      <div class="top-actions">
        <el-button type="text" icon="el-icon-arrow-left" @click="handleBack">返回</el-button>
      </div>
      <div class="apply-header">
        <i class="el-icon-edit-outline"></i>
        <h1>申请成为创作者</h1>
        <p>加入创作者行列，分享你的创意，获取粉丝和收益</p>
      </div>
      
      <div v-if="existingApplication" class="application-status">
        <template v-if="existingApplication.status === 0">
          <i class="el-icon-time status-icon pending"></i>
          <h3>申请审核中</h3>
          <p>您的申请正在审核中，请耐心等待...</p>
        </template>
        <template v-else-if="existingApplication.status === 1">
          <i class="el-icon-success status-icon success"></i>
          <h3>申请已通过</h3>
          <p>恭喜您已成为创作者！</p>
          <el-button type="primary" @click="$router.push('/creator/dashboard')">进入创作者中心</el-button>
        </template>
        <template v-else-if="existingApplication.status === 2">
          <i class="el-icon-error status-icon error"></i>
          <h3>申请被拒绝</h3>
          <p>拒绝原因：{{ existingApplication.rejectReason || '未说明' }}</p>
          <el-button type="primary" @click="existingApplication = null">重新申请</el-button>
        </template>
      </div>
      
      <el-form 
        v-else 
        ref="form" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        class="apply-form"
      >
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入您的真实姓名" />
        </el-form-item>
        
        <el-form-item label="创作领域" prop="category">
          <el-select v-model="form.category" placeholder="请选择您的创作领域">
            <el-option label="科技数码" value="科技数码" />
            <el-option label="艺术绘画" value="艺术绘画" />
            <el-option label="摄影" value="摄影" />
            <el-option label="音乐" value="音乐" />
            <el-option label="美食" value="美食" />
            <el-option label="游戏" value="游戏" />
            <el-option label="生活" value="生活" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="个人简介" prop="introduction">
          <el-input 
            v-model="form.introduction" 
            type="textarea" 
            :rows="4"
            placeholder="介绍一下自己和创作方向"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="申请理由" prop="applyReason">
          <el-input 
            v-model="form.applyReason" 
            type="textarea" 
            :rows="3"
            placeholder="说说为什么想成为创作者"
            maxlength="300"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" @click="handleSubmit" :loading="loading">
            提交申请
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { creatorApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'ApplyCreator',
  data() {
    return {
      form: {
        realName: '',
        category: '',
        introduction: '',
        applyReason: ''
      },
      rules: {
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择创作领域', trigger: 'change' }
        ],
        introduction: [
          { required: true, message: '请输入个人简介', trigger: 'blur' },
          { min: 20, message: '个人简介至少20个字', trigger: 'blur' }
        ],
        applyReason: [
          { required: true, message: '请输入申请理由', trigger: 'blur' }
        ]
      },
      loading: false,
      existingApplication: null
    }
  },
  computed: {
    ...mapState(['user'])
  },
  created() {
    this.checkApplication()
  },
  methods: {
    handleBack() {
      if (window.history.length > 1) {
        this.$router.back()
        return
      }
      this.$router.push('/profile')
    },
    async checkApplication() {
      try {
        const res = await creatorApi.getByUserId(this.user.id)
        if (res.data) {
          this.existingApplication = res.data
        }
      } catch (error) {
        // 没有申请记录
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }
      
      this.loading = true
      try {
        await creatorApi.apply({
          userId: this.user.id,
          ...this.form
        })
        this.$message.success('申请提交成功，请等待审核')
        this.checkApplication()
      } catch (error) {
        console.error('申请失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.apply-creator-page {
  display: flex;
  justify-content: center;
  padding: 40px 20px;
}

.apply-container {
  background: #fff;
  border-radius: 16px;
  padding: 48px;
  width: 100%;
  max-width: 600px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.top-actions {
  margin-bottom: 8px;
}

.apply-header {
  text-align: center;
  margin-bottom: 40px;
  
  i {
    font-size: 48px;
    color: #667eea;
    margin-bottom: 16px;
  }
  
  h1 {
    font-size: 24px;
    margin-bottom: 8px;
  }
  
  p {
    color: #999;
  }
}

.application-status {
  text-align: center;
  padding: 40px 0;
  
  .status-icon {
    font-size: 64px;
    margin-bottom: 16px;
    
    &.pending {
      color: #e6a23c;
    }
    
    &.success {
      color: #67c23a;
    }
    
    &.error {
      color: #f56c6c;
    }
  }
  
  h3 {
    font-size: 20px;
    margin-bottom: 8px;
  }
  
  p {
    color: #666;
    margin-bottom: 24px;
  }
}

.apply-form {
  .el-select {
    width: 100%;
  }
  
  .el-button {
    width: 100%;
  }
}
</style>
