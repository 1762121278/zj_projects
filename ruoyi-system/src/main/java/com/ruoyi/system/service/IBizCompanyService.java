package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.BizCompany;

/**
 * 公司管理 服务层
 *
 * @author ruoyi
 */
public interface IBizCompanyService
{
    /**
     * 查询公司列表
     *
     * @param company 公司信息
     * @return 公司集合
     */
    public List<BizCompany> selectCompanyList(BizCompany company);

    /**
     * 根据ID查询公司
     *
     * @param id 公司ID
     * @return 公司信息
     */
    public BizCompany selectCompanyById(Long id);

    /**
     * 查询所有公司
     *
     * @return 公司集合
     */
    public List<BizCompany> selectCompanyAll();

    /**
     * 新增公司
     *
     * @param company 公司信息
     * @return 结果
     */
    public int insertCompany(BizCompany company);

    /**
     * 修改公司
     *
     * @param company 公司信息
     * @return 结果
     */
    public int updateCompany(BizCompany company);

    /**
     * 根据ID删除公司
     *
     * @param id 公司ID
     * @return 结果
     */
    public int deleteCompanyById(Long id);

    /**
     * 批量删除公司
     *
     * @param ids 需要删除的公司ID数组
     * @return 结果
     */
    public int deleteCompanyByIds(Long[] ids);
}
