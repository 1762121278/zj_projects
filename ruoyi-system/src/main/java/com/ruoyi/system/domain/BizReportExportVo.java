package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;

/**
 * 报告导出VO
 */
public class BizReportExportVo
{
    private static final long serialVersionUID = 1L;

    /** 报告编号 */
    @Excel(name = "报告编号", sort = 1, width = 20)
    private String reportNo;

    /** 报告名称 */
    @Excel(name = "报告名称", sort = 2, width = 25)
    private String title;

    /** 公司名称 */
    @Excel(name = "公司", sort = 3, width = 15)
    private String companyName;

    /** 模板名称 */
    @Excel(name = "模板", sort = 4, width = 15)
    private String templateName;

    /** PDF附件文件名 */
    @Excel(name = "PDF附件", sort = 5, width = 25)
    private String pdfFile;

    /** 二维码跳转域名 */
    @Excel(name = "二维码域名", sort = 6, width = 25)
    private String qrDomain;

    /** 样品名称 */
    @Excel(name = "样品名称", sort = 7, width = 15)
    private String sampleName;

    /** 样品编号 */
    @Excel(name = "样品编号", sort = 8, width = 15)
    private String sampleNo;

    /** 检验状态 */
    @Excel(name = "检验状态", sort = 9, width = 12)
    private String inspectStatus;

    /** 创建者 */
    @Excel(name = "创建者", sort = 90, width = 12)
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", sort = 91, width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    @Excel(name = "更新者", sort = 92, width = 12)
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", sort = 93, width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    @Excel(name = "备注", sort = 94, width = 25)
    private String remark;

    public String getReportNo() { return reportNo; }
    public void setReportNo(String reportNo) { this.reportNo = reportNo; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }

    public String getPdfFile() { return pdfFile; }
    public void setPdfFile(String pdfFile) { this.pdfFile = pdfFile; }

    public String getQrDomain() { return qrDomain; }
    public void setQrDomain(String qrDomain) { this.qrDomain = qrDomain; }

    public String getSampleName() { return sampleName; }
    public void setSampleName(String sampleName) { this.sampleName = sampleName; }

    public String getSampleNo() { return sampleNo; }
    public void setSampleNo(String sampleNo) { this.sampleNo = sampleNo; }

    public String getInspectStatus() { return inspectStatus; }
    public void setInspectStatus(String inspectStatus) { this.inspectStatus = inspectStatus; }

    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public String getUpdateBy() { return updateBy; }
    public void setUpdateBy(String updateBy) { this.updateBy = updateBy; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
