package com.ruoyi.system.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.system.domain.BizReport;

/**
 * 报告管理 服务层
 *
 * @author ruoyi
 */
public interface IBizReportService
{
    /**
     * 查询报告列表
     *
     * @param report 报告信息
     * @return 报告集合
     */
    public List<BizReport> selectReportList(BizReport report);

    /**
     * 根据ID查询报告
     *
     * @param id 报告ID
     * @return 报告信息
     */
    public BizReport selectReportById(Long id);

    /**
     * 新增报告
     *
     * @param report 报告信息
     * @return 结果
     */
    public int insertReport(BizReport report);

    /**
     * 新增报告（支持PDF上传和二维码生成）
     *
     * @param report 报告信息
     * @param pdfFile PDF附件文件
     * @return 结果
     * @throws Exception 上传或生成异常
     */
    public int insertReport(BizReport report, MultipartFile pdfFile) throws Exception;

    /**
     * 修改报告
     *
     * @param report 报告信息
     * @return 结果
     */
    public int updateReport(BizReport report);

    /**
     * 修改报告（支持PDF重新上传）
     *
     * @param report 报告信息
     * @param pdfFile PDF附件文件
     * @return 结果
     * @throws Exception 上传或生成异常
     */
    public int updateReport(BizReport report, MultipartFile pdfFile) throws Exception;

    /**
     * 修改报告（支持PDF重新上传和移除）
     *
     * @param report 报告信息
     * @param pdfFile PDF附件文件
     * @param removePdf 是否移除PDF
     * @return 结果
     * @throws Exception 上传或生成异常
     */
    public int updateReport(BizReport report, MultipartFile pdfFile, boolean removePdf) throws Exception;

    /**
     * 根据ID删除报告
     *
     * @param id 报告ID
     * @return 结果
     */
    public int deleteReportById(Long id);

    /**
     * 批量删除报告
     *
     * @param ids 需要删除的报告ID数组
     * @return 结果
     */
    public int deleteReportByIds(Long[] ids);

    /**
     * 获取仪表盘统计数据
     *
     * @return 统计数据
     */
    public Map<String, Object> getDashboardStats();

    /**
     * 获取趋势数据
     *
     * @return 趋势数据
     */
    public Map<String, Object> getTrendData();

    /**
     * 获取附件概览数据
     *
     * @return 附件概览数据
     */
    public Map<String, Object> getAttachmentOverview();

    /**
     * 获取公司报告分布
     *
     * @return 公司报告分布数据
     */
    public Map<String, Object> getCompanyDistribution();

    /**
     * 获取模板使用分布
     *
     * @return 模板使用分布数据
     */
    public Map<String, Object> getTemplateUsage();

    /**
     * 获取最近报告列表
     *
     * @return 最近报告列表
     */
    public List<BizReport> getRecentReports();

    /**
     * 根据报告编号查询报告
     *
     * @param reportNo 报告编号
     * @return 报告信息
     */
    public BizReport selectReportByReportNo(String reportNo);
}
