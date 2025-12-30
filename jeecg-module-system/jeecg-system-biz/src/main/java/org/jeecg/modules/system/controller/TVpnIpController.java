package org.jeecg.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.system.entity.TVpnIp;
import org.jeecg.modules.system.service.ITVpnIpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
 /**
 * @Description: vpn IP分配表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Tag(name="vpn IP分配表")
@RestController
@RequestMapping("/tVpnIp")
@Slf4j
public class TVpnIpController extends JeecgController<TVpnIp, ITVpnIpService> {
	@Autowired
	private ITVpnIpService tVpnIdService;

	/**
	 * 分页列表查询
	 *
	 * @param tVpnIp
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "vpn IP分配表-分页列表查询")
	@Operation(summary="vpn IP分配表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TVpnIp>> queryPageList(TVpnIp tVpnIp,
                                               @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                               @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                               HttpServletRequest req) {


        QueryWrapper<TVpnIp> queryWrapper = QueryGenerator.initQueryWrapper(tVpnIp, req.getParameterMap());
		Page<TVpnIp> page = new Page<TVpnIp>(pageNo, pageSize);
		IPage<TVpnIp> pageList = tVpnIdService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tVpnIp
	 * @return
	 */
	@AutoLog(value = "vpn IP分配表-添加")
	@Operation(summary="vpn IP分配表-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TVpnIp tVpnIp) {
		tVpnIdService.save(tVpnIp);

		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param tVpnIp
	 * @return
	 */
	@AutoLog(value = "vpn IP分配表-编辑")
	@Operation(summary="vpn IP分配表-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TVpnIp tVpnIp) {
		tVpnIdService.updateById(tVpnIp);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "vpn IP分配表-通过id删除")
	@Operation(summary="vpn IP分配表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tVpnIdService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "vpn IP分配表-批量删除")
	@Operation(summary="vpn IP分配表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tVpnIdService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "vpn IP分配表-通过id查询")
	@Operation(summary="vpn IP分配表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TVpnIp> queryById(@RequestParam(name="id",required=true) String id) {
		TVpnIp tVpnIp = tVpnIdService.getById(id);
		if(tVpnIp ==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tVpnIp);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tVpnIp
    */
    @RequiresPermissions("aa:t_vpn_id:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TVpnIp tVpnIp) {
        return super.exportXls(request, tVpnIp, TVpnIp.class, "vpn IP分配表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("aa:t_vpn_id:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TVpnIp.class);
    }

}
