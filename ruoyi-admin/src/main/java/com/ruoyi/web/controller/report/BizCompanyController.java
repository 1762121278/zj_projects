package com.ruoyi.web.controller.report;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.BizCompany;
import com.ruoyi.system.service.IBizCompanyService;

/**
 * 公司管理 信息操作处理
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/report/company")
public class BizCompanyController extends BaseController
{
    @Autowired
    private IBizCompanyService companyService;

    /**
     * 获取公司列表
     */
    @PreAuthorize("@ss.hasPermi('report:company:list')")
    @GetMapping("/list")
    public TableDataInfo list(BizCompany company)
    {
        startPage();
        List<BizCompany> list = companyService.selectCompanyList(company);
        return getDataTable(list);
    }

    /**
     * 获取所有公司
     */
    @PreAuthorize("@ss.hasPermi('report:company:list')")
    @GetMapping("/all")
    public AjaxResult all()
    {
        return success(companyService.selectCompanyAll());
    }

    /**
     * 根据公司编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('report:company:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(companyService.selectCompanyById(id));
    }

    /**
     * 新增公司
     */
    @PreAuthorize("@ss.hasPermi('report:company:add')")
    @Log(title = "公司管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody BizCompany company)
    {
        company.setCreateBy(getUsername());
        return toAjax(companyService.insertCompany(company));
    }

    /**
     * 修改公司
     */
    @PreAuthorize("@ss.hasPermi('report:company:edit')")
    @Log(title = "公司管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody BizCompany company)
    {
        company.setUpdateBy(getUsername());
        return toAjax(companyService.updateCompany(company));
    }

    /**
     * 删除公司
     */
    @PreAuthorize("@ss.hasPermi('report:company:remove')")
    @Log(title = "公司管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(companyService.deleteCompanyByIds(ids));
    }
}
