<template>
  <div class="creator-dashboard">
    <div class="page-header">
      <h1>数据看板</h1>
      <p>欢迎回来，{{ user?.nickname }}</p>
    </div>
    
    <!-- 数据概览 -->
    <div class="stats-grid" v-loading="loading">
      <div class="stat-card">
        <div class="stat-icon"><i class="el-icon-user"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.fansCount || 0 }}</div>
          <div class="stat-label">粉丝数</div>
        </div>
      </div>
      <div class="stat-card green">
        <div class="stat-icon"><i class="el-icon-document"></i></div>
        <div class="stat-info">
          <div class="stat-value">{{ dashboardData.worksCount || 0 }}</div>
          <div class="stat-label">作品数</div>
        </div>
      </div>
      <div class="stat-card orange">
        <div class="stat-icon"><i class="el-icon-money"></i></div>
        <div class="stat-info">
          <div class="stat-value">¥{{ dashboardData.totalIncome || 0 }}</div>
          <div class="stat-label">总收入</div>
        </div>
      </div>
      <div class="stat-card blue">
        <div class="stat-icon"><i class="el-icon-present"></i></div>
        <div class="stat-info">
          <div class="stat-value">¥{{ dashboardData.tipIncome || 0 }}</div>
          <div class="stat-label">打赏收入</div>
        </div>
      </div>
    </div>
    
    <!-- 收入趋势图表 -->
    <div class="chart-section">
      <div class="section-header">
        <h2>收入趋势</h2>
        <el-radio-group v-model="chartDays" size="small" @change="loadTrend">
          <el-radio-button :label="7">近7天</el-radio-button>
          <el-radio-button :label="30">近30天</el-radio-button>
        </el-radio-group>
      </div>
      <div class="chart-container" ref="chart"></div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2>快捷操作</h2>
      <div class="actions-grid">
        <div class="action-card" @click="$router.push('/creator/work/create')">
          <i class="el-icon-edit"></i>
          <span>发布作品</span>
        </div>
        <div class="action-card" @click="$router.push('/creator/works')">
          <i class="el-icon-document"></i>
          <span>管理作品</span>
        </div>
        <div class="action-card" @click="$router.push('/creator/fans')">
          <i class="el-icon-user"></i>
          <span>查看粉丝</span>
        </div>
        <div class="action-card" @click="$router.push('/creator/income')">
          <i class="el-icon-money"></i>
          <span>收入明细</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { dashboardApi } from '@/api'
import { mapState } from 'vuex'
import * as echarts from 'echarts'

export default {
  name: 'CreatorDashboard',
  data() {
    return {
      loading: false,
      dashboardData: {},
      chartDays: 7,
      chart: null
    }
  },
  computed: {
    ...mapState(['user', 'creator'])
  },
  mounted() {
    this.loadData()
    window.addEventListener('resize', this.resizeChart)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeChart)
    if (this.chart) {
      this.chart.dispose()
    }
  },
  methods: {
    async loadData() {
      if (!this.creator) return
      
      this.loading = true
      try {
        const res = await dashboardApi.creatorData(this.creator.id)
        this.dashboardData = res.data || {}
        this.loadTrend()
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadTrend() {
      if (!this.creator) return
      
      try {
        const res = await dashboardApi.incomeTrend(this.creator.id, this.chartDays)
        this.renderChart(res.data || { tips: [], purchases: [] })
      } catch (error) {
        console.error('加载趋势数据失败:', error)
      }
    },
    renderChart(data) {
      if (!this.$refs.chart) return
      
      if (!this.chart) {
        this.chart = echarts.init(this.$refs.chart)
      }
      
      const dates = [...new Set([
        ...(data.tips || []).map(item => item.date),
        ...(data.purchases || []).map(item => item.date)
      ])].sort()
      
      const tipData = dates.map(date => {
        const item = (data.tips || []).find(t => t.date === date)
        return item ? parseFloat(item.amount) : 0
      })
      
      const purchaseData = dates.map(date => {
        const item = (data.purchases || []).find(p => p.date === date)
        return item ? parseFloat(item.amount) : 0
      })
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['打赏收入', '付费内容收入']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: dates.map(d => d.substring(5))
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}'
          }
        },
        series: [
          {
            name: '打赏收入',
            type: 'line',
            smooth: true,
            data: tipData,
            itemStyle: { color: '#667eea' }
          },
          {
            name: '付费内容收入',
            type: 'line',
            smooth: true,
            data: purchaseData,
            itemStyle: { color: '#f5576c' }
          }
        ]
      }
      
      this.chart.setOption(option)
    },
    resizeChart() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.creator-dashboard {
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 24px;
    margin-bottom: 32px;
  }
  
  .stat-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 16px;
    padding: 24px;
    color: #fff;
    display: flex;
    align-items: center;
    gap: 16px;
    
    &.green {
      background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
    }
    
    &.orange {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.blue {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    
    .stat-icon {
      width: 56px;
      height: 56px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      
      i {
        font-size: 28px;
      }
    }
    
    .stat-value {
      font-size: 28px;
      font-weight: 700;
    }
    
    .stat-label {
      font-size: 14px;
      opacity: 0.9;
    }
  }
  
  .chart-section {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    margin-bottom: 32px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      h2 {
        font-size: 18px;
      }
    }
    
    .chart-container {
      height: 300px;
    }
  }
  
  .quick-actions {
    h2 {
      font-size: 18px;
      margin-bottom: 16px;
    }
    
    .actions-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 16px;
    }
    
    .action-card {
      background: #fff;
      border-radius: 12px;
      padding: 24px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
      }
      
      i {
        font-size: 32px;
        color: #667eea;
        margin-bottom: 12px;
      }
      
      span {
        display: block;
        font-size: 14px;
        color: #333;
      }
    }
  }
}

@media (max-width: 1024px) {
  .creator-dashboard {
    .stats-grid {
      grid-template-columns: repeat(2, 1fr);
    }
    
    .quick-actions .actions-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

@media (max-width: 768px) {
  .creator-dashboard {
    .stats-grid {
      grid-template-columns: 1fr;
    }
    
    .quick-actions .actions-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
