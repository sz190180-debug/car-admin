package org.jeecg.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.system.dto.req.CompanyIdReqDto;
import org.jeecg.modules.system.dto.req.CompanyRegistryReqDto;
import org.jeecg.modules.system.entity.TCompany;

import java.util.List;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
public interface ITCompanyService extends IService<TCompany> {

    void register(CompanyRegistryReqDto companyRegistryReqDto);

    void review(CompanyIdReqDto tCompany);

    List<TCompany> queryList(QueryWrapper<TCompany> queryWrapper);

    void deleteById(String id);
}
