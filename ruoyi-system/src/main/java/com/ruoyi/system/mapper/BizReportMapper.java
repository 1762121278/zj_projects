package com.ruoyi.system.mapper;

import java.util.List;
import java.util.Date;
import com.ruoyi.system.domain.BizReport;

public interface BizReportMapper {
    public List<BizReport> selectReportList(BizReport report);
    public BizReport selectReportById(Long id);
    public BizReport selectReportByReportNo(String reportNo);
    public int insertReport(BizReport report);
    public int updateReport(BizReport report);
    public int deleteReportById(Long id);
    public int deleteReportByIds(Long[] ids);
    public Long countReportToday();
    public Long countReportWithPdf();
    public Long countReportTotal();
    public List<BizReport> selectReportsSinceDate(Date startDate);
    public List<java.util.Map<String, Object>> selectCompanyDistribution();
    public List<java.util.Map<String, Object>> selectTemplateUsage();
    public List<BizReport> selectRecentReports(int limit);
}
