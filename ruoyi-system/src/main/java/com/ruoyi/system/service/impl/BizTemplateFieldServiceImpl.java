package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BizTemplateField;
import com.ruoyi.system.mapper.BizTemplateFieldMapper;
import com.ruoyi.system.service.IBizTemplateFieldService;

/**
 * 模板字段 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizTemplateFieldServiceImpl implements IBizTemplateFieldService
{
    @Autowired
    private BizTemplateFieldMapper fieldMapper;

    /**
     * 根据模板ID查询字段列表
     *
     * @param templateId 模板ID
     * @return 字段集合
     */
    @Override
    public List<BizTemplateField> selectFieldListByTemplateId(Long templateId)
    {
        return fieldMapper.selectFieldListByTemplateId(templateId);
    }

    /**
     * 根据ID查询字段
     *
     * @param id 字段ID
     * @return 字段信息
     */
    @Override
    public BizTemplateField selectFieldById(Long id)
    {
        return fieldMapper.selectFieldById(id);
    }

    /**
     * 新增字段
     *
     * @param field 字段信息
     * @return 结果
     */
    @Override
    public int insertField(BizTemplateField field)
    {
        return fieldMapper.insertField(field);
    }

    /**
     * 修改字段
     *
     * @param field 字段信息
     * @return 结果
     */
    @Override
    public int updateField(BizTemplateField field)
    {
        return fieldMapper.updateField(field);
    }

    /**
     * 根据ID删除字段
     *
     * @param id 字段ID
     * @return 结果
     */
    @Override
    public int deleteFieldById(Long id)
    {
        return fieldMapper.deleteFieldById(id);
    }

    /**
     * 根据模板ID删除字段
     *
     * @param templateId 模板ID
     * @return 结果
     */
    @Override
    public int deleteFieldByTemplateId(Long templateId)
    {
        return fieldMapper.deleteFieldByTemplateId(templateId);
    }
}
