<template>
  <div class="public-report-page">
    <div class="report-card">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-wrap">
        <i class="el-icon-loading"></i> 加载中...
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-wrap">
        <i class="el-icon-warning" style="font-size:48px;color:#F56C6C;margin-bottom:12px"></i>
        <div class="error-title">{{ error }}</div>
        <div class="error-desc">请检查二维码链接是否正确</div>
      </div>

      <!-- 报告内容 -->
      <template v-else-if="report">
        <!-- 标题 -->
        <h1 class="report-title">{{ report.title || '-' }}</h1>
        <div class="divider"></div>

        <!-- 动态字段列表 -->
        <div class="field-list">
          <div v-for="(item, idx) in displayFields" :key="idx" class="field-row">
            <span class="field-label">{{ item.label }}：</span>
            <span class="field-value">
              <template v-if="item.fieldType === 'image' && item.value">
                <img
                  v-for="(imgUrl, imgIdx) in getImageUrls(item.value)"
                  :key="imgIdx"
                  :src="imgUrl"
                  class="field-image"
                  @click="previewImg(imgUrl)"
                />
              </template>
              <template v-else>{{ item.value || '-' }}</template>
            </span>
          </div>
        </div>

        <!-- PDF 下载按钮 -->
        <div v-if="report.pdfFile" class="action-area">
          <button class="btn-primary" @click="downloadPdf">
            <i class="el-icon-document"></i> 报告查看
          </button>
        </div>
      </template>
    </div>

    <!-- 页脚 -->
    <div class="page-footer">
      {{ report && report.companyName ? report.companyName : '之检报告管理系统' }}
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'PublicReport',
  data() {
    return {
      loading: true,
      error: '',
      report: null,
      templateFields: []
    }
  },
  computed: {
    displayFields() {
      if (!this.report || this.templateFields.length === 0) return []
      const content = this.parseReportContent(this.report.reportContent)
      const fields = []

      // 按模板字段定义的顺序渲染
      this.templateFields.forEach(field => {
        const key = field.fieldKey
        const label = field.label
        const fieldType = field.fieldType
        let value = content[key]
        if (value === undefined || value === null || value === '') {
          if (key === 'sampleName') value = this.report.sampleName
          else if (key === 'sampleNo') value = this.report.sampleNo
          else if (key === 'testStatus') value = this.report.inspectStatus
        }
        fields.push({ label, fieldType, value: value || '' })
      })

      return fields
    }
  },
  created() {
    this.loadReport()
  },
  methods: {
    parseReportContent(str) {
      if (!str) return {}
      try {
        return JSON.parse(str)
      } catch (e) {
        return {}
      }
    },
    async loadReport() {
      const reportId = this.$route.query.reportId
      if (!reportId) {
        this.error = '报告编号不能为空'
        this.loading = false
        return
      }

      const instance = axios.create({
        baseURL: process.env.VUE_APP_BASE_API,
        timeout: 10000
      })

      try {
        // 1. 查询报告详情
        const res = await instance.get('/report/reportList/public/detail', {
          params: { reportId }
        })
        if (res.data && res.data.code === 200) {
          this.report = res.data.data
          // 2. 查询模板字段
          if (this.report.templateId) {
            await this.loadTemplateFields(this.report.templateId)
          }
        } else {
          this.error = (res.data && res.data.msg) || '报告不存在'
        }
      } catch (err) {
        this.error = '加载报告失败，请稍后重试'
      } finally {
        this.loading = false
      }
    },
    async loadTemplateFields(templateId) {
      const instance = axios.create({
        baseURL: process.env.VUE_APP_BASE_API,
        timeout: 10000
      })
      try {
        const res = await instance.get('/report/reportList/public/templateFields/' + templateId)
        if (res.data && res.data.code === 200) {
          // 按 sortOrder 排序
          this.templateFields = (res.data.data || []).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
        }
      } catch (e) {
        console.error('加载模板字段失败', e)
      }
    },
    downloadPdf() {
      const reportId = this.$route.query.reportId
      if (!reportId) return
      const url = process.env.VUE_APP_BASE_API + '/report/reportList/public/downloadPdf?reportId=' + encodeURIComponent(reportId)
      const link = document.createElement('a')
      link.href = url
      link.download = (this.report.title || 'report') + '.pdf'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
    },
    getImgUrl(val) {
      if (!val) return ''
      if (val.startsWith('http')) return val
      return process.env.VUE_APP_BASE_API + val
    },
    getImageUrls(val) {
      if (!val) return []
      return val.split(',').map(s => s.trim()).filter(s => s).map(p => this.getImgUrl(p))
    },
    previewImg(val) {
      const url = this.getImgUrl(val)
      if (url) window.open(url, '_blank')
    }
  }
}
</script>

<style scoped>
.public-report-page {
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 16px 24px;
}

.report-card {
  width: 100%;
  max-width: 640px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  padding: 40px 48px;
}

.report-title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  text-align: center;
  margin-bottom: 16px;
  line-height: 1.4;
}

.divider {
  height: 2px;
  background: #409EFF;
  border-radius: 1px;
  margin-bottom: 24px;
}

.field-list {
  margin-bottom: 32px;
}

.field-row {
  display: flex;
  padding: 8px 0;
  font-size: 14px;
  line-height: 1.6;
  border-bottom: 1px dashed #EBEEF5;
}

.field-row:last-child {
  border-bottom: none;
}

.field-label {
  color: #606266;
  font-weight: 500;
  min-width: 80px;
  flex-shrink: 0;
}

.field-value {
  color: #303133;
  word-break: break-all;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.field-image { max-width: 200px; max-height: 150px; cursor: pointer; border-radius: 4px; border: 1px solid #EBEEF5; object-fit: cover; }
.field-image:hover { border-color: #409EFF; }

.action-area {
  text-align: center;
  padding-top: 16px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #E6A23C;
  color: #fff;
  border: none;
  padding: 10px 32px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-primary:hover {
  background: #d4902a;
}

.btn-primary i {
  font-size: 14px;
}

.loading-wrap,
.error-wrap {
  text-align: center;
  padding: 48px 0;
  color: #909399;
}

.error-title {
  font-size: 16px;
  color: #F56C6C;
  font-weight: 600;
  margin-bottom: 6px;
}

.error-desc {
  font-size: 13px;
  color: #909399;
}

.page-footer {
  margin-top: 24px;
  font-size: 12px;
  color: #C0C4CC;
}

@media (max-width: 600px) {
  .report-card {
    padding: 24px 20px;
  }
  .public-report-page {
    padding: 16px 12px 24px;
  }
}
</style>
