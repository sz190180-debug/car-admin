package org.jeecg.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.system.dto.req.CompanyIdReqDto;
import org.jeecg.modules.system.dto.req.CompanyRegistryReqDto;
import org.jeecg.modules.system.entity.TCompany;
import org.jeecg.modules.system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Tag(name="企业表")
@RestController
@RequestMapping("/company")
@Slf4j
public class TCompanyController extends JeecgController<TCompany, ITCompanyService> {
	@Autowired
	private ITCompanyService tCompanyService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private ITWorkOrderService itWorkOrderService;

    @Autowired
    private ITDeviceTraceService itDeviceTraceService;

    @Autowired
    private ITDeviceClientService itDeviceClientService;

	/**
	 * 分页列表查询
	 *
	 * @param tCompany
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "企业表-分页列表查询")
	@Operation(summary="企业表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TCompany>> queryPageList(TCompany tCompany,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        if (sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("企业用户无法调用此接口！");
        }

        QueryWrapper<TCompany> queryWrapper = QueryGenerator.initQueryWrapper(tCompany, req.getParameterMap());
        LambdaQueryWrapper<TCompany> lambda = queryWrapper.lambda();

        if (sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            lambda.eq(TCompany::getParentId, sysUser.getCompanyId());
        }

        Page<TCompany> page = new Page<TCompany>(pageNo, pageSize);
		IPage<TCompany> pageList = tCompanyService.page(page, lambda);
		return Result.OK(pageList);
	}

     /**
      * 列表查询
      *
      * @param tCompany
      * @param req
      * @return
      */
     @Operation(summary="企业表-列表查询")
     @GetMapping(value = "/listAll")
     public Result<List<TCompany>> queryList(TCompany tCompany,
                                             HttpServletRequest req) {
         QueryWrapper<TCompany> queryWrapper = QueryGenerator.initQueryWrapper(tCompany, req.getParameterMap());
         queryWrapper.ne("company_type", UserTypeEnum.USER.getLevel());
         List<TCompany> pageList = tCompanyService.queryList(queryWrapper);
         return Result.OK(pageList);
     }

    /**
     * 列表查询
     *
     * @param tCompany
     * @param req
     * @return
     */
    @Operation(summary="企业表-列表查询")
    @GetMapping(value = "/client/listAll")
    public Result<List<TCompany>> queryClientList(TCompany tCompany,
                                            HttpServletRequest req) {
        QueryWrapper<TCompany> queryWrapper = QueryGenerator.initQueryWrapper(tCompany, req.getParameterMap());
        queryWrapper.eq("company_type", UserTypeEnum.USER.getLevel());
        List<TCompany> pageList = tCompanyService.queryList(queryWrapper);
        return Result.OK(pageList);
    }

     /**
      * 注册
      *
      * @param companyRegistryReqDto
      * @return
      */
     @AutoLog(value = "网点-注册")
     @Operation(summary="网点-注册")
     @PostMapping(value = "/register")
     @IgnoreAuth
     public Result<String> register(@RequestBody CompanyRegistryReqDto companyRegistryReqDto) {
         // 添加服务网点
         tCompanyService.register(companyRegistryReqDto);

         return Result.OK("注册成功！");
     }

     /**
      *  审核
      *
      * @param companyIdReqDto
      * @return
      */
     @AutoLog(value = "企业-审核")
     @Operation(summary="企业-审核")
     @RequestMapping(value = "/review", method = {RequestMethod.POST})
     public Result<String> review(@RequestBody CompanyIdReqDto companyIdReqDto) {
         tCompanyService.review(companyIdReqDto);
         return Result.OK("审核成功!");
     }

    /**
     *  企业表-补充信息
     *
     * @param tCompany
     * @return
     */
    @AutoLog(value = "企业表-补充信息")
    @Operation(summary="企业表-补充信息")
    @RequestMapping(value = "/perfect", method = {RequestMethod.POST})
    public Result<String> perfect(@RequestBody TCompany tCompany) {
        TCompany company = tCompanyService.getById(tCompany.getId());
        if (company == null) {
            throw new JeecgBootBizTipException("无法找到该企业用户，无法进行信息完善！");
        }

        if (company.getStatus().equals(CommonConstant.STATUS_ENABLE_INT)){
            throw new JeecgBootBizTipException("企业审核已通过，无需补充企业信息");
        }

        tCompanyService.updateById(tCompany);
        return Result.OK("补充成功!");
    }

	/**
	 *  编辑
	 *
	 * @param tCompany
	 * @return
	 */
	@AutoLog(value = "企业表-编辑")
	@Operation(summary="企业表-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.POST})
	public Result<String> edit(@RequestBody TCompany tCompany) {
		tCompanyService.updateById(tCompany);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "企业表-通过id删除")
	@Operation(summary="企业表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {


		tCompanyService.deleteById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "企业表-批量删除")
	@Operation(summary="企业表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tCompanyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "企业表-通过id查询")
	@Operation(summary="企业表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TCompany> queryById(@RequestParam(name="id",required=true) String id) {
		TCompany tCompany = tCompanyService.getById(id);
		if(tCompany==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tCompany);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tCompany
    */
    @RequiresPermissions("org.jeecg:t_company:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TCompany tCompany) {
        return super.exportXls(request, tCompany, TCompany.class, "企业表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("org.jeecg:t_company:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TCompany.class);
    }

}
