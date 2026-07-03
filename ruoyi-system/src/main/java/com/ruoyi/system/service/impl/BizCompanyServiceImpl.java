package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.BizCompany;
import com.ruoyi.system.mapper.BizCompanyMapper;
import com.ruoyi.system.service.IBizCompanyService;

/**
 * 公司管理 服务层实现
 *
 * @author ruoyi
 */
@Service
public class BizCompanyServiceImpl implements IBizCompanyService
{
    @Autowired
    private BizCompanyMapper companyMapper;

    /**
     * 查询公司列表
     *
     * @param company 公司信息
     * @return 公司集合
     */
    @Override
    public List<BizCompany> selectCompanyList(BizCompany company)
    {
        return companyMapper.selectCompanyList(company);
    }

    /**
     * 根据ID查询公司
     *
     * @param id 公司ID
     * @return 公司信息
     */
    @Override
    public BizCompany selectCompanyById(Long id)
    {
        return companyMapper.selectCompanyById(id);
    }

    /**
     * 查询所有公司
     *
     * @return 公司集合
     */
    @Override
    public List<BizCompany> selectCompanyAll()
    {
        return companyMapper.selectCompanyAll();
    }

    /**
     * 新增公司
     *
     * @param company 公司信息
     * @return 结果
     */
    @Override
    public int insertCompany(BizCompany company)
    {
        return companyMapper.insertCompany(company);
    }

    /**
     * 修改公司
     *
     * @param company 公司信息
     * @return 结果
     */
    @Override
    public int updateCompany(BizCompany company)
    {
        return companyMapper.updateCompany(company);
    }

    /**
     * 根据ID删除公司
     *
     * @param id 公司ID
     * @return 结果
     */
    @Override
    public int deleteCompanyById(Long id)
    {
        return companyMapper.deleteCompanyById(id);
    }

    /**
     * 批量删除公司
     *
     * @param ids 需要删除的公司ID数组
     * @return 结果
     */
    @Override
    public int deleteCompanyByIds(Long[] ids)
    {
        return companyMapper.deleteCompanyByIds(ids);
    }
}
