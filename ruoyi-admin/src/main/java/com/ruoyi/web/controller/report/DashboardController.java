package com.ruoyi.web.controller.report;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.service.IBizCompanyService;
import com.ruoyi.system.service.IBizReportService;
import com.ruoyi.system.service.IBizReportTemplateService;

/**
 * 仪表盘 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/report/dashboard")
public class DashboardController extends BaseController
{
    @Autowired
    private IBizReportService reportService;

    @Autowired
    private IBizCompanyService companyService;

    @Autowired
    private IBizReportTemplateService templateService;

    /**
     * 获取仪表盘统计数据
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        Map<String, Object> stats = new java.util.LinkedHashMap<>(reportService.getDashboardStats());
        stats.put("totalCompanies", (long) companyService.selectCompanyAll().size());
        stats.put("totalTemplates", (long) templateService.selectTemplateAll().size());
        return success(stats);
    }

    /**
     * 获取趋势数据
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/trend")
    public AjaxResult trend()
    {
        return success(reportService.getTrendData());
    }

    /**
     * 获取附件概览数据
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/attachment")
    public AjaxResult attachment()
    {
        return success(reportService.getAttachmentOverview());
    }

    /**
     * 获取公司报告分布
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/companyDistribution")
    public AjaxResult companyDistribution()
    {
        return success(reportService.getCompanyDistribution());
    }

    /**
     * 获取模板使用分布
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/templateUsage")
    public AjaxResult templateUsage()
    {
        return success(reportService.getTemplateUsage());
    }

    /**
     * 获取最近报告
     */
    @PreAuthorize("@ss.hasPermi('report:dashboard:list')")
    @GetMapping("/recentReports")
    public AjaxResult recentReports()
    {
        return success(reportService.getRecentReports());
    }
}
