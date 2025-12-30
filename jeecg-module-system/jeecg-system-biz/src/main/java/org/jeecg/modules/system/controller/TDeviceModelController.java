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
import org.jeecg.modules.system.entity.TDeviceModel;
import org.jeecg.modules.system.service.ITDeviceModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: 设备型号
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Tag(name="设备型号")
@RestController
@RequestMapping("/tDeviceModel")
@Slf4j
public class TDeviceModelController extends JeecgController<TDeviceModel, ITDeviceModelService> {
	@Autowired
	private ITDeviceModelService tDeviceModelService;

	/**
	 * 分页列表查询
	 *
	 * @param tDeviceModel
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "设备型号-分页列表查询")
	@Operation(summary="设备型号-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TDeviceModel>> queryPageList(TDeviceModel tDeviceModel,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<TDeviceModel> queryWrapper = QueryGenerator.initQueryWrapper(tDeviceModel, req.getParameterMap());
		Page<TDeviceModel> page = new Page<TDeviceModel>(pageNo, pageSize);
		IPage<TDeviceModel> pageList = tDeviceModelService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

     /**
      * 列表查询
      *
      * @param tDeviceModel
      * @param req
      * @return
      */
     @Operation(summary="设备型号-列表查询")
     @GetMapping(value = "/list/all")
     public Result<List<TDeviceModel>> queryList(TDeviceModel tDeviceModel,
                                                      HttpServletRequest req) {
         QueryWrapper<TDeviceModel> queryWrapper = QueryGenerator.initQueryWrapper(tDeviceModel, req.getParameterMap());
         List<TDeviceModel> pageList = tDeviceModelService.list(queryWrapper);
         return Result.OK(pageList);
     }

	/**
	 *   添加
	 *
	 * @param tDeviceModel
	 * @return
	 */
	@AutoLog(value = "设备型号-添加")
	@Operation(summary="设备型号-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TDeviceModel tDeviceModel) {
		tDeviceModelService.save(tDeviceModel);

		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param tDeviceModel
	 * @return
	 */
	@AutoLog(value = "设备型号-编辑")
	@Operation(summary="设备型号-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TDeviceModel tDeviceModel) {
		tDeviceModelService.updateById(tDeviceModel);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备型号-通过id删除")
	@Operation(summary="设备型号-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tDeviceModelService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备型号-批量删除")
	@Operation(summary="设备型号-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tDeviceModelService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "设备型号-通过id查询")
	@Operation(summary="设备型号-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TDeviceModel> queryById(@RequestParam(name="id",required=true) String id) {
		TDeviceModel tDeviceModel = tDeviceModelService.getById(id);
		if(tDeviceModel==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tDeviceModel);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tDeviceModel
    */
    @RequiresPermissions("aa:t_device_model:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TDeviceModel tDeviceModel) {
        return super.exportXls(request, tDeviceModel, TDeviceModel.class, "设备型号");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("aa:t_device_model:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TDeviceModel.class);
    }

}
