<template>
  <div class="work-edit-page">
    <div class="page-header">
      <h1>{{ isEdit ? '编辑作品' : '发布作品' }}</h1>
    </div>
    
    <el-form 
      ref="form" 
      :model="form" 
      :rules="rules" 
      label-width="100px"
      v-loading="loading"
    >
      <el-form-item label="作品标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入作品标题" maxlength="100" show-word-limit />
      </el-form-item>
      
      <el-form-item label="封面图片" prop="coverUrl">
        <el-input v-model="form.coverUrl" placeholder="请输入封面图片URL" />
        <div class="cover-preview" v-if="form.coverUrl">
          <img :src="form.coverUrl" alt="封面预览" />
        </div>
      </el-form-item>
      
      <el-form-item label="作品内容" prop="content">
        <el-input 
          v-model="form.content" 
          type="textarea" 
          :rows="10"
          placeholder="请输入作品内容"
          maxlength="10000"
          show-word-limit
        />
      </el-form-item>
      
      <el-form-item label="内容类型">
        <el-radio-group v-model="form.isPaid">
          <el-radio :label="0">免费</el-radio>
          <el-radio :label="1">付费</el-radio>
        </el-radio-group>
      </el-form-item>
      
      <el-form-item label="价格" v-if="form.isPaid === 1" prop="price">
        <el-input-number v-model="form.price" :min="0.01" :max="9999" :precision="2" />
        <span style="margin-left: 8px">元</span>
      </el-form-item>
      
      <el-form-item>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ isEdit ? '保存修改' : '发布作品' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { workApi, creatorApi } from '@/api'
import { mapState } from 'vuex'

export default {
  name: 'WorkEdit',
  data() {
    return {
      form: {
        title: '',
        coverUrl: '',
        content: '',
        isPaid: 0,
        price: 9.9
      },
      rules: {
        title: [
          { required: true, message: '请输入作品标题', trigger: 'blur' },
          { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入作品内容', trigger: 'blur' },
          { min: 10, message: '内容至少10个字', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请设置价格', trigger: 'blur' }
        ]
      },
      loading: false,
      submitting: false
    }
  },
  computed: {
    ...mapState(['user', 'creator']),
    isEdit() {
      return !!this.$route.params.id
    },
    workId() {
      return this.$route.params.id
    }
  },
  async created() {
    // 确保 creator 数据已加载
    if (!this.creator && this.user) {
      await this.loadCreator()
    }
    if (this.isEdit) {
      this.loadWork()
    }
  },
  methods: {
    async loadCreator() {
      try {
        const res = await creatorApi.getByUserId(this.user.id)
        if (res.data) {
          this.$store.dispatch('setCreator', res.data)
        }
      } catch (e) {
        console.error('获取创作者信息失败:', e)
      }
    },
    async loadWork() {
      this.loading = true
      try {
        const res = await workApi.getById(this.workId)
        const work = res.data
        this.form = {
          title: work.title,
          coverUrl: work.coverUrl || '',
          content: work.content || '',
          isPaid: work.isPaid,
          price: work.price || 9.9
        }
      } catch (error) {
        console.error('加载失败:', error)
        this.$message.error('作品不存在')
        this.$router.back()
      } finally {
        this.loading = false
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.form.validate()
      } catch {
        return
      }

      if (!this.creator) {
        this.$message.error('未获取到创作者信息，请重新登录')
        return
      }
      
      this.submitting = true
      try {
        const data = {
          ...this.form,
          creatorId: this.creator.id
        }
        
        if (!data.isPaid) {
          data.price = 0
        }
        
        if (this.isEdit) {
          await workApi.update(this.workId, data)
          this.$message.success('修改成功')
        } else {
          await workApi.create(data)
          this.$message.success('发布成功')
        }
        
        this.$router.push('/creator/works')
      } catch (error) {
        console.error('操作失败:', error)
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.work-edit-page {
  background: #fff;
  border-radius: 16px;
  padding: 32px;
  max-width: 800px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  .page-header {
    margin-bottom: 32px;
  }
  
  .cover-preview {
    margin-top: 12px;
    
    img {
      max-width: 300px;
      max-height: 200px;
      border-radius: 8px;
      object-fit: cover;
    }
  }
}
</style>
