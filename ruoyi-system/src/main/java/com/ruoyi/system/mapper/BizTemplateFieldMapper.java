package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BizTemplateField;

public interface BizTemplateFieldMapper {
    public List<BizTemplateField> selectFieldListByTemplateId(Long templateId);
    public BizTemplateField selectFieldById(Long id);
    public int insertField(BizTemplateField field);
    public int updateField(BizTemplateField field);
    public int deleteFieldById(Long id);
    public int deleteFieldByTemplateId(Long templateId);
}
