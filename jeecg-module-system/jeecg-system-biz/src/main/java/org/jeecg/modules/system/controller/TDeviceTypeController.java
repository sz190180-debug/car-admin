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
import org.jeecg.modules.system.entity.TDeviceType;
import org.jeecg.modules.system.service.ITDeviceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: 设备类型
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Tag(name="设备类型")
@RestController
@RequestMapping("/tDeviceType")
@Slf4j
public class TDeviceTypeController extends JeecgController<TDeviceType, ITDeviceTypeService> {
	@Autowired
	private ITDeviceTypeService tDeviceTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param tDeviceType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "设备类型-分页列表查询")
	@Operation(summary="设备类型-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TDeviceType>> queryPageList(TDeviceType tDeviceType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<TDeviceType> queryWrapper = QueryGenerator.initQueryWrapper(tDeviceType, req.getParameterMap());
		Page<TDeviceType> page = new Page<TDeviceType>(pageNo, pageSize);
		IPage<TDeviceType> pageList = tDeviceTypeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

     /**
      * 列表查询
      *
      * @param tDeviceType
      * @param req
      * @return
      */
     @Operation(summary="设备类型-列表查询")
     @GetMapping(value = "/list/all")
     public Result<List<TDeviceType>> queryList(TDeviceType tDeviceType,
                                                     HttpServletRequest req) {
         QueryWrapper<TDeviceType> queryWrapper = QueryGenerator.initQueryWrapper(tDeviceType, req.getParameterMap());
         List<TDeviceType> pageList = tDeviceTypeService.list(queryWrapper);
         return Result.OK(pageList);
     }

	/**
	 *   添加
	 *
	 * @param tDeviceType
	 * @return
	 */
	@AutoLog(value = "设备类型-添加")
	@Operation(summary="设备类型-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TDeviceType tDeviceType) {
		tDeviceTypeService.save(tDeviceType);

		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param tDeviceType
	 * @return
	 */
	@AutoLog(value = "设备类型-编辑")
	@Operation(summary="设备类型-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TDeviceType tDeviceType) {
		tDeviceTypeService.updateById(tDeviceType);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "设备类型-通过id删除")
	@Operation(summary="设备类型-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tDeviceTypeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "设备类型-批量删除")
	@Operation(summary="设备类型-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tDeviceTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "设备类型-通过id查询")
	@Operation(summary="设备类型-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TDeviceType> queryById(@RequestParam(name="id",required=true) String id) {
		TDeviceType tDeviceType = tDeviceTypeService.getById(id);
		if(tDeviceType==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tDeviceType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tDeviceType
    */
    @RequiresPermissions("aa:t_device_type:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TDeviceType tDeviceType) {
        return super.exportXls(request, tDeviceType, TDeviceType.class, "设备类型");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("aa:t_device_type:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TDeviceType.class);
    }

}
