<template>
  <div class="zd-report-page">
    <!-- Logo -->
    <div class="zd-logo">
      <div class="logo-text">
        <span class="logo-c">C</span><span class="logo-t1">T</span><span class="logo-t2">T</span>
      </div>
      <div class="logo-sub">中鼎检测</div>
    </div>

    <!-- Banner -->
    <div class="zd-banner">
      <img src="/static/images/zd-banner.jpg" alt="banner" />
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="zd-loading">
      <i class="el-icon-loading"></i> 加载中...
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="zd-error">
      <div class="error-title">{{ error }}</div>
      <div class="error-desc">请检查二维码链接是否正确</div>
    </div>

    <!-- 报告内容 -->
    <template v-else-if="report">
      <div class="zd-result-title">报告查询结果:</div>

      <div class="zd-info-table">
        <div class="info-row">
          <div class="info-label">
            <div>报告编号</div>
            <div class="info-en">Report No.</div>
          </div>
          <div class="info-value">{{ report.reportNo || report.sampleNo || '-' }}</div>
        </div>
        <div class="info-row">
          <div class="info-label">
            <div>报告日期</div>
            <div class="info-en">Report Date</div>
          </div>
          <div class="info-value">{{ formatDate(report.reportDate || report.createTime) }}</div>
        </div>
        <div class="info-row">
          <div class="info-label">
            <div>报告状态</div>
            <div class="info-en">Report Status</div>
          </div>
          <div class="info-value">
            <span :class="statusClass">{{ reportStatusText }}</span>
          </div>
        </div>
      </div>

      <!-- 按钮区域 -->
      <div class="zd-actions" v-if="report.pdfFile">
        <button class="btn-download" @click="downloadPdf">
          报告下载/Download
        </button>
        <button class="btn-preview" @click="previewPdf">
          报告预览/Preview
        </button>
      </div>

      <!-- 提醒 -->
      <div class="zd-reminder">
        <div class="reminder-title">提醒 Reminder:</div>
        <ul>
          <li>
            二维码的扫描结果仅显示此检测报告的状态，您可以下载报告或预览报告进行验证<br/>
            <span class="reminder-en">The QR-Code scanned result only indicates the effective status of the corresponding test report, you can download and/or preview the test report for verification.</span>
          </li>
          <li>
            如有疑问，请联系我们。<br/>
            <span class="reminder-en">Any inquiry, please contact us.</span>
          </li>
        </ul>
      </div>
    </template>

    <!-- 页脚 -->
    <div class="zd-footer">
      <div>联系我们：400-882-9369</div>
      <div>https://www.cttlab.com.zdfy.cn</div>
      <div>Copyright © 2019 中鼎检测技术有限公司</div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'ZhongdingReport',
  data() {
    return {
      loading: true,
      error: '',
      report: null
    }
  },
  computed: {
    reportStatusText() {
      const status = this.report ? this.report.reportStatus || this.report.inspectStatus : ''
      if (status === '1' || status === '有效' || status === 'Valid') return '报告有效'
      if (status === '0' || status === '无效' || status === 'Invalid') return '报告无效'
      return status || '-'
    },
    statusClass() {
      const status = this.report ? this.report.reportStatus || this.report.inspectStatus : ''
      if (status === '1' || status === '有效' || status === 'Valid') return 'status-valid'
      if (status === '0' || status === '无效' || status === 'Invalid') return 'status-invalid'
      return ''
    }
  },
  created() {
    this.loadReport()
  },
  methods: {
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
        } else {
          this.error = (res.data && res.data.msg) || '报告不存在'
        }
      } catch (err) {
        this.error = '加载报告失败，请稍后重试'
      } finally {
        this.loading = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const d = new Date(dateStr)
      if (isNaN(d.getTime())) return dateStr
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return y + '-' + m + '-' + day
    },
    async downloadPdf() {
      const reportId = this.$route.query.reportId
      if (!reportId) return
      const url = process.env.VUE_APP_BASE_API + '/report/reportList/public/downloadPdf?reportId=' + encodeURIComponent(reportId)

      try {
        const res = await axios.get(url, { responseType: 'blob' })
        const blob = new Blob([res.data], { type: 'application/pdf' })
        const blobUrl = URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = blobUrl
        link.download = (this.report && this.report.title ? this.report.title : 'report') + '.pdf'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(blobUrl)
      } catch (e) {
        this.$message.error('下载失败')
      }
    },
    previewPdf() {
      const reportId = this.$route.query.reportId
      if (!reportId) return
      const url = process.env.VUE_APP_BASE_API + '/report/reportList/public/downloadPdf?reportId=' + encodeURIComponent(reportId)
      const absoluteUrl = new URL(url, window.location.href).href
      window.open('/pdf-viewer.html?url=' + encodeURIComponent(absoluteUrl), '_blank')
    }
  }
}
</script>

<style scoped>
.zd-report-page {
  min-height: 100vh;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* Logo */
.zd-logo {
  width: 100%;
  max-width: 960px;
  padding: 20px 24px 10px;
}
.logo-text {
  font-size: 42px;
  font-weight: 900;
  line-height: 1;
}
.logo-c { color: #000; }
.logo-t1 { color: #c41230; }
.logo-t2 { color: #c41230; }
.logo-sub {
  font-size: 12px;
  color: #666;
  margin-top: 2px;
  letter-spacing: 2px;
}

/* Banner */
.zd-banner {
  width: 100%;
  max-width: 960px;
  height: 200px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.zd-banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 加载与错误 */
.zd-loading, .zd-error {
  text-align: center;
  padding: 48px 0;
  color: #909399;
  width: 100%;
  max-width: 960px;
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

/* 标题 */
.zd-result-title {
  width: 100%;
  max-width: 960px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  padding: 20px 24px 10px;
  border-bottom: 1px solid #ddd;
  margin-bottom: 0;
}

/* 信息表格 */
.zd-info-table {
  width: 100%;
  max-width: 960px;
  border: 1px solid #ccc;
  border-top: none;
}
.info-row {
  display: flex;
  border-bottom: 1px solid #ccc;
}
.info-row:last-child {
  border-bottom: none;
}
.info-label {
  width: 140px;
  background: #f2f2f2;
  padding: 10px 12px;
  font-size: 13px;
  color: #333;
  font-weight: 500;
  border-right: 1px solid #ccc;
  flex-shrink: 0;
}
.info-en {
  font-size: 11px;
  color: #666;
  margin-top: 2px;
}
.info-value {
  flex: 1;
  padding: 10px 12px;
  font-size: 13px;
  color: #333;
  display: flex;
  align-items: center;
}
.status-valid { color: #67C23A; font-weight: 600; }
.status-invalid { color: #F56C6C; font-weight: 600; }

/* 按钮 */
.zd-actions {
  width: 100%;
  max-width: 960px;
  display: flex;
  justify-content: center;
  gap: 40px;
  padding: 24px;
  border: 1px solid #ccc;
  border-top: none;
}
.btn-download, .btn-preview {
  padding: 8px 24px;
  font-size: 13px;
  border: 1px solid #999;
  background: #fff;
  color: #333;
  cursor: pointer;
  border-radius: 2px;
  transition: all 0.2s;
}
.btn-download:hover, .btn-preview:hover {
  background: #f5f5f5;
  border-color: #666;
}

/* 提醒 */
.zd-reminder {
  width: 100%;
  max-width: 960px;
  padding: 16px 24px;
  font-size: 12px;
  color: #666;
}
.reminder-title {
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}
.zd-reminder ul {
  padding-left: 16px;
  margin: 0;
}
.zd-reminder li {
  margin-bottom: 6px;
  line-height: 1.6;
}
.reminder-en {
  color: #999;
  font-size: 11px;
}

/* 页脚 */
.zd-footer {
  width: 100%;
  max-width: 960px;
  background: #c41230;
  color: #fff;
  text-align: center;
  padding: 12px 24px;
  font-size: 12px;
  line-height: 1.8;
  margin-top: auto;
}

@media (max-width: 600px) {
  .zd-logo { padding: 16px 16px 8px; }
  .zd-banner { height: 140px; }
  .zd-result-title { padding: 16px 16px 8px; }
  .info-label { width: 110px; padding: 8px 10px; }
  .info-value { padding: 8px 10px; }
  .zd-actions { gap: 20px; padding: 16px; }
  .zd-reminder { padding: 12px 16px; }
  .zd-footer { padding: 10px 16px; }
}
</style>
