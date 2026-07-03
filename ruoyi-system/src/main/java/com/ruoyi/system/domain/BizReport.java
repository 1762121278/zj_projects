package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报告表 biz_report
 *
 * @author ruoyi
 */
public class BizReport extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 报告编号 */
    @Excel(name = "报告编号", sort = 1, width = 20)
    private String reportNo;

    /** 报告名称 */
    @Excel(name = "报告名称", sort = 2, width = 25)
    private String title;

    /** 公司ID */
    private Long companyId;

    /** 公司名称 */
    @Excel(name = "公司", sort = 3, width = 15)
    private String companyName;

    /** 模板ID */
    private Long templateId;

    /** 模板名称 */
    @Excel(name = "模板", sort = 4, width = 15)
    private String templateName;

    /** PDF附件文件名 */
    @Excel(name = "PDF附件", sort = 5, width = 25)
    private String pdfFile;

    /** 二维码跳转域名 */
    @Excel(name = "二维码域名", sort = 6, width = 25)
    private String qrDomain;

    /** 二维码跳转地址 */
    private String qrUrl;

    /** 二维码图片路径 */
    private String qrCodePath;

    /** 样品名称 */
    @Excel(name = "样品名称", sort = 7, width = 15)
    private String sampleName;

    /** 样品编号 */
    @Excel(name = "样品编号", sort = 8, width = 15)
    private String sampleNo;

    /** 检验状态 */
    @Excel(name = "检验状态", sort = 9, width = 12)
    private String inspectStatus;

    /** 报告内容JSON */
    private String reportContent;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getReportNo()
    {
        return reportNo;
    }

    public void setReportNo(String reportNo)
    {
        this.reportNo = reportNo;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Long getCompanyId()
    {
        return companyId;
    }

    public void setCompanyId(Long companyId)
    {
        this.companyId = companyId;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public Long getTemplateId()
    {
        return templateId;
    }

    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    public String getTemplateName()
    {
        return templateName;
    }

    public void setTemplateName(String templateName)
    {
        this.templateName = templateName;
    }

    public String getPdfFile()
    {
        return pdfFile;
    }

    public void setPdfFile(String pdfFile)
    {
        this.pdfFile = pdfFile;
    }

    public String getQrDomain()
    {
        return qrDomain;
    }

    public void setQrDomain(String qrDomain)
    {
        this.qrDomain = qrDomain;
    }

    public String getQrUrl()
    {
        return qrUrl;
    }

    public void setQrUrl(String qrUrl)
    {
        this.qrUrl = qrUrl;
    }

    public String getQrCodePath()
    {
        return qrCodePath;
    }

    public void setQrCodePath(String qrCodePath)
    {
        this.qrCodePath = qrCodePath;
    }

    public String getSampleName()
    {
        return sampleName;
    }

    public void setSampleName(String sampleName)
    {
        this.sampleName = sampleName;
    }

    public String getSampleNo()
    {
        return sampleNo;
    }

    public void setSampleNo(String sampleNo)
    {
        this.sampleNo = sampleNo;
    }

    public String getInspectStatus()
    {
        return inspectStatus;
    }

    public void setInspectStatus(String inspectStatus)
    {
        this.inspectStatus = inspectStatus;
    }

    public String getReportContent()
    {
        return reportContent;
    }

    public void setReportContent(String reportContent)
    {
        this.reportContent = reportContent;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("reportNo", getReportNo())
            .append("title", getTitle())
            .append("companyId", getCompanyId())
            .append("companyName", getCompanyName())
            .append("templateId", getTemplateId())
            .append("templateName", getTemplateName())
            .append("pdfFile", getPdfFile())
            .append("qrDomain", getQrDomain())
            .append("qrUrl", getQrUrl())
            .append("qrCodePath", getQrCodePath())
            .append("sampleName", getSampleName())
            .append("sampleNo", getSampleNo())
            .append("inspectStatus", getInspectStatus())
            .append("reportContent", getReportContent())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
