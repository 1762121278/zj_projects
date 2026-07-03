package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BizReportTemplate;

public interface BizReportTemplateMapper {
    public List<BizReportTemplate> selectTemplateList(BizReportTemplate template);
    public BizReportTemplate selectTemplateById(Long id);
    public int insertTemplate(BizReportTemplate template);
    public int updateTemplate(BizReportTemplate template);
    public int deleteTemplateById(Long id);
    public int deleteTemplateByIds(Long[] ids);
    public List<BizReportTemplate> selectTemplateAll();
}
