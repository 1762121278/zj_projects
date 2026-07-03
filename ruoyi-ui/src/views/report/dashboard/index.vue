<template>
  <div class="dashboard-container">
    <!-- 顶部标题区 -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="header-tag">
          <i class="el-icon-office-building" style="margin-right:4px"></i>业务数据中心
        </div>
        <h2 class="header-title">报告系统仪表盘</h2>
        <div class="header-meta">{{ currentDate }} · {{ userName }}</div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card blue">
          <div class="stat-topbar"></div>
          <div class="stat-body">
            <div class="stat-icon-wrap">
              <i class="el-icon-document stat-icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">报告总数</div>
              <div class="stat-value">{{ stats.totalReports || 0 }}</div>
              <div class="stat-footer">今日新增 {{ stats.todayNewReports || 0 }} 份</div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card green">
          <div class="stat-topbar"></div>
          <div class="stat-body">
            <div class="stat-icon-wrap">
              <i class="el-icon-office-building stat-icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">公司档案</div>
              <div class="stat-value">{{ stats.totalCompanies || 0 }}</div>
              <div class="stat-footer">近期覆盖 {{ stats.totalCompanies || 0 }} 家公司</div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card orange">
          <div class="stat-topbar"></div>
          <div class="stat-body">
            <div class="stat-icon-wrap">
              <i class="el-icon-suitcase stat-icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">报告模板</div>
              <div class="stat-value">{{ stats.totalTemplates || 0 }}</div>
              <div class="stat-footer">近期使用 {{ stats.totalTemplates || 0 }} 类模板</div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <div class="stat-card pink">
          <div class="stat-topbar"></div>
          <div class="stat-body">
            <div class="stat-icon-wrap">
              <i class="el-icon-upload stat-icon"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">PDF附件覆盖</div>
              <div class="stat-value">{{ stats.pdfCoverage || 0 }}%</div>
              <div class="stat-footer">最近 {{ stats.pdfWithCount || 0 }}/{{ stats.pdfTotalCount || 0 }} 份</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 1 -->
    <el-row :gutter="16" class="charts-row">
      <el-col :xs="24" :lg="15">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot blue"></span>
              <h3>14天报告趋势</h3>
            </div>
            <span class="chart-desc">按最近报告创建时间统计，PDF曲线代表已上传附件的报告</span>
          </div>
          <div ref="trendChart" style="height:300px"></div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="9">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot orange"></span>
              <h3>附件业务概览</h3>
            </div>
          </div>
          <div ref="pieChart" style="height:200px"></div>
          <div class="mini-stats-grid">
            <div class="mini-stat-item">
              <div class="mini-stat-bar blue"></div>
              <div class="mini-stat-info">
                <div class="mini-stat-label">今日新增</div>
                <div class="mini-stat-value">{{ attachment.todayNew || 0 }} 份</div>
              </div>
            </div>
            <div class="mini-stat-item">
              <div class="mini-stat-bar red"></div>
              <div class="mini-stat-info">
                <div class="mini-stat-label">待补附件</div>
                <div class="mini-stat-value">{{ attachment.pending || 0 }} 份</div>
              </div>
            </div>
            <div class="mini-stat-item">
              <div class="mini-stat-bar green"></div>
              <div class="mini-stat-info">
                <div class="mini-stat-label">高频公司</div>
                <div class="mini-stat-value">{{ topCompany }}</div>
              </div>
            </div>
            <div class="mini-stat-item">
              <div class="mini-stat-bar orange"></div>
              <div class="mini-stat-info">
                <div class="mini-stat-label">中级模板</div>
                <div class="mini-stat-value">{{ topTemplate }}</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 2 -->
    <el-row :gutter="16" class="charts-row">
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot blue"></span>
              <h3>公司报告分布</h3>
            </div>
          </div>
          <div class="chart-body-side">
            <div ref="companyChart" style="height:260px;flex:1"></div>
            <div class="chart-legend-custom">
              <div v-for="(item, idx) in companyData" :key="idx" class="legend-item">
                <span class="legend-dot" :style="{background: companyColors[idx % companyColors.length]}"></span>
                <span class="legend-name">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}份</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :lg="12">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot green"></span>
              <h3>模板使用分布</h3>
            </div>
          </div>
          <div ref="templateChart" style="height:300px"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 底部区域 -->
    <el-row :gutter="16" class="bottom-row">
      <el-col :xs="24" :lg="17">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot blue"></span>
              <h3>最近报告</h3>
            </div>
            <el-link type="primary" :underline="false" @click="$router.push('/report/reportList')">
              <i class="el-icon-document" style="margin-right:4px"></i>报告列表
            </el-link>
          </div>
          <el-table :data="recentReports" size="small" style="width:100%">
            <el-table-column label="报告编号" prop="reportNo" min-width="150" show-overflow-tooltip />
            <el-table-column label="报告名称" prop="title" min-width="140" show-overflow-tooltip />
            <el-table-column label="公司" prop="companyName" min-width="90" />
            <el-table-column label="模板" prop="templateName" min-width="100" />
            <el-table-column label="PDF附件" min-width="80">
              <template slot-scope="scope">
                <el-tag v-if="scope.row.pdfFile" size="mini" type="success">已上传</el-tag>
                <el-tag v-else size="mini" type="info">未上传</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="更新时间" prop="updateTime" min-width="140" />
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :lg="7">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title-wrap">
              <span class="chart-dot purple"></span>
              <h3>快捷入口</h3>
            </div>
          </div>
          <div class="quick-links">
            <div class="quick-link" @click="$router.push('/report/reportList')">
              <div class="quick-icon blue"><i class="el-icon-document"></i></div>
              <div class="quick-info">
                <div class="quick-title">报告列表</div>
                <div class="quick-desc">维护报告与PDF</div>
              </div>
            </div>
            <div class="quick-link" @click="$router.push('/report/reportQuery')">
              <div class="quick-icon purple"><i class="el-icon-search"></i></div>
              <div class="quick-info">
                <div class="quick-title">报告查询</div>
                <div class="quick-desc">按编号与公司检索</div>
              </div>
            </div>
            <div class="quick-link" @click="$router.push('/company')">
              <div class="quick-icon orange"><i class="el-icon-office-building"></i></div>
              <div class="quick-info">
                <div class="quick-title">公司管理</div>
                <div class="quick-desc">企业档案与域名</div>
              </div>
            </div>
            <div class="quick-link" @click="$router.push('/template')">
              <div class="quick-icon green"><i class="el-icon-suitcase"></i></div>
              <div class="quick-info">
                <div class="quick-title">模板管理</div>
                <div class="quick-desc">报告模板配置</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getStats, getTrend, getAttachment, getCompanyDistribution, getTemplateUsage, getRecentReports } from '@/api/report/dashboard'

export default {
  name: 'Dashboard',
  data() {
    return {
      currentDate: '',
      userName: '',
      stats: {},
      attachment: {},
      recentReports: [],
      companyData: [],
      templateData: [],
      topCompany: '-',
      topTemplate: '-',
      companyColors: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#13C2C2'],
      trendChartInstance: null,
      pieChartInstance: null,
      companyChartInstance: null,
      templateChartInstance: null
    }
  },
  created() {
    this.currentDate = this.formatDate(new Date())
    this.userName = this.$store.state.user.name || 'admin'
  },
  mounted() {
    this.loadData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    this.disposeCharts()
  },
  methods: {
    formatDate(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}/${m}/${d}`
    },
    disposeCharts() {
      [this.trendChartInstance, this.pieChartInstance, this.companyChartInstance, this.templateChartInstance].forEach(inst => {
        if (inst) inst.dispose()
      })
    },
    handleResize() {
      [this.trendChartInstance, this.pieChartInstance, this.companyChartInstance, this.templateChartInstance].forEach(inst => {
        if (inst) inst.resize()
      })
    },
    async loadData() {
      try {
        const [s, t, a, c, tmp, r] = await Promise.all([
          getStats(), getTrend(), getAttachment(),
          getCompanyDistribution(), getTemplateUsage(), getRecentReports()
        ])
        this.stats = s.data || {}
        this.attachment = a.data || {}
        this.recentReports = r.data || []
        this.companyData = (c.data && c.data.data) ? c.data.data : []
        this.templateData = (tmp.data && tmp.data.data) ? tmp.data.data : []
        this.topCompany = this.companyData.length > 0 ? this.companyData[0].name : '-'
        this.topTemplate = this.templateData.length > 0 ? this.templateData[0].name : '-'
        this.$nextTick(() => {
          this.initTrendChart(t.data)
          this.initPieChart(a.data)
          this.initCompanyChart(this.companyData)
          this.initTemplateChart(this.templateData)
        })
      } catch (e) {
        console.error('加载仪表盘数据失败', e)
      }
    },
    initTrendChart(data) {
      if (this.trendChartInstance) this.trendChartInstance.dispose()
      this.trendChartInstance = echarts.init(this.$refs.trendChart)
      this.trendChartInstance.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['新增报告', 'PDF附件'], top: 0, icon: 'circle', itemWidth: 8, itemHeight: 8 },
        grid: { left: 40, right: 20, top: 20, bottom: 40 },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: data.dates || [],
          axisLine: { lineStyle: { color: '#DCDFE6' } },
          axisLabel: { fontSize: 11, color: '#909399', rotate: 30 }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#F2F6FC' } },
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#909399' }
        },
        series: [
          {
            name: '新增报告',
            type: 'line',
            data: data.newReports || [],
            smooth: true,
            showSymbol: false,
            lineStyle: { color: '#409EFF', width: 2 },
            areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(64,158,255,0.25)' }, { offset: 1, color: 'rgba(64,158,255,0.02)' }]) }
          },
          {
            name: 'PDF附件',
            type: 'line',
            data: data.pdfReports || [],
            smooth: true,
            showSymbol: false,
            lineStyle: { color: '#67C23A', width: 2 },
            areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103,194,58,0.25)' }, { offset: 1, color: 'rgba(103,194,58,0.02)' }]) }
          }
        ]
      })
    },
    initPieChart(data) {
      if (this.pieChartInstance) this.pieChartInstance.dispose()
      this.pieChartInstance = echarts.init(this.$refs.pieChart)
      this.pieChartInstance.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { show: false },
        series: [{
          type: 'pie',
          radius: ['50%', '75%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
          data: [
            { value: data.uploaded || 0, name: '已上传', itemStyle: { color: '#67C23A' } },
            { value: data.pending || 0, name: '待补充', itemStyle: { color: '#F56C6C' } }
          ]
        }]
      })
    },
    initCompanyChart(data) {
      if (this.companyChartInstance) this.companyChartInstance.dispose()
      this.companyChartInstance = echarts.init(this.$refs.companyChart)
      const colors = this.companyColors
      this.companyChartInstance.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { show: false },
        series: [{
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          emphasis: { label: { show: true, fontSize: 12 } },
          data: data.map((item, idx) => ({
            value: item.value,
            name: item.name,
            itemStyle: { color: colors[idx % colors.length] }
          }))
        }]
      })
    },
    initTemplateChart(data) {
      if (this.templateChartInstance) this.templateChartInstance.dispose()
      this.templateChartInstance = echarts.init(this.$refs.templateChart)
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#13C2C2']
      this.templateChartInstance.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 80, right: 30, top: 10, bottom: 10 },
        xAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#F2F6FC' } },
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#909399' }
        },
        yAxis: {
          type: 'category',
          data: data.map(item => item.name).reverse(),
          axisLine: { show: false },
          axisTick: { show: false },
          axisLabel: { color: '#606266', fontSize: 12 }
        },
        series: [{
          type: 'bar',
          data: data.map((item, idx) => ({
            value: item.value,
            itemStyle: {
              color: colors[(data.length - 1 - idx) % colors.length],
              borderRadius: [0, 4, 4, 0]
            }
          })).reverse(),
          barWidth: 14,
          label: { show: true, position: 'right', color: '#606266', fontSize: 12 }
        }]
      })
    }
  }
}
</script>

<style scoped>
.dashboard-container { padding: 16px; background: #f0f2f5; min-height: calc(100vh - 84px); }

/* 顶部标题 */
.dashboard-header { margin-bottom: 16px; }
.header-tag { display: inline-flex; align-items: center; font-size: 12px; color: #409EFF; background: #ecf5ff; padding: 2px 10px; border-radius: 4px; margin-bottom: 8px; }
.header-title { margin: 0 0 6px; font-size: 22px; color: #303133; font-weight: 600; }
.header-meta { font-size: 12px; color: #909399; }

/* 统计卡片 */
.stat-cards { margin-bottom: 16px; }
.stat-card { background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 1px 4px rgba(0,0,0,0.04); margin-bottom: 16px; }
.stat-topbar { height: 3px; }
.stat-card.blue .stat-topbar { background: #409EFF; }
.stat-card.green .stat-topbar { background: #67C23A; }
.stat-card.orange .stat-topbar { background: #E6A23C; }
.stat-card.pink .stat-topbar { background: #F56C6C; }
.stat-body { display: flex; align-items: center; padding: 18px 20px; }
.stat-icon-wrap { width: 44px; height: 44px; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-right: 14px; flex-shrink: 0; }
.stat-card.blue .stat-icon-wrap { background: #ecf5ff; }
.stat-card.green .stat-icon-wrap { background: #f0f9eb; }
.stat-card.orange .stat-icon-wrap { background: #fdf6ec; }
.stat-card.pink .stat-icon-wrap { background: #fef0f0; }
.stat-icon { font-size: 22px; }
.stat-card.blue .stat-icon { color: #409EFF; }
.stat-card.green .stat-icon { color: #67C23A; }
.stat-card.orange .stat-icon { color: #E6A23C; }
.stat-card.pink .stat-icon { color: #F56C6C; }
.stat-label { font-size: 13px; color: #909399; }
.stat-value { font-size: 26px; font-weight: 700; margin: 4px 0; color: #303133; }
.stat-footer { font-size: 12px; color: #C0C4CC; }

/* 图表卡片 */
.charts-row, .bottom-row { margin-bottom: 16px; }
.chart-card { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.04); }
.chart-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; flex-wrap: wrap; gap: 6px; }
.chart-title-wrap { display: flex; align-items: center; }
.chart-dot { width: 6px; height: 6px; border-radius: 50%; margin-right: 8px; }
.chart-dot.blue { background: #409EFF; }
.chart-dot.orange { background: #E6A23C; }
.chart-dot.green { background: #67C23A; }
.chart-dot.purple { background: #8B5CF6; }
.chart-header h3 { margin: 0; font-size: 15px; color: #303133; font-weight: 600; }
.chart-desc { font-size: 12px; color: #C0C4CC; }

/* 附件概览 mini stats */
.mini-stats-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 8px; }
.mini-stat-item { display: flex; align-items: center; background: #f5f7fa; border-radius: 6px; padding: 10px 12px; }
.mini-stat-bar { width: 3px; height: 28px; border-radius: 2px; margin-right: 10px; flex-shrink: 0; }
.mini-stat-bar.blue { background: #409EFF; }
.mini-stat-bar.red { background: #F56C6C; }
.mini-stat-bar.green { background: #67C23A; }
.mini-stat-bar.orange { background: #E6A23C; }
.mini-stat-label { font-size: 12px; color: #909399; }
.mini-stat-value { font-size: 15px; font-weight: 700; color: #303133; margin-top: 2px; }

/* 公司分布图例 */
.chart-body-side { display: flex; align-items: center; }
.chart-legend-custom { width: 130px; padding-left: 10px; flex-shrink: 0; }
.legend-item { display: flex; align-items: center; font-size: 12px; margin-bottom: 8px; }
.legend-dot { width: 8px; height: 8px; border-radius: 2px; margin-right: 6px; flex-shrink: 0; }
.legend-name { color: #606266; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.legend-value { color: #909399; margin-left: 4px; }

/* 快捷入口 */
.quick-links { display: flex; flex-direction: column; gap: 10px; }
.quick-link { display: flex; align-items: center; padding: 12px; border-radius: 6px; background: #f5f7fa; cursor: pointer; transition: background 0.2s; }
.quick-link:hover { background: #ebeef5; }
.quick-icon { width: 36px; height: 36px; border-radius: 6px; display: flex; align-items: center; justify-content: center; margin-right: 12px; flex-shrink: 0; color: #fff; font-size: 16px; }
.quick-icon.blue { background: #409EFF; }
.quick-icon.purple { background: #8B5CF6; }
.quick-icon.orange { background: #E6A23C; }
.quick-icon.green { background: #67C23A; }
.quick-title { font-size: 14px; font-weight: 600; color: #303133; }
.quick-desc { font-size: 12px; color: #909399; margin-top: 2px; }
</style>
