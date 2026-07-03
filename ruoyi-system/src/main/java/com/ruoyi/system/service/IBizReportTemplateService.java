package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BizReportTemplate;

/**
 * 报告模板 服务层
 *
 * @author ruoyi
 */
public interface IBizReportTemplateService
{
    /**
     * 查询模板列表
     *
     * @param template 模板信息
     * @return 模板集合
     */
    public List<BizReportTemplate> selectTemplateList(BizReportTemplate template);

    /**
     * 根据ID查询模板
     *
     * @param id 模板ID
     * @return 模板信息
     */
    public BizReportTemplate selectTemplateById(Long id);

    /**
     * 查询所有模板
     *
     * @return 模板集合
     */
    public List<BizReportTemplate> selectTemplateAll();

    /**
     * 新增模板
     *
     * @param template 模板信息
     * @return 结果
     */
    public int insertTemplate(BizReportTemplate template);

    /**
     * 修改模板
     *
     * @param template 模板信息
     * @return 结果
     */
    public int updateTemplate(BizReportTemplate template);

    /**
     * 根据ID删除模板
     *
     * @param id 模板ID
     * @return 结果
     */
    public int deleteTemplateById(Long id);

    /**
     * 批量删除模板
     *
     * @param ids 需要删除的模板ID数组
     * @return 结果
     */
    public int deleteTemplateByIds(Long[] ids);
}
