package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.BizCompany;

public interface BizCompanyMapper {
    public List<BizCompany> selectCompanyList(BizCompany company);
    public BizCompany selectCompanyById(Long id);
    public int insertCompany(BizCompany company);
    public int updateCompany(BizCompany company);
    public int deleteCompanyById(Long id);
    public int deleteCompanyByIds(Long[] ids);
    public List<BizCompany> selectCompanyAll();
}
