package org.jeecg.modules.system.controller;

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
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceClientRspDto;
import org.jeecg.modules.system.entity.TDeviceClient;
import org.jeecg.modules.system.service.ITDeviceClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
 /**
 * @Description: 客户设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Tag(name="客户设备表")
@RestController
@RequestMapping("/tDeviceClient")
@Slf4j
public class TDeviceClientController extends JeecgController<TDeviceClient, ITDeviceClientService> {
	@Autowired
	private ITDeviceClientService tDeviceClientService;

     /**
      * 分页列表查询
      *
      * @param reqDto
      * @param pageNo
      * @param pageSize
      * @return
      */
     //@AutoLog(value = "设备轨迹表-分页列表查询")
     @Operation(summary = "设备轨迹表-我的分页列表查询")
     @GetMapping(value = "/my/list")
     public Result<IPage<MyDeviceClientRspDto>> queryMyPageList(DeviceListReqDto reqDto,
                                                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

         LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
         if (sysUser == null) {
             throw new JeecgBootBizTipException("用户不存在！");
         }
         if (!sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
             throw new JeecgBootBizTipException("非客户，不允许调用！");
         }
         reqDto.setUserId(sysUser.getId());
         Page<TDeviceClient> page = new Page<TDeviceClient>(pageNo, pageSize);
         IPage<MyDeviceClientRspDto> pageList = tDeviceClientService.myPageList(page, reqDto);
         return Result.OK(pageList);
     }


     /**
	 *   添加
	 *
	 * @param tDeviceClient
	 * @return
	 */
	@AutoLog(value = "客户设备表-添加")
	@Operation(summary="客户设备表-添加")
	@RequiresPermissions("aa:t_device_client:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TDeviceClient tDeviceClient) {
		tDeviceClientService.save(tDeviceClient);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tDeviceClient
	 * @return
	 */
	@AutoLog(value = "客户设备表-编辑")
	@Operation(summary="客户设备表-编辑")
	@RequiresPermissions("aa:t_device_client:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TDeviceClient tDeviceClient) {
		tDeviceClientService.updateById(tDeviceClient);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "客户设备表-通过id删除")
	@Operation(summary="客户设备表-通过id删除")
	@RequiresPermissions("aa:t_device_client:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tDeviceClientService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "客户设备表-批量删除")
	@Operation(summary="客户设备表-批量删除")
	@RequiresPermissions("aa:t_device_client:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tDeviceClientService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "客户设备表-通过id查询")
	@Operation(summary="客户设备表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TDeviceClient> queryById(@RequestParam(name="id",required=true) String id) {
		TDeviceClient tDeviceClient = tDeviceClientService.getById(id);
		if(tDeviceClient==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tDeviceClient);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tDeviceClient
    */
    @RequiresPermissions("aa:t_device_client:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TDeviceClient tDeviceClient) {
        return super.exportXls(request, tDeviceClient, TDeviceClient.class, "客户设备表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("aa:t_device_client:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TDeviceClient.class);
    }

}
