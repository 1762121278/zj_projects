package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BizTemplateField;

/**
 * 模板字段 服务层
 *
 * @author ruoyi
 */
public interface IBizTemplateFieldService
{
    /**
     * 根据模板ID查询字段列表
     *
     * @param templateId 模板ID
     * @return 字段集合
     */
    public List<BizTemplateField> selectFieldListByTemplateId(Long templateId);

    /**
     * 根据ID查询字段
     *
     * @param id 字段ID
     * @return 字段信息
     */
    public BizTemplateField selectFieldById(Long id);

    /**
     * 新增字段
     *
     * @param field 字段信息
     * @return 结果
     */
    public int insertField(BizTemplateField field);

    /**
     * 修改字段
     *
     * @param field 字段信息
     * @return 结果
     */
    public int updateField(BizTemplateField field);

    /**
     * 根据ID删除字段
     *
     * @param id 字段ID
     * @return 结果
     */
    public int deleteFieldById(Long id);

    /**
     * 根据模板ID删除字段
     *
     * @param templateId 模板ID
     * @return 结果
     */
    public int deleteFieldByTemplateId(Long templateId);
}
