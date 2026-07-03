package com.ruoyi.web.controller.report;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.BizReport;
import com.ruoyi.system.service.IBizReportService;

/**
 * 报告查询 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/report/reportQuery")
public class BizReportQueryController extends BaseController
{
    @Autowired
    private IBizReportService reportService;

    /**
     * 获取报告列表
     */
    @PreAuthorize("@ss.hasPermi('report:reportQuery:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizReport report)
    {
        startPage();
        List<BizReport> list = reportService.selectReportList(report);
        return getDataTable(list);
    }

    /**
     * 根据报告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('report:reportQuery:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(reportService.selectReportById(id));
    }
}
