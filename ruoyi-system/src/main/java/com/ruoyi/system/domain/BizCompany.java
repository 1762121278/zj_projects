package com.ruoyi.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 公司表 biz_company
 *
 * @author ruoyi
 */
public class BizCompany extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 公司名称 */
    private String name;

    /** 二维码跳转域名 */
    private String qrDomain;

    /** 官网路径 */
    private String websitePath;

    /** 报告路径 */
    private String reportPath;

    /** 默认模板 */
    private String defaultTemplate;

    /** 联系人 */
    private String contactPerson;

    /** 联系电话 */
    private String contactPhone;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getQrDomain()
    {
        return qrDomain;
    }

    public void setQrDomain(String qrDomain)
    {
        this.qrDomain = qrDomain;
    }

    public String getWebsitePath()
    {
        return websitePath;
    }

    public void setWebsitePath(String websitePath)
    {
        this.websitePath = websitePath;
    }

    public String getReportPath()
    {
        return reportPath;
    }

    public void setReportPath(String reportPath)
    {
        this.reportPath = reportPath;
    }

    public String getDefaultTemplate()
    {
        return defaultTemplate;
    }

    public void setDefaultTemplate(String defaultTemplate)
    {
        this.defaultTemplate = defaultTemplate;
    }

    public String getContactPerson()
    {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson)
    {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone()
    {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone)
    {
        this.contactPhone = contactPhone;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("qrDomain", getQrDomain())
            .append("websitePath", getWebsitePath())
            .append("reportPath", getReportPath())
            .append("defaultTemplate", getDefaultTemplate())
            .append("contactPerson", getContactPerson())
            .append("contactPhone", getContactPhone())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
