<template>
  <div class="report-query-container">
    <div class="split-left">
      <div class="app-container" style="padding:0">
        <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
          <el-form-item label="报告编号" prop="reportNo">
            <el-input v-model="queryParams.reportNo" placeholder="模糊查询" clearable @keyup.enter.native="handleQuery" />
          </el-form-item>
          <el-form-item label="报告名称" prop="title">
            <el-input v-model="queryParams.title" placeholder="模糊查询" clearable @keyup.enter.native="handleQuery" />
          </el-form-item>
          <el-form-item label="公司" prop="companyId">
            <el-select v-model="queryParams.companyId" placeholder="请选择" clearable>
              <el-option v-for="c in companies" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table v-loading="loading" :data="reportList" highlight-current-row @row-click="selectReport">
          <el-table-column label="报告编号" prop="reportNo" min-width="170" show-overflow-tooltip />
          <el-table-column label="报告名称" prop="title" min-width="140" show-overflow-tooltip />
          <el-table-column label="公司" prop="companyName" min-width="100" />
          <el-table-column label="模板" prop="templateName" min-width="100" />
          <el-table-column label="更新时间" prop="updateTime" min-width="140" />
        </el-table>

        <pagination :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
      </div>
    </div>

    <div class="split-right">
      <div v-if="selected" class="detail-panel">
        <h3 style="font-weight:700">{{ selected.title }} <el-tag size="small" type="primary" style="margin-left:100px;vertical-align:middle">{{ selected.templateName }}</el-tag></h3>
        <p class="detail-subtitle">{{ selected.reportNo }} · {{ selected.companyName }}</p>

        <div class="info-table" style="margin-top:16px">
          <div class="info-row">
            <div class="info-label">二维码跳转域名</div>
            <div class="info-value">{{ selected.qrDomain || '-' }}</div>
          </div>
          <div class="info-row">
            <div class="info-label">二维码跳转地址</div>
            <div class="info-value">
              <a v-if="selected.qrUrl" :href="selected.qrUrl" target="_blank">{{ selected.qrUrl }}</a>
              <span v-else>-</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-label">PDF附件</div>
            <div class="info-value">
              <el-link v-if="selected.pdfFile" type="primary" @click="downloadPdf">
                <i class="el-icon-document"></i> {{ getFileName(selected.pdfFile) }}
              </el-link>
              <span v-else>-</span>
            </div>
          </div>
          <div class="info-row">
            <div class="info-label">备注</div>
            <div class="info-value">{{ selected.remark || '-' }}</div>
          </div>
        </div>

        <div ref="qrRef" style="margin:16px 0;text-align:center"></div>

        <div class="section-title">报告内容</div>
        <div class="info-table">
          <template v-if="reportFields.length > 0">
            <div v-for="field in reportFields" :key="field.fieldKey" class="info-row">
              <div class="info-label">{{ field.label }}</div>
              <div class="info-value">
                <template v-if="field.fieldType === 'image' && getFieldDisplayValue(field) !== '-'">
                  <div class="image-list">
                    <img
                      v-for="(imgUrl, imgIdx) in getImageUrls(getFieldDisplayValue(field))"
                      :key="imgIdx"
                      :src="imgUrl"
                      class="preview-image"
                      @click="previewImage(imgUrl)"
                    />
                  </div>
                </template>
                <template v-else>
                  {{ getFieldDisplayValue(field) }}
                </template>
              </div>
            </div>
          </template>
          <div v-else class="info-row">
            <div class="info-label">提示</div>
            <div class="info-value" style="color:#909399">暂无报告内容</div>
          </div>
        </div>
      </div>
      <div v-else class="empty-hint">
        <i class="el-icon-info" style="font-size:48px;color:#C0C4CC"></i>
        <p>请选择一条报告查看详情</p>
      </div>
    </div>
  </div>
</template>

<script>
import QRCode from 'qrcode'
import request from '@/utils/request'
import { listReportQuery } from '@/api/report/reportQuery'
import { listCompanyAll } from '@/api/report/company'
import { getTemplateFields } from '@/api/report/reportList'

export default {
  name: 'ReportQuery',
  data() {
    return {
      loading: true,
      showSearch: true,
      reportList: [],
      total: 0,
      companies: [],
      selected: null,
      reportFields: [],
      reportFieldValues: {},
      queryParams: { pageNum: 1, pageSize: 10, reportNo: '', title: '', companyId: null }
    }
  },
  created() {
    listCompanyAll().then(res => { this.companies = res.data || [] })
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listReportQuery(this.queryParams).then(res => {
        this.reportList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.queryParams = { pageNum: 1, pageSize: 10, reportNo: '', title: '', companyId: null }; this.handleQuery() },
    getFileName(filePath) {
      if (!filePath) return ''
      const idx = filePath.lastIndexOf('/')
      return idx >= 0 ? filePath.substring(idx + 1) : filePath
    },
    downloadPdf() {
      if (!this.selected || !this.selected.id) return
      request({
        url: '/report/reportList/downloadPdf/' + this.selected.id,
        method: 'get',
        responseType: 'blob'
      }).then(res => {
        const blob = new Blob([res], { type: 'application/pdf' })
        const link = document.createElement('a')
        link.href = URL.createObjectURL(blob)
        link.download = this.getFileName(this.selected.pdfFile) || 'report.pdf'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        URL.revokeObjectURL(link.href)
      }).catch(() => {
        this.$message.error('PDF下载失败')
      })
    },
    selectReport(row) {
      this.selected = row
      this.reportFields = []
      this.reportFieldValues = {}
      // 解析 reportContent 中的字段值
      if (row.reportContent) {
        try {
          this.reportFieldValues = JSON.parse(row.reportContent) || {}
        } catch (e) {
          this.reportFieldValues = {}
        }
      }
      // 根据模板ID加载字段定义
      if (row.templateId) {
        getTemplateFields(row.templateId).then(res => {
          this.reportFields = (res.data || []).sort((a, b) => a.sortOrder - b.sortOrder)
        })
      }
      this.$nextTick(() => {
        if (this.$refs.qrRef) {
          this.$refs.qrRef.innerHTML = ''
          const canvas = document.createElement('canvas')
          this.$refs.qrRef.appendChild(canvas)
          const url = row.qrUrl || row.qrDomain || row.reportNo
          QRCode.toCanvas(canvas, url, { width: 180 })
        }
      })
    },
    getFieldDisplayValue(field) {
      const val = this.reportFieldValues[field.fieldKey]
      if (val === undefined || val === null || val === '') return '-'
      return val
    },
    getImgUrl(val) {
      if (!val || val === '-') return ''
      if (val.startsWith('http')) return val
      return process.env.VUE_APP_BASE_API + val
    },
    getImageUrls(val) {
      if (!val || val === '-') return []
      return val.split(',').map(s => s.trim()).filter(s => s).map(p => this.getImgUrl(p))
    },
    previewImage(url) {
      if (url) window.open(url, '_blank')
    }
  }
}
</script>

<style scoped>
.report-query-container { display: flex; height: calc(100vh - 100px); }
.split-left { flex: 1; overflow-y: auto; padding: 20px; border-right: 1px solid #e8e8e8; min-width: 0; }
.split-right { width: 380px; flex-shrink: 0; overflow-y: auto; padding: 20px; background: #fafafa; }
.detail-panel h3 { margin: 0 0 4px; font-size: 18px; color: #303133; }
.detail-subtitle { font-size: 12px; color: #909399; margin-bottom: 12px; }
.empty-hint { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%; color: #909399; }
.empty-hint p { margin-top: 12px; }

.info-table { border: 1px solid #dcdfe6; border-radius: 4px; overflow: hidden; }
.info-row { display: flex; border-bottom: 1px solid #ebeef5; }
.info-row:last-child { border-bottom: none; }
.info-label { width: 110px; background-color: #f5f7fa; padding: 10px 12px; color: #606266; font-size: 13px; border-right: 1px solid #ebeef5; flex-shrink: 0; }
.info-value { flex: 1; padding: 10px 12px; color: #303133; font-size: 13px; word-break: break-all; }
.info-value a { color: #409eff; text-decoration: none; }
.section-title { font-size: 14px; font-weight: 700; color: #303133; margin: 16px 0 10px; }
.image-list { display: flex; flex-wrap: wrap; gap: 8px; }
.preview-image { max-width: 200px; max-height: 150px; cursor: pointer; border-radius: 4px; border: 1px solid #ebeef5; object-fit: cover; }
.preview-image:hover { border-color: #409EFF; }
</style>
