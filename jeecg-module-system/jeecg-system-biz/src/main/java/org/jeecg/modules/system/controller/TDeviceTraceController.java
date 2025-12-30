package org.jeecg.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.jeecg.common.constant.enums.ReturnStatusEnum;
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.dto.req.DeviceIdReqDto;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceRspDto;
import org.jeecg.modules.system.entity.*;
import org.jeecg.modules.system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description: 设备轨迹表
 * @Author: jeecg-boot
 * @Date: 2025-10-15
 * @Version: V1.0
 */
@Tag(name = "设备轨迹表")
@RestController
@RequestMapping("/tDeviceTrace")
@Slf4j
public class TDeviceTraceController extends JeecgController<TDeviceTrace, ITDeviceTraceService> {
    @Autowired
    private ITDeviceTraceService tDeviceTraceService;

    @Autowired
    private ITDeviceClientService tDeviceClientService;

    @Autowired
    private ITDeviceService tDeviceService;

    @Autowired
    private ITCompanyService tCompanyService;

    @Autowired
    private ITWorkOrderService itWorkOrderService;


    /**
     * 分页列表查询
     * @return
     */
    //@AutoLog(value = "设备轨迹表-分页列表查询")
    @Operation(summary = "查询过期设备")
    @GetMapping(value = "/my/deviceExpire")
    public Result<Long> deviceExpire() {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }
        if (!sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("非企业用户，不允许调用！");
        }

        DeviceListReqDto deviceListReqDto = new DeviceListReqDto();
        deviceListReqDto.setCompanyId(sysUser.getCompanyId());
        Long count = tDeviceTraceService.deviceExpire(deviceListReqDto);
        return Result.OK(count);
    }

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
    public Result<IPage<MyDeviceRspDto>> queryMyPageList(DeviceListReqDto reqDto,
                                                         @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }
        if (!sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            throw new JeecgBootBizTipException("非服务网点，不允许调用！");
        }
        reqDto.setCompanyId(sysUser.getCompanyId());
        Page<TDeviceTrace> page = new Page<TDeviceTrace>(pageNo, pageSize);
        IPage<MyDeviceRspDto> pageList = tDeviceTraceService.myPageList(page, reqDto);
        return Result.OK(pageList);
    }

    /**
     * 分页退货列表查询
     * @param pageNo
     * @param pageSize
     * @return
     */
    @Operation(summary = "设备轨迹表-分页退货列表查询")
    @GetMapping(value = "/return/list")
    public Result<IPage<MyDeviceRspDto>> queryReturnPageList(@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }
        if (sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("企业客户，不允许调用！");
        }
        TDeviceTrace tDeviceTrace = new TDeviceTrace();
        tDeviceTrace.setCompanyId(sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel()) ? sysUser.getCompanyId() : 0);
        tDeviceTrace.setReturnStatus(ReturnStatusEnum.RETURN.getLevel());
        Page<TDeviceTrace> page = new Page<TDeviceTrace>(pageNo, pageSize);
        IPage<MyDeviceRspDto> pageList = tDeviceTraceService.myPageList(page, tDeviceTrace);
        return Result.OK(pageList);
    }

    /**
     * 流动轨迹
     *
     * @param deviceIdReqDto
     * @return
     */
    @Operation(summary = "设备轨迹表-流动轨迹")
    @PostMapping(value = "/device/all")
    public Result<List<TDeviceTrace>> deviceAll(@RequestBody DeviceIdReqDto deviceIdReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("获取用户信息失败!");
        }

        if (sysUser.getUserType().equals(UserTypeEnum.SUPER_ADMIN.getLevel()) || sysUser.getUserType().equals(UserTypeEnum.COMPANY.getLevel())) {
            LambdaQueryWrapper<TDeviceTrace> tDeviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
            tDeviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
            tDeviceTraceLambdaQueryWrapper.orderByAsc(TDeviceTrace::getCreateTime);
            List<TDeviceTrace> list = tDeviceTraceService.list(tDeviceTraceLambdaQueryWrapper);
            return Result.OK(list);
        }

        throw new JeecgBootBizTipException("只有企业用户可以获取轨迹!");
    }

    /**
     * 申请退货
     *
     * @param
     * @return
     */
    @AutoLog(value = "设备表-申请退货")
    @Operation(summary = "设备表-申请退货")
    @RequestMapping(value = "/return/device", method = {RequestMethod.POST})
    public Result<String> returnDevice(@RequestBody DeviceIdReqDto deviceIdReqDto) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("获取用户信息失败！");
        }

        if (sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            TDeviceClient tDeviceClient = tDeviceClientService.lambdaQuery()
                    .eq(TDeviceClient::getDeviceId, deviceIdReqDto.getId())
                    .eq(TDeviceClient::getUserId, sysUser.getId())
                    .last("limit 1")
                    .one();

            if (tDeviceClient == null) {
                throw new JeecgBootBizTipException("找不到设备，无法退货！");
            }

            if (!tDeviceClient.getReturnStatus().equals(ReturnStatusEnum.NO_RETURN.getLevel())){
                throw new JeecgBootBizTipException("只有未退货状态才能申请退货！");
            }

            tDeviceClientService.lambdaUpdate()
                    .eq(TDeviceClient::getId, tDeviceClient.getId())
                    .set(TDeviceClient::getReturnStatus, ReturnStatusEnum.RETURN.getLevel())
                    .set(TDeviceClient::getReturnTime, new Date())
                    .update();

            // 客户申请退货处理逻辑
            LambdaQueryWrapper<TDeviceTrace> deviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
            deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
            deviceTraceLambdaQueryWrapper.orderByDesc(TDeviceTrace::getCreateTime);
            deviceTraceLambdaQueryWrapper.last("limit 1");
            TDeviceTrace tDeviceTrace = tDeviceTraceService.getOne(deviceTraceLambdaQueryWrapper);

            if (tDeviceTrace == null) {
                throw new JeecgBootBizTipException("找不到设备，无法退货！");
            }

            if (!tDeviceTrace.getReturnStatus().equals(ReturnStatusEnum.NO_RETURN.getLevel())) {
                throw new JeecgBootBizTipException("不可以重复申请退货！");
            }

            TCompany company = tCompanyService.getById(sysUser.getCompanyId());

            tDeviceTrace.setReturnCompanyId(sysUser.getCompanyId());
            tDeviceTrace.setReturnCompanyName(company.getCompanyName());
            tDeviceTrace.setReturnTime(new Date());
            tDeviceTrace.setReturnStatus(ReturnStatusEnum.RETURN.getLevel());
            tDeviceTraceService.updateById(tDeviceTrace);
        } else if (sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            // 服务网点申请退货处理逻辑
            LambdaQueryWrapper<TDeviceTrace> deviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
            deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
            deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getCompanyId, sysUser.getCompanyId());
            deviceTraceLambdaQueryWrapper.last("limit 1");
            TDeviceTrace tDeviceTrace = tDeviceTraceService.getOne(deviceTraceLambdaQueryWrapper);
            if (tDeviceTrace == null) {
                throw new JeecgBootBizTipException("找不到设备，无法退货！");
            }

            if (!tDeviceTrace.getReturnStatusParent().equals(ReturnStatusEnum.NO_RETURN.getLevel())) {
                throw new JeecgBootBizTipException("已申请退货，请勿重新申请！");
            }

            if (tDeviceTrace.getOutStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
                throw new JeecgBootBizTipException("设备已经出库，无法直接申请退货！");
            }

            TCompany company = tCompanyService.getById(sysUser.getCompanyId());

            tDeviceTraceService.lambdaUpdate()
                    .eq(TDeviceTrace::getId, tDeviceTrace.getId())
                    .set(TDeviceTrace::getReturnStatusParent, ReturnStatusEnum.RETURN.getLevel())
                    .set(TDeviceTrace::getReturnTimeParent, new Date())
                    .update();

            LambdaQueryWrapper<TDeviceTrace> deviceTraceParentLambdaQueryWrapper = new LambdaQueryWrapper<>();
            deviceTraceParentLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
            deviceTraceParentLambdaQueryWrapper.eq(TDeviceTrace::getCompanyId, tDeviceTrace.getParentCompanyId());
            deviceTraceParentLambdaQueryWrapper.last("limit 1");
            TDeviceTrace tDeviceTraceParent = tDeviceTraceService.getOne(deviceTraceParentLambdaQueryWrapper);

            if (tDeviceTraceParent == null) {
                throw new JeecgBootBizTipException("找不到上级网点存在设备，无法退货！");
            }

            if (!tDeviceTraceParent.getReturnStatus().equals(ReturnStatusEnum.NO_RETURN.getLevel())) {
                throw new JeecgBootBizTipException("不可以重复申请退货！");
            }

            tDeviceTraceParent.setReturnTime(new Date());
            tDeviceTraceParent.setReturnStatus(ReturnStatusEnum.RETURN.getLevel());
            tDeviceTraceParent.setReturnCompanyId(sysUser.getCompanyId());
            tDeviceTraceParent.setReturnCompanyName(company.getCompanyName());
            tDeviceTraceService.updateById(tDeviceTraceParent);
        } else {
            throw new JeecgBootBizTipException("无法申请退货处理！");
        }

        return Result.OK("退货申请成功!");
    }

    /**
     * 同意退货
     *
     * @param
     * @return
     */
    @AutoLog(value = "设备表-同意申请退货")
    @Operation(summary = "设备表-同意申请退货")
    @RequestMapping(value = "/return/agree", method = {RequestMethod.POST})
    public Result<String> returnAgree(@RequestBody DeviceIdReqDto deviceIdReqDto) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 同意退货
        LambdaQueryWrapper<TDeviceTrace> deviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getCompanyId, sysUser.getCompanyId());
        deviceTraceLambdaQueryWrapper.last("limit 1");
        TDeviceTrace tDeviceTrace = tDeviceTraceService.getOne(deviceTraceLambdaQueryWrapper);

        if (tDeviceTrace == null) {
            throw new JeecgBootBizTipException("找不到设备，无法同意退货申请！");
        }

        if (!tDeviceTrace.getReturnStatus().equals(ReturnStatusEnum.RETURN.getLevel())) {
            throw new JeecgBootBizTipException("未申请退货，无法同意退货！");
        }

        tDeviceTrace.setReturnStatus(ReturnStatusEnum.RETURN_OK.getLevel());
        tDeviceTrace.setOutStatus(CommonConstant.STATUS_DISABLE_INT);
        tDeviceTrace.setReturnStatus(ReturnStatusEnum.NO_RETURN.getLevel());
        tDeviceTraceService.updateById(tDeviceTrace);

        tDeviceTraceService.remove(new LambdaQueryWrapper<>(TDeviceTrace.class)
                .eq(TDeviceTrace::getParentCompanyId, sysUser.getCompanyId())
                .eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId())
        );

        tDeviceClientService.remove(new LambdaQueryWrapper<>(TDeviceClient.class)
                .eq(TDeviceClient::getDeviceId, deviceIdReqDto.getId())
        );

        if (sysUser.getUserType().equals(UserTypeEnum.SUPER_ADMIN.getLevel()) || sysUser.getUserType().equals(UserTypeEnum.COMPANY.getLevel())) {
            tDeviceService.lambdaUpdate()
                    .eq(TDevice::getId, deviceIdReqDto.getId())
                    .set(TDevice::getSoldStatus, CommonConstant.STATUS_DISABLE_INT)
                    .set(TDevice::getActiveStatus, CommonConstant.STATUS_DISABLE_INT)
                    .update();
        }

        // 同意退货后，关闭设备未处理的工单
        itWorkOrderService.lambdaUpdate()
                .eq(TWorkOrder::getDeviceId, deviceIdReqDto.getId())
                .ne(TWorkOrder::getStatus, CommonConstant.STATUS_OK_INT)
                .set(TWorkOrder::getStatus, CommonConstant.STATUS_OK_INT)
                .update();

        return Result.OK("退货申请成功!");
    }

    /**
     * 拒绝退货
     *
     * @param
     * @return
     */
    @AutoLog(value = "设备表-拒绝申请退货")
    @Operation(summary = "设备表-拒绝申请退货")
    @RequestMapping(value = "/return/refuse", method = {RequestMethod.POST})
    public Result<String> returnRefuse(@RequestBody DeviceIdReqDto deviceIdReqDto) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 拒绝退货
        LambdaQueryWrapper<TDeviceTrace> deviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getCompanyId, sysUser.getCompanyId());
        deviceTraceLambdaQueryWrapper.last("limit 1");
        TDeviceTrace tDeviceTrace = tDeviceTraceService.getOne(deviceTraceLambdaQueryWrapper);

        if (tDeviceTrace == null) {
            throw new JeecgBootBizTipException("找不到设备，无法拒绝退货申请！");
        }

        if (!tDeviceTrace.getReturnStatus().equals(ReturnStatusEnum.RETURN.getLevel())) {
            throw new JeecgBootBizTipException("未申请退货，无法拒绝退货！");
        }

        TDeviceTrace lastDeviceTrace = tDeviceTraceService.lambdaQuery()
                .eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId())
                .orderByDesc(TDeviceTrace::getId)
                .last("limit 1").one();

        if (lastDeviceTrace == null) {
            throw new JeecgBootBizTipException("找不到设备，无法拒绝退货申请！");
        }

        if (lastDeviceTrace.getCompanyId().equals(sysUser.getCompanyId())) {
            // 当前为最后一级服务网点
            tDeviceClientService.lambdaUpdate()
                    .eq(TDeviceClient::getDeviceId, deviceIdReqDto.getId())
                    .set(TDeviceClient::getReturnStatus, ReturnStatusEnum.NO_RETURN.getLevel())
                    .update();
        } else {
            tDeviceTraceService.lambdaUpdate()
                    .eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId())
                    .eq(TDeviceTrace::getParentCompanyId, sysUser.getCompanyId())
                    .set(TDeviceTrace::getReturnStatusParent, ReturnStatusEnum.NO_RETURN.getLevel())
                    .update();
        }

        tDeviceTrace.setReturnStatus(ReturnStatusEnum.NO_RETURN.getLevel());
        tDeviceTraceService.updateById(tDeviceTrace);
        return Result.OK("退货拒绝成功!");
    }

    /**
     * 恢复销售
     *
     * @param
     * @return
     */
    @AutoLog(value = "设备表-拒绝申请退货")
    @Operation(summary = "设备表-拒绝申请退货")
    @RequestMapping(value = "/return/recover", method = {RequestMethod.POST})
    public Result<String> returnRecover(@RequestBody DeviceIdReqDto deviceIdReqDto) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 同意退货
        LambdaQueryWrapper<TDeviceTrace> deviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>();
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getDeviceId, deviceIdReqDto.getId());
        deviceTraceLambdaQueryWrapper.eq(TDeviceTrace::getCompanyId, sysUser.getCompanyId());
        deviceTraceLambdaQueryWrapper.last("limit 1");
        TDeviceTrace tDeviceTrace = tDeviceTraceService.getOne(deviceTraceLambdaQueryWrapper);

        if (tDeviceTrace == null) {
            throw new JeecgBootBizTipException("找不到设备，无法恢复退货申请！");
        }

        if (!tDeviceTrace.getReturnStatus().equals(ReturnStatusEnum.RETURN.getLevel())) {
            throw new JeecgBootBizTipException("未申请退货，无法恢复退货申请！");
        }

        tDeviceTrace.setReturnStatus(ReturnStatusEnum.NO_RETURN.getLevel());
        tDeviceTraceService.updateById(tDeviceTrace);
        return Result.OK("设备恢复销售状态!");
    }

    /**
     * 添加
     *
     * @param tDeviceTrace
     * @return
     */
    @AutoLog(value = "设备轨迹表-添加")
    @Operation(summary = "设备轨迹表-添加")
    @RequiresPermissions("aa:t_device_trace:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody TDeviceTrace tDeviceTrace) {
        tDeviceTraceService.save(tDeviceTrace);

        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param tDeviceTrace
     * @return
     */
    @AutoLog(value = "设备轨迹表-编辑")
    @Operation(summary = "设备轨迹表-编辑")
    @RequiresPermissions("aa:t_device_trace:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody TDeviceTrace tDeviceTrace) {
        tDeviceTraceService.updateById(tDeviceTrace);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "设备轨迹表-通过id删除")
    @Operation(summary = "设备轨迹表-通过id删除")
    @RequiresPermissions("aa:t_device_trace:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        tDeviceTraceService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "设备轨迹表-批量删除")
    @Operation(summary = "设备轨迹表-批量删除")
    @RequiresPermissions("aa:t_device_trace:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.tDeviceTraceService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "设备轨迹表-通过id查询")
    @Operation(summary = "设备轨迹表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<TDeviceTrace> queryById(@RequestParam(name = "id", required = true) String id) {
        TDeviceTrace tDeviceTrace = tDeviceTraceService.getById(id);
        if (tDeviceTrace == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(tDeviceTrace);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param tDeviceTrace
     */
    @RequiresPermissions("aa:t_device_trace:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TDeviceTrace tDeviceTrace) {
        return super.exportXls(request, tDeviceTrace, TDeviceTrace.class, "设备轨迹表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("aa:t_device_trace:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TDeviceTrace.class);
    }

}
