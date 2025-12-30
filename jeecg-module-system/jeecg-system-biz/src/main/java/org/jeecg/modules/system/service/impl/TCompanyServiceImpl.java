package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.util.CodeGeneratorUtils;
import org.jeecg.common.util.PasswordUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.base.service.BaseCommonService;
import org.jeecg.modules.system.dto.req.CompanyIdReqDto;
import org.jeecg.modules.system.dto.req.CompanyRegistryReqDto;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.entity.TCompany;
import org.jeecg.modules.system.entity.TDeviceClient;
import org.jeecg.modules.system.entity.TDeviceTrace;
import org.jeecg.modules.system.mapper.TCompanyMapper;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.system.service.ITCompanyService;
import org.jeecg.modules.system.service.ITDeviceClientService;
import org.jeecg.modules.system.service.ITDeviceTraceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date: 2025-10-09
 * @Version: V1.0
 */
@Slf4j
@Service
public class TCompanyServiceImpl extends ServiceImpl<TCompanyMapper, TCompany> implements ITCompanyService {

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private BaseCommonService baseCommonService;

    @Autowired
    private ITDeviceClientService itDeviceClientService;

    @Autowired
    private ITDeviceTraceService itDeviceTraceService;

    @Autowired
    private RedisUtil redisUtil;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(CompanyRegistryReqDto companyRegistryReqDto) {
        if (!companyRegistryReqDto.getPassword().equals(companyRegistryReqDto.getConfirmPassword())) {
            throw new JeecgBootBizTipException("两次密码输入不一致，请重新输入!");
        }

        SysUser sysUser1 = sysUserService.getUserByPhone(companyRegistryReqDto.getPhone());
        if (sysUser1 != null) {
            throw new JeecgBootBizTipException("该手机号已注册");
        }

        if (oConvertUtils.isNotEmpty(companyRegistryReqDto.getEmail())) {
            SysUser sysUser3 = sysUserService.getUserByEmail(companyRegistryReqDto.getEmail());
            if (sysUser3 != null) {
                throw new JeecgBootBizTipException("邮箱已被注册");
            }
        }

        String redisKey = CommonConstant.REGISTRY_USER_REDIS_KEY_PRE + companyRegistryReqDto.getPhone();
        Object code = redisUtil.get(redisKey);

        if (null == code) {
            throw new JeecgBootBizTipException("手机验证码失效，请重新获取");
        }
        if (!companyRegistryReqDto.getSmsCode().equals(code.toString())) {
            throw new JeecgBootBizTipException("手机验证码失效，请重新获取");
        }

        if (oConvertUtils.isEmpty(companyRegistryReqDto.getName())) {
            throw new JeecgBootBizTipException("请输入真实姓名！");
        }

        TCompany tCompany = new TCompany();
        if (companyRegistryReqDto.getCompanyType().equals(UserTypeEnum.USER.getLevel()) && companyRegistryReqDto.getRegistryType() != null && companyRegistryReqDto.getRegistryType() == CommonConstant.REGISTRY_TYPE_CLIENT_USER) {
            // 普通客户注册，并填写了邀请码，则视为企业用户
            SysUser sysUser = sysUserService.lambdaQuery()
                    .eq(SysUser::getInvitationCode, companyRegistryReqDto.getInvitationCode())
                    .eq(SysUser::getStatus, CommonConstant.STATUS_ENABLE_INT)
                    .last("limit 1")
                    .one();
            if (sysUser == null) {
                throw new JeecgBootBizTipException("邀请人不存在，请重新输入邀请码!");
            }

            if (!sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
                throw new JeecgBootBizTipException("邀请人需要为企业客户！");
            }

            tCompany.setId(sysUser.getCompanyId());
            tCompany.setPhone(companyRegistryReqDto.getPhone());
        } else {
            BeanUtils.copyProperties(companyRegistryReqDto, tCompany);
            if (StringUtils.isNotEmpty(tCompany.getInvitationCode())) {
                // 有邀请码
                LambdaQueryWrapper<SysUser> sysUserLambdaQueryWrapper = new LambdaQueryWrapper<>();
                sysUserLambdaQueryWrapper.eq(SysUser::getInvitationCode, tCompany.getInvitationCode());

                SysUser user = sysUserService.getOne(sysUserLambdaQueryWrapper);
                if (user == null) {
                    throw new JeecgBootBizTipException("邀请人不存在，请重新输入邀请码!");
                }

                TCompany company = getById(user.getCompanyId());
                if (company == null) {
                    throw new JeecgBootBizTipException("邀请人企业不存在，请重新输入邀请码！");
                }

                tCompany.setParentId(user.getCompanyId());
                tCompany.setParentName(company.getCompanyName());
                tCompany.setInvitationName(user.getRealname());
                tCompany.setInvitationId(user.getId());
            }
            save(tCompany);
        }

        SysUser sysUser = new SysUser();
        sysUser.setEmail(companyRegistryReqDto.getEmail());
        sysUser.setRealname(companyRegistryReqDto.getName());

        // 设置企业id
        sysUser.setCompanyId(tCompany.getId());

        sysUser.setPassword(companyRegistryReqDto.getPassword());

        // 登录名改成手机号
        sysUser.setUsername(tCompany.getPhone());
        sysUser.setPhone(tCompany.getPhone());
        sysUser.setStatus(CommonConstant.USER_UNFREEZE);

        // 设置为网点
        sysUser.setUserType(companyRegistryReqDto.getCompanyType());

        // 设置专属邀请码
        sysUser.setInvitationCode(CodeGeneratorUtils.generateFromPhone(sysUser.getPhone(), 8));

        sysUser.setCreateTime(new Date());//设置创建时间
        String salt = oConvertUtils.randomGen(8);
        sysUser.setSalt(salt);
        String passwordEncode = PasswordUtil.encrypt(sysUser.getUsername(), sysUser.getPassword(), salt);
        sysUser.setPassword(passwordEncode);
        sysUser.setDelFlag(CommonConstant.DEL_FLAG_0);
        //用户表字段org_code不能在这里设置他的值
        sysUser.setOrgCode(null);

        // 默认 服务网点角色
        String roles = companyRegistryReqDto.getCompanyType().equals(UserTypeEnum.AGENT_COMPANY.getLevel()) ? "1976117070659883010" : "1979449393055768577";

        sysUserService.saveUser(sysUser, roles, null, null, false);
        baseCommonService.addLog("添加用户，username： " + sysUser.getUsername(), CommonConstant.LOG_TYPE_2, 2);

    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void review(CompanyIdReqDto tCompany) {

        TCompany company = this.getById(tCompany.getId());
        if (company == null) {
            throw new JeecgBootBizTipException("企业不存在，审核失败！");
        }

        if (tCompany.isHasPass()) {
            // 更新企业表
            LambdaUpdateWrapper<TCompany> companyLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
            companyLambdaUpdateWrapper.set(TCompany::getStatus, CommonConstant.REVIEW_YES);
            companyLambdaUpdateWrapper.eq(TCompany::getId, tCompany.getId());
            this.update(companyLambdaUpdateWrapper);

            // 更新企业默认管理员表
//            LambdaUpdateWrapper<SysUser> sysUserLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
//            sysUserLambdaUpdateWrapper.set(SysUser::getStatus, CommonConstant.REVIEW_YES);
//            sysUserLambdaUpdateWrapper.eq(SysUser::getCompanyId, tCompany.getId());
//            sysUserService.update(sysUserLambdaUpdateWrapper);
        } else {
            this.removeById(tCompany.getId());
            sysUserService.remove(new LambdaQueryWrapper<SysUser>().eq(SysUser::getCompanyId, tCompany.getId()));
        }

    }

    @Override
    public List<TCompany> queryList(QueryWrapper<TCompany> queryWrapper) {
        return this.list(queryWrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteById(String id) {

        TCompany company = getById(id);
        if (company == null) {
            throw new JeecgBootBizTipException("企业不存在，无法删除！");
        }

        if (company.getCompanyType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            Long count = itDeviceTraceService.lambdaQuery()
                    .eq(TDeviceTrace::getCompanyId, id)
                    .count();

            if (count > 0) {
                throw new JeecgBootBizTipException("当前网点下有设备存在，无法删除！");
            }
        } else if (company.getCompanyType().equals(UserTypeEnum.USER.getLevel())) {
            Long count = itDeviceClientService.lambdaQuery()
                    .eq(TDeviceClient::getCompanyId, id)
                    .count();

            if (count > 0) {
                throw new JeecgBootBizTipException("当前企业用户下有设备存在，无法删除！");
            }
        } else {
            throw new JeecgBootBizTipException("无法删除！");
        }


        // 删除企业表数据
        removeById(id);

        // 删除企业对应的用户表数据
        QueryWrapper<SysUser> sysUserQueryWrapper = new QueryWrapper<>();
        sysUserQueryWrapper.eq("company_id", id);
        sysUserService.remove(sysUserQueryWrapper);
    }
}
