package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.BizReportTemplate;
import com.ruoyi.system.domain.BizTemplateField;
import com.ruoyi.system.mapper.BizReportTemplateMapper;
import com.ruoyi.system.mapper.BizTemplateFieldMapper;
import com.ruoyi.system.service.IBizReportTemplateService;

/**
 * 报告模板 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizReportTemplateServiceImpl implements IBizReportTemplateService
{
    @Autowired
    private BizReportTemplateMapper templateMapper;

    @Autowired
    private BizTemplateFieldMapper fieldMapper;

    /**
     * 查询模板列表
     *
     * @param template 模板信息
     * @return 模板集合
     */
    @Override
    public List<BizReportTemplate> selectTemplateList(BizReportTemplate template)
    {
        return templateMapper.selectTemplateList(template);
    }

    /**
     * 根据ID查询模板（含字段列表）
     *
     * @param id 模板ID
     * @return 模板信息
     */
    @Override
    public BizReportTemplate selectTemplateById(Long id)
    {
        BizReportTemplate template = templateMapper.selectTemplateById(id);
        if (template != null)
        {
            List<BizTemplateField> fields = fieldMapper.selectFieldListByTemplateId(id);
            template.setFields(fields);
        }
        return template;
    }

    /**
     * 查询所有模板
     *
     * @return 模板集合
     */
    @Override
    public List<BizReportTemplate> selectTemplateAll()
    {
        return templateMapper.selectTemplateAll();
    }

    /**
     * 新增模板（含字段）
     *
     * @param template 模板信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertTemplate(BizReportTemplate template)
    {
        template.setCreateBy(SecurityUtils.getUsername());
        template.setCreateTime(new Date());
        int rows = templateMapper.insertTemplate(template);
        if (template.getFields() != null && !template.getFields().isEmpty())
        {
            for (BizTemplateField field : template.getFields())
            {
                field.setTemplateId(template.getId());
                fieldMapper.insertField(field);
            }
        }
        return rows;
    }

    /**
     * 修改模板（含字段，先删后增）
     *
     * @param template 模板信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateTemplate(BizReportTemplate template)
    {
        template.setUpdateBy(SecurityUtils.getUsername());
        template.setUpdateTime(new Date());
        int rows = templateMapper.updateTemplate(template);
        // 先删后增
        fieldMapper.deleteFieldByTemplateId(template.getId());
        if (template.getFields() != null && !template.getFields().isEmpty())
        {
            for (BizTemplateField field : template.getFields())
            {
                field.setTemplateId(template.getId());
                fieldMapper.insertField(field);
            }
        }
        return rows;
    }

    /**
     * 根据ID删除模板（级联删除字段）
     *
     * @param id 模板ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteTemplateById(Long id)
    {
        fieldMapper.deleteFieldByTemplateId(id);
        return templateMapper.deleteTemplateById(id);
    }

    /**
     * 批量删除模板
     *
     * @param ids 需要删除的模板ID数组
     * @return 结果
     */
    @Override
    public int deleteTemplateByIds(Long[] ids)
    {
        return templateMapper.deleteTemplateByIds(ids);
    }
}
