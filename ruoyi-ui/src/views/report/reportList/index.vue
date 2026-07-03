<template>
  <div class="app-container">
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

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['report:reportList:add']">新增报告</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" icon="el-icon-download" @click="handleExport" v-hasPermi="['report:reportList:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="reportList" row-key="id">
      <el-table-column label="报告编号" prop="reportNo" min-width="150" show-overflow-tooltip />
      <el-table-column label="报告名称" prop="title" min-width="150" show-overflow-tooltip />
      <el-table-column label="公司" prop="companyName" min-width="80" />
      <el-table-column label="模板" prop="templateName" min-width="80" />
      <el-table-column label="PDF附件" min-width="150" show-overflow-tooltip>
        <template slot-scope="scope">
          <span v-if="scope.row.pdfFile">{{ getFileName(scope.row.pdfFile) }}</span>
          <span v-else style="color:#909399">-</span>
        </template>
      </el-table-column>
      <el-table-column label="二维码域名" prop="qrDomain" min-width="180" show-overflow-tooltip />
      <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" align="center" width="180">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-picture-outline" @click="showQr(scope.row)">二维码</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['report:reportList:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['report:reportList:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="550px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="报告编号" prop="reportNo">
          <el-input v-model="form.reportNo" placeholder="报告编号" />
        </el-form-item>
        <el-form-item label="报告名称" prop="title">
          <el-input v-model="form.title" placeholder="报告名称" />
        </el-form-item>
        <el-form-item label="公司" prop="companyId">
          <el-select v-model="form.companyId" placeholder="选择公司" @change="onCompanyChange">
            <el-option v-for="c in companies" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="模板" prop="templateId">
          <el-select v-model="form.templateId" placeholder="选择模板" @change="onTemplateChange">
            <el-option v-for="t in templates" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="PDF附件">
          <el-upload
            ref="upload"
            action="#"
            :auto-upload="false"
            :limit="1"
            :on-change="handlePdfChange"
            :on-remove="handlePdfRemove"
            :file-list="pdfFileList"
            accept=".pdf"
            drag
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">将PDF拖到此处，或<em>点击上传</em>，可保存后再补充</div>
            <div slot="tip" class="el-upload__tip">仅支持PDF文件</div>
          </el-upload>
        </el-form-item>

        <!-- 报告字段（根据模板动态渲染） -->
        <template v-if="templateFields.length > 0">
          <el-divider content-position="left">报告字段</el-divider>
          <el-form-item
            v-for="field in templateFields"
            :key="field.fieldKey"
            :label="field.label"
            :prop="'field_' + field.fieldKey"
            :rules="field.required === 1 ? [{ required: true, message: field.label + '不能为空', trigger: 'blur' }] : []"
          >
            <!-- 文本输入 -->
            <el-input
              v-if="field.fieldType === 'text'"
              v-model="form['field_' + field.fieldKey]"
              :placeholder="field.placeholder || '请输入' + field.label"
            />
            <!-- 文本域 -->
            <el-input
              v-else-if="field.fieldType === 'textarea'"
              v-model="form['field_' + field.fieldKey]"
              type="textarea"
              :rows="3"
              :placeholder="field.placeholder || '请输入' + field.label"
            />
            <!-- 数字 -->
            <el-input-number
              v-else-if="field.fieldType === 'number'"
              v-model="form['field_' + field.fieldKey]"
              :placeholder="field.placeholder || '请输入' + field.label"
              style="width:100%"
            />
            <!-- 日期选择 -->
            <el-date-picker
              v-else-if="field.fieldType === 'date'"
              v-model="form['field_' + field.fieldKey]"
              type="date"
              value-format="yyyy-MM-dd"
              :placeholder="field.placeholder || '请选择' + field.label"
              style="width:100%"
            />
            <!-- 日期时间 -->
            <el-date-picker
              v-else-if="field.fieldType === 'datetime'"
              v-model="form['field_' + field.fieldKey]"
              type="datetime"
              value-format="yyyy-MM-dd HH:mm:ss"
              :placeholder="field.placeholder || '请选择' + field.label"
              style="width:100%"
            />
            <!-- 下拉选择 -->
            <el-select
              v-else-if="field.fieldType === 'select'"
              v-model="form['field_' + field.fieldKey]"
              :placeholder="field.placeholder || '请选择' + field.label"
              style="width:100%"
            >
              <el-option
                v-for="opt in parseOptions(field.options)"
                :key="opt"
                :label="opt"
                :value="opt"
              />
            </el-select>
            <!-- 单选 -->
            <el-radio-group
              v-else-if="field.fieldType === 'radio'"
              v-model="form['field_' + field.fieldKey]"
            >
              <el-radio
                v-for="opt in parseOptions(field.options)"
                :key="opt"
                :label="opt"
              >{{ opt }}</el-radio>
            </el-radio-group>
            <!-- 图片上传 -->
            <div v-else-if="field.fieldType === 'image'" style="width:100%">
              <el-upload
                :action="uploadUrl"
                :headers="uploadHeaders"
                :file-list="imageFileLists[field.fieldKey] || []"
                :on-success="(res, file) => onImageUploadSuccess(field.fieldKey, res, file)"
                :on-remove="(file) => onImageRemove(field.fieldKey, file)"
                :on-preview="handleImagePreview"
                :before-upload="beforeImageUpload"
                list-type="picture-card"
                accept=".jpg,.jpeg,.png,.gif,.bmp,.webp"
              >
                <i class="el-icon-plus"></i>
              </el-upload>
            </div>
            <!-- 默认文本输入 -->
            <el-input
              v-else
              v-model="form['field_' + field.fieldKey]"
              :placeholder="field.placeholder || '请输入' + field.label"
            />
          </el-form-item>
        </template>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注" />
        </el-form-item>
        <el-form-item label="二维码域名">
          <el-input v-model="form.qrDomain" placeholder="报告保存后会根据报告编号生成二维码" disabled/>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 二维码弹窗 -->
    <el-dialog title="报告二维码" :visible.sync="qrVisible" width="400px" append-to-body>
      <div style="text-align:center;padding:10px 0">
        <!-- 二维码图片 -->
        <div ref="qrRef" style="display:inline-block"></div>
        <!-- 报告名称 -->
        <div style="font-size:16px;font-weight:bold;color:#303133;margin-top:12px">{{ qrTitle }}</div>
        <!-- 报告编号 -->
        <div style="font-size:14px;color:#606266;margin-top:4px">{{ qrReportNo }}</div>
        <!-- 链接 -->
        <div style="margin-top:12px">
          <el-link type="primary" :href="qrUrl" target="_blank" style="font-size:13px;word-break:break-all">
            {{ qrUrl }}
          </el-link>
        </div>
        <!-- 按钮区域 -->
        <div style="margin-top:16px;display:flex;justify-content:center;flex-wrap:wrap;gap:8px">
          <el-button size="small" @click="qrVisible = false">关闭</el-button>
          <el-button size="small" icon="el-icon-download" @click="saveQrCode">保存</el-button>
          <el-button size="small" icon="el-icon-document-copy" @click="copyQrLink">复制</el-button>
          <el-button size="small" type="primary" icon="el-icon-link" @click="openQrLink">打开链接</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import QRCode from 'qrcode'
import { getToken } from '@/utils/auth'
import { listReport, getReport, addReport, updateReport, delReport, getTemplateFields } from '@/api/report/reportList'
import { listCompanyAll } from '@/api/report/company'
import { listTemplateAll } from '@/api/report/template'

export default {
  name: 'ReportList',
  data() {
    return {
      loading: true,
      showSearch: true,
      ids: [],
      reportList: [],
      total: 0,
      title: '',
      open: false,
      companies: [],
      templates: [],
      qrVisible: false,
      qrUrl: '',
      qrTitle: '',
      qrReportNo: '',
      queryParams: { pageNum: 1, pageSize: 10, reportNo: '', title: '', companyId: null },
      form: {},
      pdfFileList: [],
      pdfFileRaw: null,
      pdfFileRemoved: false,
      templateFields: [],
      imageFileLists: {},
      uploadUrl: process.env.VUE_APP_BASE_API + '/common/upload',
      uploadHeaders: { Authorization: 'Bearer ' + getToken() },
      rules: { title: [{ required: true, message: '报告名称不能为空', trigger: 'blur' }] }
    }
  },
  created() {
    this.loadOptions()
    this.getList()
  },
  methods: {
    getFileName(filePath) {
      if (!filePath) return ''
      const idx = filePath.lastIndexOf('/')
      return idx >= 0 ? filePath.substring(idx + 1) : filePath
    },
    loadOptions() {
      listCompanyAll().then(res => { this.companies = res.data || [] })
      listTemplateAll().then(res => { this.templates = res.data || [] })
    },
    parseOptions(optionsStr) {
      if (!optionsStr) return []
      return optionsStr.split(/\n|\r\n/).map(s => s.trim()).filter(s => s)
    },
    getList() {
      this.loading = true
      listReport(this.queryParams).then(res => {
        console.log('报告列表数据：', res.rows ? res.rows.length : 0, '条，total:', res.total)
        this.reportList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.queryParams = { pageNum: 1, pageSize: 10, reportNo: '', title: '', companyId: null }; this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(item => item.id) },
    handleExport() {
      this.download('report/reportList/export', {
        ...this.queryParams
      }, '报告数据.xlsx')
    },
    onCompanyChange() {
      const c = this.companies.find(x => x.id === this.form.companyId)
      if (c) {
        this.form.companyName = c.name
        this.form.qrDomain = c.qrDomain || ''
        // 联动模板：根据公司配置的默认模板名称自动匹配模板
        if (c.defaultTemplate) {
          const t = this.templates.find(x => x.name === c.defaultTemplate)
          if (t) {
            this.form.templateId = t.id
            this.form.templateName = t.name
          } else {
            this.form.templateId = null
            this.form.templateName = ''
          }
        } else {
          this.form.templateId = null
          this.form.templateName = ''
        }
        // 触发模板字段加载
        this.onTemplateChange()
      }
    },
    onTemplateChange() {
      const t = this.templates.find(x => x.id === this.form.templateId)
      if (t) this.form.templateName = t.name
      if (this.form.templateId) {
        getTemplateFields(this.form.templateId).then(res => {
          this.templateFields = (res.data || []).sort((a, b) => a.sortOrder - b.sortOrder)
          this.templateFields.forEach(field => {
            const key = 'field_' + field.fieldKey
            if (this.form[key] === undefined || this.form[key] === null) {
              const defVal = field.fieldType === 'number' ? null : (field.defaultValue || '')
              this.$set(this.form, key, defVal)
            }
            if (field.fieldType === 'image') {
              this.initImageFileList(field.fieldKey, this.form[key] || '')
            }
          })
        })
      } else {
        this.templateFields = []
        this.imageFileLists = {}
      }
    },
    handleAdd() {
      this.reset()
      this.loadOptions()
      this.open = true
      this.title = '新增报告'
    },
    handleUpdate(row) {
      this.reset()
      this.loadOptions()
      getReport(row.id).then(res => {
        this.form = res.data
        // 回显已有PDF附件
        if (this.form.pdfFile) {
          const fileName = this.getFileName(this.form.pdfFile)
          this.pdfFileList = [{ name: fileName, url: this.form.pdfFile }]
        }
        // 从 reportContent 解析字段值到 form 上
        if (this.form.reportContent) {
          try {
            const content = JSON.parse(this.form.reportContent)
            if (content) {
              Object.keys(content).forEach(key => {
                this.$set(this.form, 'field_' + key, content[key])
              })
            }
          } catch (e) {
            // ignore
          }
        }
        // 加载模板字段（如果有模板ID）
        if (this.form.templateId) {
          getTemplateFields(this.form.templateId).then(tRes => {
            this.templateFields = (tRes.data || []).sort((a, b) => a.sortOrder - b.sortOrder)
            this.templateFields.forEach(field => {
              const key = 'field_' + field.fieldKey
              if (this.form[key] === undefined || this.form[key] === null) {
                const defVal = field.fieldType === 'number' ? null : (field.defaultValue || '')
                this.$set(this.form, key, defVal)
              }
              if (field.fieldType === 'image') {
                this.initImageFileList(field.fieldKey, this.form[key] || '')
              }
            })
          })
        }
        this.open = true
        this.title = '修改报告'
      })
    },
    handlePdfChange(file, fileList) {
      this.pdfFileRaw = file.raw
      this.pdfFileList = fileList
    },
    handlePdfRemove(file, fileList) {
      this.pdfFileRaw = null
      this.pdfFileList = fileList
      // 如果移除的是已有文件（不是新上传的），标记为已移除
      if (file.url && this.form.pdfFile) {
        this.pdfFileRemoved = true
      }
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        // 将动态字段值收集并转为 JSON 存入 reportContent
        const fieldData = {}
        this.templateFields.forEach(field => {
          const val = this.form['field_' + field.fieldKey]
          if (val !== undefined && val !== null && val !== '') {
            fieldData[field.fieldKey] = val
          }
        })
        const reportContent = JSON.stringify(fieldData)
        if (this.form.id != null) {
          // 修改也使用 FormData 以支持重新上传 PDF
          const formData = new FormData()
          formData.append('id', this.form.id)
          formData.append('reportNo', this.form.reportNo || '')
          formData.append('title', this.form.title || '')
          formData.append('companyId', this.form.companyId || '')
          formData.append('companyName', this.form.companyName || '')
          formData.append('templateId', this.form.templateId || '')
          formData.append('templateName', this.form.templateName || '')
          formData.append('remark', this.form.remark || '')
          formData.append('qrDomain', this.form.qrDomain || '')
          formData.append('reportContent', reportContent)
          if (this.pdfFileRaw) {
            formData.append('pdfUpload', this.pdfFileRaw)
          }
          if (this.pdfFileRemoved) {
            formData.append('removePdf', 'true')
          }
          updateReport(formData).then(() => { this.$modal.msgSuccess('修改成功'); this.open = false; this.getList() })
        } else {
          // 构建 FormData 用于文件上传
          const formData = new FormData()
          formData.append('reportNo', this.form.reportNo || '')
          formData.append('title', this.form.title || '')
          formData.append('companyId', this.form.companyId || '')
          formData.append('companyName', this.form.companyName || '')
          formData.append('templateId', this.form.templateId || '')
          formData.append('templateName', this.form.templateName || '')
          formData.append('remark', this.form.remark || '')
          formData.append('qrDomain', this.form.qrDomain || '')
          formData.append('reportContent', reportContent)
          if (this.pdfFileRaw) {
            formData.append('pdfUpload', this.pdfFileRaw)
          }
          addReport(formData).then(() => { this.$modal.msgSuccess('新增成功'); this.open = false; this.getList() })
        }
      })
    },
    cancel() { this.open = false; this.reset() },
    reset() {
      this.form = {}
      this.pdfFileList = []
      this.pdfFileRaw = null
      this.pdfFileRemoved = false
      this.templateFields = []
      this.imageFileLists = {}
      if (this.$refs.upload) {
        this.$refs.upload.clearFiles()
      }
    },
    handleDelete(row) {
      this.$modal.confirm('确认删除该报告？').then(function() {
        return delReport(row.id)
      }).then(() => { this.getList(); this.$modal.msgSuccess('删除成功') }).catch(() => {})
    },
    showQr(item) {
      this.qrUrl = item.qrUrl || item.qrDomain || item.reportNo
      this.qrTitle = item.title || ''
      this.qrReportNo = item.reportNo || ''
      this.qrVisible = true
      this.$nextTick(() => {
        if (this.$refs.qrRef) {
          this.$refs.qrRef.innerHTML = ''
          const canvas = document.createElement('canvas')
          this.$refs.qrRef.appendChild(canvas)
          QRCode.toCanvas(canvas, this.qrUrl, { width: 250 })
        }
      })
    },
    saveQrCode() {
      const canvas = this.$refs.qrRef.querySelector('canvas')
      if (canvas) {
        const link = document.createElement('a')
        link.download = this.qrReportNo + '_二维码.png'
        link.href = canvas.toDataURL('image/png')
        link.click()
      }
    },
    copyQrLink() {
      if (this.qrUrl) {
        const input = document.createElement('input')
        input.value = this.qrUrl
        document.body.appendChild(input)
        input.select()
        document.execCommand('copy')
        document.body.removeChild(input)
        this.$modal.msgSuccess('链接已复制')
      }
    },
    openQrLink() {
      if (this.qrUrl) {
        window.open(this.qrUrl, '_blank')
      }
    },
    initImageFileList(fieldKey, valueStr) {
      const list = []
      if (valueStr) {
        const paths = valueStr.split(',').map(s => s.trim()).filter(s => s)
        paths.forEach((p, idx) => {
          list.push({
            name: this.getFileName(p) || ('image_' + idx),
            url: process.env.VUE_APP_BASE_API + p,
            uid: Date.now() + idx
          })
        })
      }
      this.$set(this.imageFileLists, fieldKey, list)
    },
    onImageUploadSuccess(fieldKey, res, file) {
      if (res.code === 200) {
        const path = res.fileName
        const current = this.form['field_' + fieldKey] || ''
        const newVal = current ? current + ',' + path : path
        this.$set(this.form, 'field_' + fieldKey, newVal)
        const list = this.imageFileLists[fieldKey] || []
        list.push({
          name: this.getFileName(path) || 'image',
          url: process.env.VUE_APP_BASE_API + path,
          uid: file.uid || Date.now()
        })
        this.$set(this.imageFileLists, fieldKey, [...list])
      } else {
        this.$message.error(res.msg || '图片上传失败')
      }
    },
    onImageRemove(fieldKey, file) {
      const current = this.form['field_' + fieldKey] || ''
      let paths = current.split(',').map(s => s.trim()).filter(s => s)
      const fileUrl = file.url || ''
      const filePath = fileUrl.replace(process.env.VUE_APP_BASE_API, '')
      const idx = paths.indexOf(filePath)
      if (idx >= 0) {
        paths.splice(idx, 1)
      } else {
        const name = file.name || ''
        const nameIdx = paths.findIndex(p => p.endsWith('/' + name))
        if (nameIdx >= 0) paths.splice(nameIdx, 1)
      }
      this.$set(this.form, 'field_' + fieldKey, paths.join(','))
      const list = this.imageFileLists[fieldKey] || []
      this.$set(this.imageFileLists, fieldKey, list.filter(item => item.uid !== file.uid))
    },
    handleImagePreview(file) {
      const url = file.url || ''
      if (url) window.open(url, '_blank')
    },
    beforeImageUpload(file) {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        this.$message.error('只能上传图片文件')
        return false
      }
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        this.$message.error('图片大小不能超过 5MB')
        return false
      }
      return true
    },
    handleQrImgError(item, event) {
      // 如果后端二维码图片加载失败，隐藏 img 元素，显示"无"
      const container = event.target.parentElement
      if (container) {
        container.innerHTML = '<span style="color:#909399;font-size:12px">无</span>'
      }
    }
  }
}
</script>
