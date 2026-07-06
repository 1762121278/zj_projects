<template>
  <div class="public-report-page">
    <!-- 顶部 Banner -->
    <div class="banner">
      <div class="banner-overlay"></div>
      <div class="banner-content">
        <div class="banner-icon">
          <i class="el-icon-document-checked"></i>
        </div>
        <h2>检测报告查询平台</h2>
        <p>Test Report Verification System</p>
      </div>
    </div>

    <div class="report-container">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-wrap">
        <i class="el-icon-loading" style="font-size:28px;color:#409EFF"></i>
        <p>正在查询报告信息...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-wrap">
        <i class="el-icon-warning" style="font-size:48px;color:#F56C6C;margin-bottom:12px"></i>
        <div class="error-title">{{ error }}</div>
        <div class="error-desc">请检查二维码链接是否正确</div>
      </div>

      <!-- 报告内容 -->
      <template v-else-if="report">
        <div class="report-header">
          <div class="report-badge">
            <i class="el-icon-s-check"></i>
            <span>检测报告</span>
          </div>
          <h1 class="report-title">{{ report.title || '-' }}</h1>
          <div class="report-meta">
            <span class="meta-item">
              <i class="el-icon-office-building"></i>
              {{ report.companyName || '-' }}
            </span>
            <span class="meta-item">
              <i class="el-icon-collection-tag"></i>
              {{ report.reportNo || '-' }}
            </span>
          </div>
        </div>

        <div class="divider"></div>

        <!-- 动态字段表格 -->
        <div class="field-table">
          <div v-for="(item, idx) in displayFields" :key="idx" class="field-row">
            <div class="field-label">
              <div class="label-dot"></div>
              <span>{{ item.label }}</span>
            </div>
            <div class="field-value">
              <template v-if="item.fieldType === 'image' && item.value">
                <div class="image-gallery">
                  <img
                    v-for="(imgUrl, imgIdx) in getImageUrls(item.value)"
                    :key="imgIdx"
                    :src="imgUrl"
                    class="field-image"
                    @click="previewImg(imgUrl)"
                  />
                </div>
              </template>
              <template v-else>
                <span class="value-text">{{ item.value || '-' }}</span>
              </template>
            </div>
          </div>
        </div>

        <!-- PDF 查看按钮 -->
        <div v-if="report.pdfFile" class="action-area">
          <button class="btn-primary" @click="viewPdf">
            <i class="el-icon-document"></i>
            <span>报告查看</span>
            <span class="btn-sub">View Report</span>
          </button>
        </div>

        <!-- 底部提示 -->
        <div class="reminder">
          <div class="reminder-icon">
            <i class="el-icon-info"></i>
          </div>
          <div class="reminder-content">
            <div class="reminder-title">温馨提示</div>
            <p>二维码扫描结果仅显示此检测报告的状态，您可以下载报告进行验证。</p>
            <p>如有疑问，请联系检测机构。</p>
          </div>
        </div>
      </template>
    </div>

    <!-- 页脚 -->
    <div class="page-footer">
      <div class="footer-line"></div>
      <p>{{ report && report.companyName ? report.companyName : '之检报告管理系统' }}</p>
      <p class="footer-sub">本系统由之检科技提供技术支持</p>
    </div>

    <!-- PDF 预览（移动端） -->
    <div v-if="pdfVisible" class="pdf-overlay" @click.self="closePdf">
      <div class="pdf-container">
        <div class="pdf-header">
          <span class="pdf-title">{{ report.title || '报告预览' }}</span>
          <button class="pdf-close" @click="closePdf">
            <i class="el-icon-close"></i>
          </button>
        </div>
        <iframe v-if="pdfSrc" :src="pdfSrc" class="pdf-frame"></iframe>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'PublicReportHfy',
  data() {
    return {
      loading: true,
      error: '',
      report: null,
      templateFields: [],
      pdfVisible: false,
      pdfSrc: ''
    }
  },
  computed: {
    displayFields() {
      if (!this.report || this.templateFields.length === 0) return []
      const content = this.parseReportContent(this.report.reportContent)
      const fields = []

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
        const res = await instance.get('/report/reportList/public/detail', {
          params: { reportId }
        })
        if (res.data && res.data.code === 200) {
          this.report = res.data.data
          if (this.report.templateId) {
            await this.loadTemplateFields(this.report.templateId)
          }
          // 移动端自动打开 PDF 预览
          if (this.isMobile() && this.report.pdfFile) {
            this.viewPdf()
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
          this.templateFields = (res.data.data || []).sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0))
        }
      } catch (e) {
        console.error('加载模板字段失败', e)
      }
    },
    async viewPdf() {
      const reportId = this.$route.query.reportId
      if (!reportId) return
      const url = process.env.VUE_APP_BASE_API + '/report/reportList/public/downloadPdf?reportId=' + encodeURIComponent(reportId)
      try {
        const res = await axios.get(url, { responseType: 'blob' })
        const pdfUrl = URL.createObjectURL(res.data)
        if (this.isMobile()) {
          this.pdfSrc = pdfUrl
          this.pdfVisible = true
        } else {
          const newWindow = window.open('', '_blank')
          if (newWindow) {
            newWindow.document.write(`
              <html>
                <head><title>${this.report.title || '报告预览'}</title>
                <style>body{margin:0;padding:0;overflow:hidden;}</style>
                </head>
                <body>
                  <iframe src="${pdfUrl}" style="width:100vw;height:100vh;border:none;"></iframe>
                </body>
              </html>
            `)
            newWindow.document.close()
          }
        }
      } catch (e) {
        this.$message.error('PDF 加载失败')
      }
    },
    closePdf() {
      this.pdfVisible = false
      if (this.pdfSrc) {
        URL.revokeObjectURL(this.pdfSrc)
        this.pdfSrc = ''
      }
    },
    isMobile() {
      return /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent)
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
  background: #f0f2f5;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 顶部 Banner */
.banner {
  width: 100%;
  height: 200px;
  background: linear-gradient(135deg, #1e3a5f 0%, #2c5282 40%, #3182ce 100%);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.banner::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background-image:
    radial-gradient(circle at 20% 80%, rgba(255,255,255,0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255,255,255,0.06) 0%, transparent 50%);
}

.banner-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><circle cx="50" cy="50" r="40" fill="none" stroke="rgba(255,255,255,0.05)" stroke-width="0.5"/></svg>');
  background-size: 60px 60px;
}

.banner-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #fff;
}

.banner-icon {
  width: 56px;
  height: 56px;
  background: rgba(255,255,255,0.15);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
  backdrop-filter: blur(4px);
  border: 1px solid rgba(255,255,255,0.2);
}

.banner-icon i {
  font-size: 28px;
  color: #fff;
}

.banner-content h2 {
  font-size: 26px;
  font-weight: 600;
  margin-bottom: 6px;
  letter-spacing: 3px;
}

.banner-content p {
  font-size: 13px;
  color: rgba(255,255,255,0.65);
  letter-spacing: 1.5px;
}

/* 报告容器 */
.report-container {
  width: 100%;
  max-width: 680px;
  background: #fff;
  margin-top: -30px;
  border-radius: 12px 12px 0 0;
  padding: 36px 44px 40px;
  box-shadow: 0 -4px 20px rgba(0,0,0,0.06);
  flex: 1;
}

.report-header {
  text-align: center;
  margin-bottom: 8px;
}

.report-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #ecf5ff;
  color: #409EFF;
  font-size: 12px;
  font-weight: 600;
  padding: 5px 14px;
  border-radius: 20px;
  margin-bottom: 14px;
  letter-spacing: 1px;
}

.report-badge i {
  font-size: 14px;
}

.report-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a202c;
  margin: 0 0 12px;
  line-height: 1.4;
}

.report-meta {
  display: flex;
  justify-content: center;
  gap: 24px;
  flex-wrap: wrap;
}

.meta-item {
  font-size: 13px;
  color: #718096;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.meta-item i {
  font-size: 14px;
  color: #a0aec0;
}

.divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
  margin: 20px 0 24px;
}

/* 字段表格 */
.field-table {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 28px;
}

.field-row {
  display: flex;
  border-bottom: 1px solid #edf2f7;
}

.field-row:last-child {
  border-bottom: none;
}

.field-label {
  width: 130px;
  background: #f7fafc;
  padding: 12px 16px;
  flex-shrink: 0;
  border-right: 1px solid #edf2f7;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #4a5568;
  font-weight: 500;
}

.label-dot {
  width: 6px;
  height: 6px;
  background: #3182ce;
  border-radius: 50%;
  flex-shrink: 0;
}

.field-value {
  flex: 1;
  padding: 12px 16px;
  font-size: 14px;
  color: #1a202c;
  display: flex;
  align-items: center;
  word-break: break-all;
  min-height: 44px;
}

.value-text {
  line-height: 1.6;
}

.image-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.field-image {
  max-width: 180px;
  max-height: 140px;
  cursor: pointer;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  object-fit: cover;
  transition: all 0.25s ease;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}

.field-image:hover {
  border-color: #3182ce;
  box-shadow: 0 4px 12px rgba(49,130,206,0.15);
  transform: translateY(-2px);
}

/* 操作按钮 */
.action-area {
  text-align: center;
  padding: 8px 0 24px;
}

.btn-primary {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  background: #3182ce;
  color: #fff;
  border: none;
  padding: 14px 48px;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: 0 4px 14px rgba(49,130,206,0.3);
}

.btn-primary:hover {
  background: #2b6cb0;
  box-shadow: 0 6px 20px rgba(49,130,206,0.4);
  transform: translateY(-2px);
}

.btn-primary i {
  font-size: 20px;
  margin-bottom: 2px;
}

.btn-sub {
  font-size: 11px;
  font-weight: 400;
  color: rgba(255,255,255,0.7);
  letter-spacing: 0.5px;
}

/* 温馨提示 */
.reminder {
  background: #f7fafc;
  border-radius: 8px;
  padding: 16px 20px;
  display: flex;
  gap: 12px;
  align-items: flex-start;
  border: 1px solid #e2e8f0;
}

.reminder-icon {
  width: 32px;
  height: 32px;
  background: #ebf8ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.reminder-icon i {
  font-size: 16px;
  color: #3182ce;
}

.reminder-content {
  flex: 1;
}

.reminder-title {
  font-size: 13px;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 6px;
}

.reminder-content p {
  font-size: 12px;
  color: #718096;
  line-height: 1.7;
  margin: 0;
}

/* 页脚 */
.page-footer {
  width: 100%;
  max-width: 680px;
  background: #fff;
  text-align: center;
  padding: 20px 16px 24px;
}

.footer-line {
  height: 1px;
  background: linear-gradient(90deg, transparent, #e2e8f0, transparent);
  margin-bottom: 14px;
}

.page-footer p {
  margin: 0;
  font-size: 13px;
  color: #4a5568;
  font-weight: 500;
}

.footer-sub {
  font-size: 11px !important;
  color: #a0aec0 !important;
  margin-top: 4px !important;
  font-weight: 400 !important;
}

/* 加载/错误状态 */
.loading-wrap,
.error-wrap {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.loading-wrap p {
  margin-top: 14px;
  font-size: 14px;
  color: #718096;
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

.pdf-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.6);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.pdf-container {
  width: 100%;
  max-width: 960px;
  height: 90vh;
  background: #fff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0,0,0,0.2);
}

.pdf-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #e2e8f0;
  flex-shrink: 0;
}

.pdf-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a202c;
}

.pdf-close {
  background: none;
  border: none;
  font-size: 20px;
  color: #a0aec0;
  cursor: pointer;
  padding: 4px;
  line-height: 1;
}

.pdf-close:hover {
  color: #F56C6C;
}

.pdf-frame {
  flex: 1;
  width: 100%;
  border: none;
}

/* 响应式 */
@media (max-width: 600px) {
  .banner {
    height: 160px;
  }
  .banner-content h2 {
    font-size: 20px;
  }
  .report-container {
    padding: 24px 20px 32px;
    margin-top: -20px;
  }
  .report-title {
    font-size: 18px;
  }
  .field-label {
    width: 100px;
    padding: 10px 12px;
  }
  .field-value {
    padding: 10px 12px;
  }
  .btn-primary {
    padding: 12px 36px;
  }
  .pdf-overlay {
    padding: 0;
  }
  .pdf-container {
    height: 100vh;
    border-radius: 0;
    max-width: 100%;
  }
}
</style>
