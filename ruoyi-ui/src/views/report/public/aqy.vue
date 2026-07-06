<template>
  <div class="aqy-report-page">
    <!-- 顶部 Banner -->
    <div class="banner">
      <div class="banner-overlay"></div>
      <div class="banner-content">
        <h2>检测报告查询平台</h2>
        <p>Test Report Verification System</p>
      </div>
    </div>

    <div class="report-container">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-wrap">
        <i class="el-icon-loading" style="font-size:24px"></i>
        <p>正在查询报告信息...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error-wrap">
        <i class="el-icon-warning" style="font-size:48px;color:#E6A23C;margin-bottom:12px"></i>
        <div class="error-title">{{ error }}</div>
        <div class="error-desc">请检查二维码链接是否正确</div>
      </div>

      <!-- 报告内容 -->
      <template v-else-if="report">
        <h1 class="result-title">报告查询结果：</h1>

        <!-- 字段表格 -->
        <div class="field-table">
          <div v-for="(item, idx) in displayFields" :key="idx" class="field-row">
            <div class="field-label">
              <div class="label-cn">{{ item.label }}</div>
              <div class="label-en">{{ item.enLabel }}</div>
            </div>
            <div class="field-value">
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
              </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-area">
          <button class="btn-download" @click="downloadPdf">
            <i class="el-icon-download"></i>
            <span>报告下载</span>
            <span class="btn-en">/ Download</span>
          </button>
          <button class="btn-preview" @click="previewPdf">
            <i class="el-icon-view"></i>
            <span>报告预览</span>
            <span class="btn-en">/ Preview</span>
          </button>
        </div>

        <!-- 提醒说明 -->
        <div class="reminder">
          <div class="reminder-title">提醒 Reminder：</div>
          <ul>
            <li>
              二维码的扫描结果仅显示此检测报告的状态，您可以下载报告或预览报告进行验证<br>
              <span class="en">The QR-Code scanned result only indicates the effective status of the corresponding test report, you can download and/or preview the test report for verification.</span>
            </li>
            <li>
              如有疑问，请联系我们。<br>
              <span class="en">Any inquiry, please contact us.</span>
            </li>
          </ul>
        </div>
      </template>
    </div>

    <!-- 页脚 -->
    <div class="page-footer">
      {{ report && report.companyName ? report.companyName : '检测报告查询平台' }}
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
  name: 'PublicReportAqy',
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
      if (!this.report) return []
      const content = this.parseReportContent(this.report.reportContent)
      const fields = []

      // 系统固定字段（优先展示）
      const systemFields = [
        { key: 'reportNo', label: '报告编号', enLabel: 'Report No.', value: this.report.reportNo }
      ]

      systemFields.forEach(f => {
        fields.push({ label: f.label, enLabel: f.enLabel, value: f.value })
      })

      // 模板动态字段
      if (this.templateFields.length > 0) {
        this.templateFields.forEach(field => {
          const key = field.fieldKey
          const label = field.label
          const fieldType = field.fieldType
          const enLabel = this.getEnLabel(key)
          let value = content[key]
          if (value === undefined || value === null || value === '') {
            if (key === 'sampleName') value = this.report.sampleName
            else if (key === 'sampleNo') value = this.report.sampleNo
            else if (key === 'testStatus') value = this.report.inspectStatus
          }
          fields.push({ label, fieldType, enLabel, value: value || '' })
        })
      } else {
        // 兜底：如果没有模板字段，显示基础信息
        fields.push(
          { label: '报告日期', enLabel: 'Report Date', value: this.report.createTime ? this.report.createTime.substring(0, 10) : '' },
          { label: '报告状态', enLabel: 'Report Status', value: this.report.inspectStatus || '报告有效 / Valid' }
        )
      }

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
    getEnLabel(key) {
      const map = {
        reportNo: 'Report No.',
        sampleName: 'Sample Name',
        sampleNo: 'Sample No.',
        testStatus: 'Report Status',
        jianyanleixing: 'Test Type',
        yangpinzhuangtai: 'Sample Status',
        client: 'Client',
        shoujindanwei: 'Inspected Unit',
        prodUnit: 'Production Unit',
        dueDate: 'Due Date'
      }
      return map[key] || key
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
            this.previewPdf()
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
    async previewPdf() {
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
.aqy-report-page {
  min-height: 100vh;
  background: #f8f9fa;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 顶部 Banner */
.banner {
  width: 100%;
  height: 180px;
  background: linear-gradient(135deg, #1a365d 0%, #2c5282 40%, #3182ce 100%);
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

.banner-content h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 6px;
  letter-spacing: 2px;
}

.banner-content p {
  font-size: 13px;
  color: rgba(255,255,255,0.7);
  letter-spacing: 1px;
}

/* 报告容器 */
.report-container {
  width: 100%;
  max-width: 680px;
  background: #fff;
  margin-top: -20px;
  border-radius: 8px 8px 0 0;
  padding: 32px 40px 40px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.04);
  flex: 1;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  text-align: center;
  margin-bottom: 20px;
}

/* 字段表格 */
.field-table {
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 24px;
}

.field-row {
  display: flex;
  border-bottom: 1px solid #DCDFE6;
}

.field-row:last-child {
  border-bottom: none;
}

.field-label {
  width: 120px;
  background: #F5F7FA;
  padding: 10px 12px;
  flex-shrink: 0;
  border-right: 1px solid #DCDFE6;
}

.label-cn {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.label-en {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
}

.field-value {
  flex: 1;
  padding: 10px 14px;
  font-size: 13px;
  color: #303133;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  word-break: break-all;
}
.field-image { max-width: 200px; max-height: 150px; cursor: pointer; border-radius: 4px; border: 1px solid #DCDFE6; object-fit: cover; }
.field-image:hover { border-color: #409EFF; }

/* 操作按钮 */
.action-area {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.action-area button {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 14px 0;
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: #606266;
}

.action-area button:hover {
  border-color: #409EFF;
  color: #409EFF;
  background: #F5F7FA;
}

.action-area button i {
  font-size: 20px;
  margin-bottom: 2px;
}

.btn-en {
  font-size: 11px;
  color: #909399;
}

/* 提醒说明 */
.reminder {
  background: #F5F7FA;
  border-radius: 4px;
  padding: 14px 18px;
}

.reminder-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 8px;
}

.reminder ul {
  list-style: disc;
  padding-left: 18px;
  margin: 0;
}

.reminder li {
  font-size: 12px;
  color: #606266;
  line-height: 1.7;
  margin-bottom: 6px;
}

.reminder li:last-child {
  margin-bottom: 0;
}

.reminder .en {
  color: #909399;
}

/* 加载/错误状态 */
.loading-wrap,
.error-wrap {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.loading-wrap p {
  margin-top: 12px;
  font-size: 14px;
}

.error-title {
  font-size: 16px;
  color: #E6A23C;
  font-weight: 600;
  margin-bottom: 6px;
}

.error-desc {
  font-size: 13px;
  color: #909399;
}

/* 页脚 */
.page-footer {
  width: 100%;
  max-width: 680px;
  background: #fff;
  text-align: center;
  padding: 16px;
  font-size: 12px;
  color: #C0C4CC;
  border-top: 1px solid #EBEEF5;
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
  border-bottom: 1px solid #DCDFE6;
  flex-shrink: 0;
}

.pdf-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.pdf-close {
  background: none;
  border: none;
  font-size: 20px;
  color: #909399;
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
    height: 140px;
  }
  .banner-content h2 {
    font-size: 20px;
  }
  .report-container {
    padding: 24px 20px 32px;
  }
  .field-label {
    width: 100px;
    padding: 8px 10px;
  }
  .field-value {
    padding: 8px 10px;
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
