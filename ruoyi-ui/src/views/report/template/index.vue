<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="模板名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="模糊搜索" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="模板编码" prop="code">
        <el-input v-model="queryParams.code" placeholder="模板编码" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['report:template:add']">新增模板</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" icon="el-icon-upload2" @click="handleImport" v-hasPermi="['report:template:add']">导入模板</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="templateList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column label="ID" prop="id" width="60" />
      <el-table-column label="模板名称" prop="name" min-width="150" show-overflow-tooltip />
      <el-table-column label="模板编码" prop="code" min-width="120" />
      <el-table-column label="字段数量" prop="fieldCount" width="90" align="center" />
      <el-table-column label="说明" prop="description" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" align="center" width="200">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['report:template:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-download" @click="handleExport(scope.row)" v-hasPermi="['report:template:export']">导出</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['report:template:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 导入模板弹窗 -->
    <el-dialog title="导入模板（JSON）" :visible.sync="importOpen" width="450px" append-to-body>
      <el-upload
        ref="importUpload"
        action="#"
        :auto-upload="false"
        :limit="1"
        :on-change="handleImportFileChange"
        :on-remove="handleImportFileRemove"
        :file-list="importFileList"
        accept=".json"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将 JSON 文件拖到此处，或<em>点击上传</em></div>
        <div slot="tip" class="el-upload__tip">仅支持 .json 格式，文件内容需包含 name、code 和 fields 字段</div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button @click="importOpen = false">取 消</el-button>
        <el-button type="primary" @click="submitImport">确 定</el-button>
      </div>
    </el-dialog>

    <!-- 模板编辑弹窗（宽屏，含字段管理） -->
    <el-dialog :title="title" :visible.sync="open" width="75%" append-to-body :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="模板名称" prop="name">
              <el-input v-model="form.name" placeholder="模板名称" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="模板编码" prop="code">
              <el-input v-model="form.code" placeholder="模板编码" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="说明">
              <el-input v-model="form.description" placeholder="说明" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <!-- 自定义字段 -->
      <div style="margin-top:16px">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px">
          <span style="font-weight:600">自定义字段</span>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="addField">添加字段</el-button>
        </div>
        <div v-if="!form.fields || form.fields.length === 0" style="color:#909399;padding:14px;border:1px dashed #dcdfe6;border-radius:4px;text-align:center">
          当前模板还没有字段，请添加字段。
        </div>
        <el-table v-else :data="form.fields" border>
          <el-table-column label="排序" type="index" width="55" align="center" />
          <el-table-column label="字段名称" min-width="140">
            <template slot-scope="scope">
              <el-input v-model="scope.row.label" placeholder="例如：报告内容" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="字段键名" min-width="140">
            <template slot-scope="scope">
              <el-input v-model="scope.row.fieldKey" placeholder="例如：baoGaoNeiRong" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="字段类型" width="130">
            <template slot-scope="scope">
              <el-select v-model="scope.row.fieldType" size="small">
                <el-option v-for="t in fieldTypes" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="必填" width="100" align="center">
            <template slot-scope="scope">
              <el-select v-model="scope.row.required" size="small">
                <el-option label="否" :value="0" />
                <el-option label="是" :value="1" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="占位提示" min-width="120">
            <template slot-scope="scope">
              <el-input v-model="scope.row.placeholder" placeholder="输入提示" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="默认值" min-width="100">
            <template slot-scope="scope">
              <el-input v-model="scope.row.defaultValue" placeholder="默认值" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="选项" min-width="120">
            <template slot-scope="scope">
              <el-input v-model="scope.row.options" placeholder="一行一个选项" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60" align="center">
            <template slot-scope="scope">
              <el-button size="mini" type="text" icon="el-icon-delete" @click="removeField(scope.$index)" style="color:#F56C6C" />
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listTemplate, getTemplate, addTemplate, updateTemplate, delTemplate, exportTemplate, importTemplate } from '@/api/report/template'

export default {
  name: 'Template',
  data() {
    return {
      loading: true,
      showSearch: true,
      ids: [],
      templateList: [],
      total: 0,
      title: '',
      open: false,
      importOpen: false,
      queryParams: { pageNum: 1, pageSize: 10, name: '', code: '' },
      form: { fields: [] },
      importFileList: [],
      importFileRaw: null,
      rules: { name: [{ required: true, message: '模板名称不能为空', trigger: 'blur' }] },
      fieldTypes: [
        { label: '单行文本', value: 'text' },
        { label: '多行文本', value: 'textarea' },
        { label: '数字', value: 'number' },
        { label: '日期', value: 'date' },
        { label: '日期时间', value: 'datetime' },
        { label: '附件(图片)', value: 'image' },
        { label: '下拉选择', value: 'select' },
        { label: '单选', value: 'radio' }
      ]
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listTemplate(this.queryParams).then(res => {
        this.templateList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.queryParams = { pageNum: 1, pageSize: 10, name: '', code: '' }; this.handleQuery() },
    handleSelectionChange(selection) { this.ids = selection.map(item => item.id) },
    addField() {
      this.form.fields = this.form.fields || []
      this.form.fields.push({ sortOrder: this.form.fields.length + 1, label: '', fieldKey: '', fieldType: 'text', required: 0, placeholder: '', defaultValue: '', options: '' })
    },
    removeField(index) { this.form.fields.splice(index, 1) },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增模板'
    },
    handleUpdate(row) {
      this.reset()
      getTemplate(row.id).then(res => {
        this.form = res.data
        this.form.fields = res.data.fields || []
        this.open = true
        this.title = '修改模板'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateTemplate(this.form).then(() => { this.$modal.msgSuccess('修改成功'); this.open = false; this.getList() })
          } else {
            addTemplate(this.form).then(() => { this.$modal.msgSuccess('新增成功'); this.open = false; this.getList() })
          }
        }
      })
    },
    cancel() { this.open = false; this.reset() },
    reset() { this.form = { fields: [] } },
    handleExport(row) {
      exportTemplate(row.id).then(response => {
        this.$download.saveAs(response, row.code + '_template.json')
      }).catch(() => {})
    },
    handleImport() {
      this.importFileList = []
      this.importFileRaw = null
      this.importOpen = true
    },
    handleImportFileChange(file) {
      this.importFileRaw = file.raw
    },
    handleImportFileRemove() {
      this.importFileRaw = null
    },
    submitImport() {
      if (!this.importFileRaw) {
        this.$modal.msgError('请选择要上传的 JSON 文件')
        return
      }
      const formData = new FormData()
      formData.append('file', this.importFileRaw)
      importTemplate(formData).then(() => {
        this.$modal.msgSuccess('导入成功')
        this.importOpen = false
        this.importFileList = []
        this.importFileRaw = null
        this.getList()
      }).catch(err => {
        this.$modal.msgError(err.msg || '导入失败')
      })
    },
    handleDelete(row) {
      this.$modal.confirm('确认删除该模板？').then(function() {
        return delTemplate(row.id)
      }).then(() => { this.getList(); this.$modal.msgSuccess('删除成功') }).catch(() => {})
    }
  }
}
</script>
