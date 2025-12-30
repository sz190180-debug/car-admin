package org.jeecg.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.system.entity.TWorkOrderHis;
import org.jeecg.modules.system.service.ITWorkOrderHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
 /**
 * @Description: 工单历史表
 * @Author: jeecg-boot
 * @Date:   2025-11-29
 * @Version: V1.0
 */
@Tag(name="工单历史表")
@RestController
@RequestMapping("/tWorkOrderHis")
@Slf4j
public class TWorkOrderHisController extends JeecgController<TWorkOrderHis, ITWorkOrderHisService> {
	@Autowired
	private ITWorkOrderHisService tWorkOrderHisService;

	/**
	 * 分页列表查询
	 *
	 * @param tWorkOrderHis
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工单历史表-分页列表查询")
	@Operation(summary="工单历史表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TWorkOrderHis>> queryPageList(TWorkOrderHis tWorkOrderHis,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<TWorkOrderHis> queryWrapper = QueryGenerator.initQueryWrapper(tWorkOrderHis, req.getParameterMap());
		Page<TWorkOrderHis> page = new Page<TWorkOrderHis>(pageNo, pageSize);
		IPage<TWorkOrderHis> pageList = tWorkOrderHisService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tWorkOrderHis
	 * @return
	 */
	@AutoLog(value = "工单历史表-添加")
	@Operation(summary="工单历史表-添加")
	//@RequiresPermissions("aa:t_work_order_his:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TWorkOrderHis tWorkOrderHis) {
		tWorkOrderHisService.save(tWorkOrderHis);

		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param tWorkOrderHis
	 * @return
	 */
	@AutoLog(value = "工单历史表-编辑")
	@Operation(summary="工单历史表-编辑")
	//@RequiresPermissions("aa:t_work_order_his:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TWorkOrderHis tWorkOrderHis) {
		tWorkOrderHisService.updateById(tWorkOrderHis);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工单历史表-通过id删除")
	@Operation(summary="工单历史表-通过id删除")
	//@RequiresPermissions("aa:t_work_order_his:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tWorkOrderHisService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工单历史表-批量删除")
	@Operation(summary="工单历史表-批量删除")
	//@RequiresPermissions("aa:t_work_order_his:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tWorkOrderHisService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工单历史表-通过id查询")
	@Operation(summary="工单历史表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TWorkOrderHis> queryById(@RequestParam(name="id",required=true) String id) {
		TWorkOrderHis tWorkOrderHis = tWorkOrderHisService.getById(id);
		if(tWorkOrderHis==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tWorkOrderHis);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tWorkOrderHis
    */
    //@RequiresPermissions("aa:t_work_order_his:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TWorkOrderHis tWorkOrderHis) {
        return super.exportXls(request, tWorkOrderHis, TWorkOrderHis.class, "工单历史表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("aa:t_work_order_his:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TWorkOrderHis.class);
    }

}
