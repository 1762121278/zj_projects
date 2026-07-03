package com.ruoyi.system.service.impl;

import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.MimeTypeUtils;
import com.ruoyi.common.utils.qrcode.QRCodeUtils;
import com.ruoyi.system.domain.BizCompany;
import com.ruoyi.system.domain.BizReport;
import com.ruoyi.system.domain.BizTemplateField;
import com.ruoyi.system.mapper.BizCompanyMapper;
import com.ruoyi.system.mapper.BizReportMapper;
import com.ruoyi.system.service.IBizReportService;
import com.ruoyi.system.service.IBizTemplateFieldService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

/**
 * 报告管理 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizReportServiceImpl implements IBizReportService
{
    private static final Logger log = LoggerFactory.getLogger(BizReportServiceImpl.class);

    @Autowired
    private BizReportMapper reportMapper;

    @Autowired
    private BizCompanyMapper companyMapper;

    @Autowired
    private IBizTemplateFieldService templateFieldService;

    /**
     * 构建二维码跳转URL
     * 结构：qrDomain + reportPath + ?reportId=reportNo
     */
    private String buildQrUrl(String qrDomain, String reportPath, String reportNo)
    {
        String path = StringUtils.isNotEmpty(reportPath) ? reportPath : "/report";
        return qrDomain + path + "?reportId=" + reportNo;
    }

    /**
     * 获取公司的报告路径
     */
    private String getCompanyReportPath(Long companyId)
    {
        if (companyId == null) return null;
        BizCompany company = companyMapper.selectCompanyById(companyId);
        return (company != null) ? company.getReportPath() : null;
    }

    /**
     * 查询报告列表
     *
     * @param report 报告信息
     * @return 报告集合
     */
    @Override
    public List<BizReport> selectReportList(BizReport report)
    {
        return reportMapper.selectReportList(report);
    }

    /**
     * 根据ID查询报告
     *
     * @param id 报告ID
     * @return 报告信息
     */
    @Override
    public BizReport selectReportById(Long id)
    {
        return reportMapper.selectReportById(id);
    }

    /**
     * 新增报告
     *
     * @param report 报告信息
     * @return 结果
     */
    @Override
    public int insertReport(BizReport report)
    {
        report.setCreateTime(new Date());
        report.setUpdateTime(new Date());
        return reportMapper.insertReport(report);
    }

    /**
     * 上传PDF文件，保留原始文件名
     */
    private String uploadPdfKeepName(MultipartFile pdfFile) throws Exception
    {
        String uploadDir = RuoYiConfig.getUploadPath() + "/pdf";
        File dir = new File(uploadDir);
        if (!dir.exists())
        {
            dir.mkdirs();
        }
        String originalName = pdfFile.getOriginalFilename();
        if (StringUtils.isEmpty(originalName))
        {
            originalName = "unknown.pdf";
        }
        // 校验后缀
        String ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        if (!"pdf".equals(ext))
        {
            throw new RuntimeException("只允许上传PDF文件");
        }
        File dest = new File(uploadDir + File.separator + originalName);
        pdfFile.transferTo(dest);
        return Constants.RESOURCE_PREFIX + "/upload/pdf/" + originalName;
    }

    /**
     * 新增报告（支持PDF上传和二维码生成）
     *
     * @param report 报告信息
     * @param pdfFile PDF附件文件
     * @return 结果
     * @throws Exception 上传或生成异常
     */
    @Override
    public int insertReport(BizReport report, MultipartFile pdfFile) throws Exception
    {
        // 1. 上传PDF文件（保留原始文件名）
        if (pdfFile != null && !pdfFile.isEmpty())
        {
            String fileName = uploadPdfKeepName(pdfFile);
            report.setPdfFile(fileName);
        }

        // 2. 构建二维码跳转URL
        String qrDomain = report.getQrDomain();
        String reportNo = report.getReportNo();
        String reportPath = getCompanyReportPath(report.getCompanyId());
        if (StringUtils.isNotEmpty(qrDomain) && StringUtils.isNotEmpty(reportNo))
        {
            String qrUrl = buildQrUrl(qrDomain, reportPath, reportNo);
            report.setQrUrl(qrUrl);

            // 3. 生成二维码图片
            String qrCodePath = QRCodeUtils.generateQRCode(qrUrl);
            report.setQrCodePath(qrCodePath);
        }

        // 4. 设置创建时间
        report.setCreateTime(new Date());
        report.setUpdateTime(new Date());

        return reportMapper.insertReport(report);
    }

    /**
     * 修改报告
     *
     * @param report 报告信息
     * @return 结果
     */
    @Override
    public int updateReport(BizReport report)
    {
        report.setUpdateTime(new Date());
        return reportMapper.updateReport(report);
    }

    /**
     * 修改报告（支持PDF重新上传，自动删除旧PDF）
     *
     * @param report 报告信息
     * @param pdfFile PDF附件文件
     * @return 结果
     * @throws Exception 上传或生成异常
     */
    @Override
    public int updateReport(BizReport report, MultipartFile pdfFile) throws Exception
    {
        // 1. 如果上传了新PDF，先删除旧PDF文件
        BizReport oldReport = reportMapper.selectReportById(report.getId());
        if (pdfFile != null && !pdfFile.isEmpty())
        {
            if (oldReport != null && StringUtils.isNotEmpty(oldReport.getPdfFile()))
            {
                deleteOldPdfFile(oldReport.getPdfFile());
            }

            // 上传新PDF（保留原始文件名）
            String fileName = uploadPdfKeepName(pdfFile);
            report.setPdfFile(fileName);
        }

        // 2. 清理被移除的图片文件
        if (oldReport != null)
        {
            cleanRemovedImages(oldReport, report.getReportContent());
        }

        // 3. 更新二维码跳转URL
        String qrDomain = report.getQrDomain();
        String reportNo = report.getReportNo();
        String reportPath = getCompanyReportPath(report.getCompanyId());
        if (StringUtils.isNotEmpty(qrDomain) && StringUtils.isNotEmpty(reportNo))
        {
            String qrUrl = buildQrUrl(qrDomain, reportPath, reportNo);
            report.setQrUrl(qrUrl);
        }

        // 4. 设置更新时间
        report.setUpdateTime(new Date());

        return reportMapper.updateReport(report);
    }

    @Override
    public int updateReport(BizReport report, MultipartFile pdfFile, boolean removePdf) throws Exception
    {
        BizReport oldReport = reportMapper.selectReportById(report.getId());

        // 1. 如果上传了新PDF，先删除旧PDF文件
        if (pdfFile != null && !pdfFile.isEmpty())
        {
            if (oldReport != null && StringUtils.isNotEmpty(oldReport.getPdfFile()))
            {
                deleteOldPdfFile(oldReport.getPdfFile());
            }
            String fileName = uploadPdfKeepName(pdfFile);
            report.setPdfFile(fileName);
        }
        else if (removePdf)
        {
            // 移除PDF：删除旧文件并清空字段
            if (oldReport != null && StringUtils.isNotEmpty(oldReport.getPdfFile()))
            {
                deleteOldPdfFile(oldReport.getPdfFile());
            }
            report.setPdfFile("");
        }

        // 2. 清理被移除的图片文件
        if (oldReport != null)
        {
            cleanRemovedImages(oldReport, report.getReportContent());
        }

        // 3. 更新二维码跳转URL
        String qrDomain = report.getQrDomain();
        String reportNo = report.getReportNo();
        String reportPath = getCompanyReportPath(report.getCompanyId());
        if (StringUtils.isNotEmpty(qrDomain) && StringUtils.isNotEmpty(reportNo))
        {
            String qrUrl = buildQrUrl(qrDomain, reportPath, reportNo);
            report.setQrUrl(qrUrl);
        }

        // 4. 设置更新时间
        report.setUpdateTime(new Date());

        return reportMapper.updateReport(report);
    }

    /**
     * 删除旧的PDF文件
     *
     * @param pdfFilePath 数据库中存储的PDF文件路径，格式如 /profile/upload/2024/01/01/xxx.pdf
     */
    private void deleteOldPdfFile(String pdfFilePath)
    {
        try
        {
            // /profile/upload/... -> 转换为实际文件系统路径
            String relativePath = StringUtils.substringAfter(pdfFilePath, Constants.RESOURCE_PREFIX);
            String absolutePath = RuoYiConfig.getProfile() + relativePath;
            File file = new File(absolutePath);
            if (file.exists() && file.isFile())
            {
                if (file.delete())
                {
                    log.info("旧PDF文件已删除: {}", absolutePath);
                }
                else
                {
                    log.warn("旧PDF文件删除失败: {}", absolutePath);
                }
            }
        }
        catch (Exception e)
        {
            log.warn("删除旧PDF文件时发生异常: {}", e.getMessage());
        }
    }

    /**
     * 删除上传文件（通用）
     *
     * @param filePath 数据库中存储的文件路径，格式如 /profile/upload/2024/01/01/xxx.jpg
     */
    private void deleteUploadFile(String filePath)
    {
        if (StringUtils.isEmpty(filePath))
        {
            return;
        }
        try
        {
            String relativePath = StringUtils.substringAfter(filePath, Constants.RESOURCE_PREFIX);
            String absolutePath = RuoYiConfig.getProfile() + relativePath;
            File file = new File(absolutePath);
            if (file.exists() && file.isFile())
            {
                if (file.delete())
                {
                    log.info("文件已删除: {}", absolutePath);
                }
                else
                {
                    log.warn("文件删除失败: {}", absolutePath);
                }
            }
        }
        catch (Exception e)
        {
            log.warn("删除文件时发生异常: {}", e.getMessage());
        }
    }

    /**
     * 从报告内容中提取图片类型字段的上传文件路径
     *
     * @param templateId    模板ID
     * @param reportContent 报告内容JSON字符串
     * @return 图片文件路径集合
     */
    private Set<String> extractImagePaths(Long templateId, String reportContent)
    {
        Set<String> paths = new HashSet<>();
        if (StringUtils.isEmpty(reportContent) || templateId == null)
        {
            return paths;
        }
        try
        {
            List<BizTemplateField> fields = templateFieldService.selectFieldListByTemplateId(templateId);
            if (fields == null || fields.isEmpty())
            {
                return paths;
            }
            JSONObject contentObj = JSON.parseObject(reportContent);
            for (BizTemplateField field : fields)
            {
                if (!"image".equals(field.getFieldType()))
                {
                    continue;
                }
                String key = field.getFieldKey();
                if (contentObj == null || !contentObj.containsKey(key))
                {
                    continue;
                }
                String value = contentObj.getString(key);
                if (StringUtils.isEmpty(value))
                {
                    continue;
                }
                String[] arr = value.split(",");
                for (String path : arr)
                {
                    String trimmed = path.trim();
                    if (StringUtils.isNotEmpty(trimmed))
                    {
                        paths.add(trimmed);
                    }
                }
            }
        }
        catch (Exception e)
        {
            log.warn("提取图片路径时发生异常: {}", e.getMessage());
        }
        return paths;
    }

    /**
     * 清理报告内容中被移除的图片文件
     *
     * @param oldReport     旧报告数据
     * @param newReportContent 新报告内容JSON字符串
     */
    private void cleanRemovedImages(BizReport oldReport, String newReportContent)
    {
        if (oldReport == null || StringUtils.isEmpty(oldReport.getReportContent()))
        {
            return;
        }
        Set<String> oldPaths = extractImagePaths(oldReport.getTemplateId(), oldReport.getReportContent());
        if (oldPaths.isEmpty())
        {
            return;
        }
        Set<String> newPaths = extractImagePaths(oldReport.getTemplateId(), newReportContent);
        for (String path : oldPaths)
        {
            if (!newPaths.contains(path))
            {
                deleteUploadFile(path);
            }
        }
    }

    /**
     * 清理报告关联的所有文件（PDF + 图片）
     *
     * @param report 报告信息
     */
    private void cleanReportFiles(BizReport report)
    {
        if (report == null)
        {
            return;
        }
        // 删除PDF
        if (StringUtils.isNotEmpty(report.getPdfFile()))
        {
            deleteOldPdfFile(report.getPdfFile());
        }
        // 删除图片
        if (StringUtils.isNotEmpty(report.getReportContent()))
        {
            Set<String> imagePaths = extractImagePaths(report.getTemplateId(), report.getReportContent());
            for (String path : imagePaths)
            {
                deleteUploadFile(path);
            }
        }
        // 删除二维码图片
        if (StringUtils.isNotEmpty(report.getQrCodePath()))
        {
            deleteUploadFile(report.getQrCodePath());
        }
    }

    /**
     * 根据ID删除报告
     *
     * @param id 报告ID
     * @return 结果
     */
    @Override
    public int deleteReportById(Long id)
    {
        // 先清理关联文件
        BizReport report = reportMapper.selectReportById(id);
        cleanReportFiles(report);
        return reportMapper.deleteReportById(id);
    }

    /**
     * 批量删除报告
     *
     * @param ids 需要删除的报告ID数组
     * @return 结果
     */
    @Override
    public int deleteReportByIds(Long[] ids)
    {
        for (Long id : ids)
        {
            BizReport report = reportMapper.selectReportById(id);
            cleanReportFiles(report);
        }
        return reportMapper.deleteReportByIds(ids);
    }

    /**
     * 获取仪表盘统计数据
     *
     * @return 统计数据
     */
    @Override
    public Map<String, Object> getDashboardStats()
    {
        long totalReports = reportMapper.countReportTotal();
        long todayNew = reportMapper.countReportToday();
        long withPdf = reportMapper.countReportWithPdf();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalReports", totalReports);
        stats.put("todayNewReports", todayNew);
        stats.put("pdfCoverage", totalReports == 0 ? 0 : Math.round(withPdf * 100.0 / totalReports));
        stats.put("pdfWithCount", withPdf);
        stats.put("pdfTotalCount", totalReports);
        stats.put("pendingPdf", totalReports - withPdf);
        return stats;
    }

    /**
     * 获取趋势数据（近14天）
     *
     * @return 趋势数据
     */
    @Override
    public Map<String, Object> getTrendData()
    {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -13);
        Date start = cal.getTime();
        List<BizReport> reports = reportMapper.selectReportsSinceDate(start);

        List<String> dates = new ArrayList<>();
        List<Long> newReports = new ArrayList<>();
        List<Long> pdfReports = new ArrayList<>();

        for (int i = 0; i < 14; i++)
        {
            cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, -(13 - i));
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date dayStart = cal.getTime();

            cal.add(Calendar.DAY_OF_MONTH, 1);
            Date dayEnd = cal.getTime();

            String dateStr = String.format("%tF", dayStart);
            dates.add(dateStr);

            long dayNew = reports.stream()
                    .filter(r -> r.getCreateTime() != null && !r.getCreateTime().before(dayStart) && r.getCreateTime().before(dayEnd))
                    .count();
            long dayPdf = reports.stream()
                    .filter(r -> r.getCreateTime() != null && !r.getCreateTime().before(dayStart) && r.getCreateTime().before(dayEnd))
                    .filter(r -> StringUtils.isNotEmpty(r.getPdfFile()))
                    .count();

            newReports.add(dayNew);
            pdfReports.add(dayPdf);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("newReports", newReports);
        result.put("pdfReports", pdfReports);
        return result;
    }

    /**
     * 获取附件概览数据
     *
     * @return 附件概览数据
     */
    @Override
    public Map<String, Object> getAttachmentOverview()
    {
        long total = reportMapper.countReportTotal();
        long uploaded = reportMapper.countReportWithPdf();
        long pending = total - uploaded;
        long todayNew = reportMapper.countReportToday();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("uploaded", uploaded);
        result.put("pending", pending);
        result.put("todayNew", todayNew);
        return result;
    }

    /**
     * 获取公司报告分布
     *
     * @return 公司报告分布数据
     */
    @Override
    public Map<String, Object> getCompanyDistribution()
    {
        List<Map<String, Object>> list = reportMapper.selectCompanyDistribution();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("data", list);
        return result;
    }

    /**
     * 获取模板使用分布
     *
     * @return 模板使用分布数据
     */
    @Override
    public Map<String, Object> getTemplateUsage()
    {
        List<Map<String, Object>> list = reportMapper.selectTemplateUsage();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("data", list);
        return result;
    }

    /**
     * 获取最近报告列表
     *
     * @return 最近报告列表
     */
    @Override
    public List<BizReport> getRecentReports()
    {
        return reportMapper.selectRecentReports(5);
    }

    /**
     * 根据报告编号查询报告
     *
     * @param reportNo 报告编号
     * @return 报告信息
     */
    @Override
    public BizReport selectReportByReportNo(String reportNo)
    {
        return reportMapper.selectReportByReportNo(reportNo);
    }
}
