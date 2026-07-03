<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch">
      <el-form-item label="公司名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="模糊搜索公司名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="域名" prop="qrDomain">
        <el-input v-model="queryParams.qrDomain" placeholder="域名或IP" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作栏 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="el-icon-plus" @click="handleAdd" v-hasPermi="['report:company:add']">新增公司</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>

    <!-- 表格 -->
    <el-table v-loading="loading" :data="companyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column label="ID" prop="id" width="60" />
      <el-table-column label="公司名称" prop="name" min-width="120" show-overflow-tooltip />
      <el-table-column label="二维码跳转域名" prop="qrDomain" min-width="200" show-overflow-tooltip />
      <el-table-column label="官网路径" prop="websitePath" min-width="120" show-overflow-tooltip />
      <el-table-column label="报告路径" prop="reportPath" min-width="150" show-overflow-tooltip />
      <el-table-column label="默认模板" prop="defaultTemplate" min-width="120" show-overflow-tooltip />
      <el-table-column label="联系人" prop="contactPerson" min-width="100" />
      <el-table-column label="联系电话" prop="contactPhone" min-width="120" />
      <el-table-column label="操作" align="center" width="180">
        <template slot-scope="scope">
          <el-button v-if="scope.row.websitePath" size="mini" type="text" icon="el-icon-link" @click="openWebsite(scope.row)">官网</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['report:company:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['report:company:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="title" :visible.sync="open" width="550px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="公司名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入公司名称" />
        </el-form-item>
        <el-form-item label="二维码域名" prop="qrDomain">
          <el-input v-model="form.qrDomain" placeholder="请输入二维码跳转域名" />
        </el-form-item>
        <el-form-item label="官网路径" prop="websitePath">
          <el-input v-model="form.websitePath" placeholder="请输入官网路径" />
        </el-form-item>
        <el-form-item label="报告路径" prop="reportPath">
          <el-input v-model="form.reportPath" placeholder="请输入报告路径" />
        </el-form-item>
        <el-form-item label="默认模板" prop="defaultTemplate">
          <el-select v-model="form.defaultTemplate" placeholder="请选择默认模板" style="width:100%">
            <el-option
              v-for="item in templateList"
              :key="item.id"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listCompany, getCompany, addCompany, updateCompany, delCompany } from '@/api/report/company'
import { listTemplateAll } from '@/api/report/template'

export default {
  name: 'Company',
  data() {
    return {
      loading: true,
      showSearch: true,
      ids: [],
      companyList: [],
      total: 0,
      title: '',
      open: false,
      queryParams: { pageNum: 1, pageSize: 10, name: '', qrDomain: '' },
      form: {},
      templateList: [],
      rules: {
        name: [{ required: true, message: '公司名称不能为空', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
    this.loadTemplates()
  },
  methods: {
    getList() {
      this.loading = true
      listCompany(this.queryParams).then(res => {
        this.companyList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams = { pageNum: 1, pageSize: 10, name: '', qrDomain: '' }
      this.handleQuery()
    },
    handleSelectionChange(selection) { this.ids = selection.map(item => item.id) },
    loadTemplates() {
      listTemplateAll().then(res => {
        this.templateList = res.data || []
      })
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增公司'
    },
    handleUpdate(row) {
      this.reset()
      getCompany(row.id).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改公司'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateCompany(this.form).then(() => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getList()
            })
          } else {
            addCompany(this.form).then(() => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    cancel() { this.open = false; this.reset() },
    reset() { this.form = {} },
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('确认删除该公司？').then(function() {
        return delCompany(ids)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    openWebsite(item) {
      let url = item.websitePath
      if (url && !url.startsWith('http://') && !url.startsWith('https://')) {
        url = 'http://' + url
      }
      if (url) window.open(url, '_blank')
    }
  }
}
</script>
