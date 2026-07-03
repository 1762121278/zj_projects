package com.ruoyi.web.controller.report;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.BizReportTemplate;
import com.ruoyi.system.domain.BizTemplateField;
import com.ruoyi.system.service.IBizReportTemplateService;

/**
 * 报告模板 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/report/template")
public class BizReportTemplateController extends BaseController
{
    @Autowired
    private IBizReportTemplateService templateService;

    /**
     * 获取模板列表
     */
    @PreAuthorize("@ss.hasPermi('report:template:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizReportTemplate template){
        startPage();
        List<BizReportTemplate> list = templateService.selectTemplateList(template);
        return getDataTable(list);
    }

    /**
     * 获取所有模板
     */
    @PreAuthorize("@ss.hasPermi('report:template:list')")
    @GetMapping("/all")
    public AjaxResult all()
    {
        return success(templateService.selectTemplateAll());
    }

    /**
     * 根据模板编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('report:template:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(templateService.selectTemplateById(id));
    }

    /**
     * 新增模板
     */
    @PreAuthorize("@ss.hasPermi('report:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizReportTemplate template)
    {
        template.setCreateBy(getUsername());
        int count = template.getFields() == null ? 0 : template.getFields().size();
        template.setFieldCount(count);
        return toAjax(templateService.insertTemplate(template));
    }

    /**
     * 修改模板
     */
    @PreAuthorize("@ss.hasPermi('report:template:edit')")
    @Log(title = "模板管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizReportTemplate template)
    {
        template.setUpdateBy(getUsername());
        int count = template.getFields() == null ? 0 : template.getFields().size();
        template.setFieldCount(count);
        return toAjax(templateService.updateTemplate(template));
    }

    /**
     * 删除模板
     */
    @PreAuthorize("@ss.hasPermi('report:template:remove')")
    @Log(title = "模板管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(templateService.deleteTemplateByIds(ids));
    }

    /**
     * 导出模板为 JSON 文件
     */
    @PreAuthorize("@ss.hasPermi('report:template:export')")
    @Log(title = "模板管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export/{id}")
    public void exportJson(@PathVariable Long id, HttpServletResponse response) throws IOException
    {
        BizReportTemplate template = templateService.selectTemplateById(id);
        if (template == null)
        {
            response.sendError(404, "模板不存在");
            return;
        }

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("name", template.getName());
        exportData.put("code", template.getCode());
        exportData.put("description", template.getDescription());

        List<Map<String, Object>> fieldList = new ArrayList<>();
        if (template.getFields() != null)
        {
            for (BizTemplateField field : template.getFields())
            {
                Map<String, Object> f = new LinkedHashMap<>();
                f.put("sortOrder", field.getSortOrder());
                f.put("label", field.getLabel());
                f.put("fieldKey", field.getFieldKey());
                f.put("fieldType", field.getFieldType());
                f.put("required", field.getRequired());
                f.put("placeholder", field.getPlaceholder());
                f.put("defaultValue", field.getDefaultValue());
                f.put("options", field.getOptions());
                fieldList.add(f);
            }
        }
        exportData.put("fields", fieldList);

        String jsonString = JSON.toJSONString(exportData, com.alibaba.fastjson2.JSONWriter.Feature.PrettyFormat);
        byte[] bytes = jsonString.getBytes(StandardCharsets.UTF_8);

        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + template.getCode() + "_template.json");
        response.setContentLength(bytes.length);
        response.getOutputStream().write(bytes);
        response.getOutputStream().flush();
    }

    /**
     * 从 JSON 文件导入模板
     */
    @PreAuthorize("@ss.hasPermi('report:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importJson(@RequestParam("file") MultipartFile file) throws IOException
    {
        if (file.isEmpty())
        {
            return AjaxResult.error("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".json"))
        {
            return AjaxResult.error("请上传 .json 格式的文件");
        }

        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        JSONObject jsonObject;
        try
        {
            jsonObject = JSON.parseObject(content);
        }
        catch (Exception e)
        {
            return AjaxResult.error("JSON 文件解析失败：" + e.getMessage());
        }

        String name = jsonObject.getString("name");
        String code = jsonObject.getString("code");
        if (StringUtils.isEmpty(name) || StringUtils.isEmpty(code))
        {
            return AjaxResult.error("JSON 中缺少必填字段：name 或 code");
        }

        BizReportTemplate template = new BizReportTemplate();
        template.setName(name);
        template.setCode(code);
        template.setDescription(jsonObject.getString("description"));
        template.setCreateBy(getUsername());

        List<BizTemplateField> fields = new ArrayList<>();
        JSONArray fieldsArray = jsonObject.getJSONArray("fields");
        if (fieldsArray != null)
        {
            for (int i = 0; i < fieldsArray.size(); i++)
            {
                JSONObject fieldJson = fieldsArray.getJSONObject(i);
                BizTemplateField field = new BizTemplateField();
                field.setSortOrder(fieldJson.getInteger("sortOrder"));
                field.setLabel(fieldJson.getString("label"));
                field.setFieldKey(fieldJson.getString("fieldKey"));
                field.setFieldType(fieldJson.getString("fieldType"));
                field.setRequired(fieldJson.getInteger("required"));
                field.setPlaceholder(fieldJson.getString("placeholder"));
                field.setDefaultValue(fieldJson.getString("defaultValue"));
                field.setOptions(fieldJson.getString("options"));
                fields.add(field);
            }
        }
        template.setFields(fields);
        template.setFieldCount(fields.size());

        int result = templateService.insertTemplate(template);
        return toAjax(result);
    }
}
