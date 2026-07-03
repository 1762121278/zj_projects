package com.ruoyi.web.controller.report;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.BizReport;
import com.ruoyi.system.domain.BizReportExportVo;
import com.ruoyi.system.domain.BizTemplateField;
import com.ruoyi.system.service.IBizReportService;
import com.ruoyi.system.service.IBizTemplateFieldService;
import org.springframework.beans.BeanUtils;

/**
 * 报告管理 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/report/reportList")
public class BizReportController extends BaseController
{
    @Autowired
    private IBizReportService reportService;

    @Autowired
    private IBizTemplateFieldService templateFieldService;

    /**
     * 获取报告列表
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizReport report)
    {
        startPage();
        List<BizReport> list = reportService.selectReportList(report);
        return getDataTable(list);
    }

    /**
     * 导出报告列表
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:export')")
    @Log(title = "报告管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, BizReport report)
    {
        List<BizReport> list = reportService.selectReportList(report);
        List<BizReportExportVo> exportList = new java.util.ArrayList<>();
        for (BizReport item : list)
        {
            BizReportExportVo vo = new BizReportExportVo();
            BeanUtils.copyProperties(item, vo);
            exportList.add(vo);
        }
        ExcelUtil<BizReportExportVo> util = new ExcelUtil<>(BizReportExportVo.class);
        util.exportExcel(response, exportList, "报告数据");
    }

    /**
     * 根据报告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(reportService.selectReportById(id));
    }

    /**
     * 根据模板ID查询字段列表（报告管理内部使用）
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:list')")
    @GetMapping(value = "/templateFields/{templateId}")
    public AjaxResult getTemplateFields(@PathVariable Long templateId)
    {
        List<BizTemplateField> fields = templateFieldService.selectFieldListByTemplateId(templateId);
        return success(fields);
    }

    /**
     * 新增报告
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:add')")
    @Log(title = "报告管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(BizReport report, @RequestParam(value = "pdfUpload", required = false) MultipartFile pdfUpload) throws Exception
    {
        report.setCreateBy(getUsername());
        return toAjax(reportService.insertReport(report, pdfUpload));
    }

    /**
     * 修改报告
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:edit')")
    @Log(title = "报告管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(BizReport report,
                           @RequestParam(value = "pdfUpload", required = false) MultipartFile pdfUpload,
                           @RequestParam(value = "removePdf", required = false) String removePdf) throws Exception
    {
        report.setUpdateBy(getUsername());
        boolean isRemovePdf = "true".equals(removePdf);
        return toAjax(reportService.updateReport(report, pdfUpload, isRemovePdf));
    }

    /**
     * 删除报告
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:remove')")
    @Log(title = "报告管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(reportService.deleteReportByIds(ids));
    }

    /**
     * 下载报告PDF附件
     */
    @PreAuthorize("@ss.hasPermi('report:reportList:query')")
    @GetMapping("/downloadPdf/{reportId}")
    public void downloadPdf(@PathVariable Long reportId, HttpServletResponse response)
    {
        BizReport report = reportService.selectReportById(reportId);
        if (report == null || StringUtils.isEmpty(report.getPdfFile()))
        {
            throw new RuntimeException("PDF文件不存在");
        }

        String pdfFilePath = report.getPdfFile();
        String relativePath = StringUtils.substringAfter(pdfFilePath, Constants.RESOURCE_PREFIX);
        String absolutePath = RuoYiConfig.getProfile() + relativePath;
        File file = new File(absolutePath);
        if (!file.exists())
        {
            throw new RuntimeException("PDF文件不存在");
        }

        FileInputStream fis = null;
        OutputStream os = null;
        try
        {
            fis = new FileInputStream(file);
            os = response.getOutputStream();
            response.setContentType("application/pdf");
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(file.getName(), "UTF-8").replaceAll("\\+", "%20"));
            byte[] buffer = new byte[8192];
            int len;
            while ((len = fis.read(buffer)) != -1)
            {
                os.write(buffer, 0, len);
            }
            os.flush();
        }
        catch (Exception e)
        {
            throw new RuntimeException("下载PDF文件失败: " + e.getMessage());
        }
        finally
        {
            try { if (fis != null) fis.close(); } catch (Exception ignored) {}
            try { if (os != null) os.close(); } catch (Exception ignored) {}
        }
    }

    /**
     * 公开查询报告详情（无需登录，二维码扫描用）
     */
    @Anonymous
    @GetMapping("/public/detail")
    public AjaxResult publicDetail(@RequestParam("reportId") String reportId)
    {
        if (StringUtils.isEmpty(reportId))
        {
            return error("报告编号不能为空");
        }
        BizReport report = reportService.selectReportByReportNo(reportId);
        if (report == null)
        {
            return error("报告不存在");
        }
        return success(report);
    }

    /**
     * 公开下载PDF（无需登录，二维码扫描用）
     */
    @Anonymous
    @GetMapping("/public/downloadPdf")
    public void publicDownloadPdf(@RequestParam("reportId") String reportId, HttpServletResponse response)
    {
        if (StringUtils.isEmpty(reportId))
        {
            throw new RuntimeException("报告编号不能为空");
        }
        BizReport report = reportService.selectReportByReportNo(reportId);
        if (report == null || StringUtils.isEmpty(report.getPdfFile()))
        {
            throw new RuntimeException("PDF文件不存在");
        }

        String pdfFilePath = report.getPdfFile();
        String relativePath = StringUtils.substringAfter(pdfFilePath, Constants.RESOURCE_PREFIX);
        String absolutePath = RuoYiConfig.getProfile() + relativePath;
        File file = new File(absolutePath);
        if (!file.exists())
        {
            throw new RuntimeException("PDF文件不存在");
        }

        FileInputStream fis = null;
        OutputStream os = null;
        try
        {
            fis = new FileInputStream(file);
            os = response.getOutputStream();
            response.setContentType("application/pdf");
            response.setContentLengthLong(file.length());
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(file.getName(), "UTF-8").replaceAll("\\+", "%20"));
            byte[] buffer = new byte[8192];
            int len;
            while ((len = fis.read(buffer)) != -1)
            {
                os.write(buffer, 0, len);
            }
            os.flush();
        }
        catch (Exception e)
        {
            throw new RuntimeException("下载PDF文件失败: " + e.getMessage());
        }
        finally
        {
            try { if (fis != null) fis.close(); } catch (Exception ignored) {}
            try { if (os != null) os.close(); } catch (Exception ignored) {}
        }
    }

    /**
     * 公开查询模板字段（无需登录，二维码扫描用）
     */
    @Anonymous
    @GetMapping("/public/templateFields/{templateId}")
    public AjaxResult publicTemplateFields(@PathVariable Long templateId)
    {
        List<BizTemplateField> fields = templateFieldService.selectFieldListByTemplateId(templateId);
        return success(fields);
    }
}
