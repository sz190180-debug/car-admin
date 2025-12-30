package org.jeecg.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.system.dto.req.*;
import org.jeecg.modules.system.entity.*;
import org.jeecg.modules.system.service.*;
import org.jeecg.modules.system.util.DateUtils;
import org.jeecg.modules.system.util.GeneratorUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @Description: 工单表
 * @Author: jeecg-boot
 * @Date:   2025-10-21
 * @Version: V1.0
 */
@Tag(name="工单表")
@RestController
@RequestMapping("/tWorkOrder")
@Slf4j
public class TWorkOrderController extends JeecgController<TWorkOrder, ITWorkOrderService> {

    @Autowired
	private ITWorkOrderService tWorkOrderService;

    @Autowired
    private ITDeviceClientService deviceClientService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private ITDeviceTraceService  deviceTraceService;

    @Autowired
    private ITDeviceService deviceService;

    @Autowired
    private ITWorkOrderHisService workOrderHisService;

	/**
	 * 分页列表查询
	 *
	 * @param tWorkOrder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "工单表-分页列表查询")
	@Operation(summary="工单表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<TWorkOrder>> queryPageList(TWorkOrder tWorkOrder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {

        LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        // 只有超管可以看所有的工单数据
        Page<TWorkOrder> page = new Page<TWorkOrder>(pageNo, pageSize);
        if (sysUser.getUserType().equals(UserTypeEnum.SUPER_ADMIN.getLevel())){
            QueryWrapper<TWorkOrder> queryWrapper = QueryGenerator.initQueryWrapper(tWorkOrder, req.getParameterMap());
            IPage<TWorkOrder> pageList = tWorkOrderService.page(page, queryWrapper);
            return Result.OK(pageList);
        } else if (sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())){
            tWorkOrder.setContactUserId(sysUser.getId());
            IPage<TWorkOrder> pageList = tWorkOrderService.userPageList(page, tWorkOrder);
            return Result.OK(pageList);
        }

        tWorkOrder.setCompanyId(sysUser.getCompanyId());
		IPage<TWorkOrder> pageList = tWorkOrderService.pageList(page, tWorkOrder);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tWorkOrder
	 * @return
	 */
	@AutoLog(value = "工单表-添加")
	@Operation(summary="工单表-添加")
	//@RequiresPermissions("aa:t_work_order:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody TWorkOrder tWorkOrder) {
		tWorkOrderService.save(tWorkOrder);

		return Result.OK("添加成功！");
	}

    /**
     * 申请工单
     *
     * @param workOrderDeviceApplyReqDto
     * @return
     */
    @AutoLog(value = "工单表-申请工单(企业设备)")
    @Operation(summary="工单表-申请工单(企业设备)")
    @IgnoreAuth
    @PostMapping(value = "/device/apply")
    public Result<String> deviceApply(@RequestBody WorkOrderDeviceApplyReqDto workOrderDeviceApplyReqDto) {

        TDevice tDevice = deviceService.lambdaQuery()
                .eq(TDevice::getSeq, workOrderDeviceApplyReqDto.getSeq())
                .last("limit 1")
                .one();

        if (tDevice == null) {
            throw new JeecgBootBizTipException("当前设备未注册，请注册后再试！");
        }

        // 拿到当前设备的上级服务网点
        TDeviceClient tDeviceClient = deviceClientService.lambdaQuery()
                .eq(TDeviceClient::getDeviceId, tDevice.getId())
                .last("limit 1")
                .one();

        if (tDeviceClient == null) {
            throw new JeecgBootBizTipException("找不到设备归属企业！");
        }

        if (tDeviceClient.getCompanyId() == null) {
            throw new JeecgBootBizTipException("找不到设备所属企业！");
        }

        if (tDeviceClient.getEnterpriseCompanyId() == null) {
            throw new JeecgBootBizTipException("找不到设备所属企业用户！");
        }

        SysUser sysUser = sysUserService.lambdaQuery()
                .eq(SysUser::getCompanyId, tDeviceClient.getEnterpriseCompanyId())
                .orderByAsc(SysUser::getCreateTime)
                .last("limit 1")
                .one();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("找不到企业用户，无法提交工单！");
        }

        Long count = tWorkOrderService.lambdaQuery()
                .eq(TWorkOrder::getDeviceId, tDevice.getId())
                .ne(TWorkOrder::getStatus, CommonConstant.STATUS_OK_INT)
                .count();

        if (count > 0) {
            throw new JeecgBootBizTipException("当前设备有正在处理的工单，请结单后再试！");
        }

        SysUser queryUser = new SysUser();
        queryUser.setCompanyId(tDeviceClient.getCompanyId());
        queryUser.setPost(CommonConstant.POST_ENGINEER);

        // 只允许有权限的工程师可以接单
        queryUser.setWorkOrderStatus(CommonConstant.STATUS_ENABLE_INT);

        SysUser companySysUser = sysUserService.queryPosUser(queryUser);

        if (companySysUser == null) {
            throw new JeecgBootBizTipException("无法找到上级审核通过的网点工程师，请联系销售！");
        }

        TWorkOrder tWorkOrder = new TWorkOrder();
        tWorkOrder.setDeviceId(tDevice.getId());
        tWorkOrder.setSeq(tDevice.getSeq());
        tWorkOrder.setDeviceType(tDevice.getDeviceType());
        tWorkOrder.setDeviceModel(tDevice.getDeviceModel());
        tWorkOrder.setOrderNo(GeneratorUtils.generateOrderNo(sysUser.getId()));
        tWorkOrder.setDescription(workOrderDeviceApplyReqDto.getDescription());
        tWorkOrder.setContactUser(sysUser.getRealname());
        tWorkOrder.setContactUserPhone(sysUser.getPhone());
        tWorkOrder.setContactUserId(sysUser.getId());
        tWorkOrder.setStatus(CommonConstant.STATUS_DISABLE_INT);
        tWorkOrder.setRemark(workOrderDeviceApplyReqDto.getRemark());
        tWorkOrder.setCompanyId(tDeviceClient.getCompanyId());
        tWorkOrder.setCountdownTime(new Date());
        tWorkOrder.setVpnIp(tDevice.getIp());
        tWorkOrder.setRcsIp(tDevice.getRcs());
        tWorkOrder.setDeviceRemark(tDevice.getRemark());
        tWorkOrder.setDeviceModelName(tDevice.getDeviceModelName());
        tWorkOrder.setDeviceTypeId(tDevice.getDeviceTypeId());
        tWorkOrder.setDeviceModelId(tDevice.getDeviceModelId());

        // 需要从上级随机分配工程师
//        tWorkOrder.setHandlerUser(companySysUser.getRealname());
//        tWorkOrder.setHandlerUserId(companySysUser.getId());
//        tWorkOrder.setHandlerUserPhone(companySysUser.getPhone());

        tWorkOrderService.save(tWorkOrder);

        return Result.OK("提交工单成功！");
    }

    /**
     * 申请工单
     *
     * @param seqDto
     * @return
     */
    @AutoLog(value = "工单表-查询最近的工单信息")
    @Operation(summary="工单表-查询最近的工单信息")
    @IgnoreAuth
    @PostMapping(value = "/device/info")
    public Result<TWorkOrder> deviceInfo(@RequestBody StringSeqDto seqDto) {

        TDevice tDevice = deviceService.lambdaQuery()
                .eq(TDevice::getSeq, seqDto.getSeq())
                .last("limit 1")
                .one();

        if (tDevice == null) {
            throw new JeecgBootBizTipException("设备不存在！");
        }

        TWorkOrder workOrder = tWorkOrderService.lambdaQuery()
                .eq(TWorkOrder::getDeviceId, tDevice.getId())
                .orderByDesc(TWorkOrder::getCreateTime)
                .last("limit 1")
                .one();

        return Result.ok(workOrder);
    }

    /**
     * 申请工单
     *
     * @param seqDto
     * @return
     */
    @AutoLog(value = "工单表-查询工单历史")
    @Operation(summary="工单表-查询工单历史")
    @IgnoreAuth
    @PostMapping(value = "/device/his")
    public Result<List<TWorkOrder> > deviceHis(@RequestBody StringSeqDto seqDto) {

        TDevice tDevice = deviceService.lambdaQuery()
                .eq(TDevice::getSeq, seqDto.getSeq())
                .last("limit 1")
                .one();

        if (tDevice == null) {
            throw new JeecgBootBizTipException("设备不存在！");
        }

        List<TWorkOrder> workOrder = tWorkOrderService.lambdaQuery()
                .eq(TWorkOrder::getDeviceId, tDevice.getId())
                .orderByDesc(TWorkOrder::getCreateTime)
                .last("limit 50")
                .list();

        return Result.ok(workOrder);
    }


    /**
     * 申请工单
     *
     * @param workOrderApplyReqDto
     * @return
     */
    @AutoLog(value = "工单表-申请工单")
    @Operation(summary="工单表-申请工单")
    //@RequiresPermissions("aa:t_work_order:add")
    @PostMapping(value = "/apply")
    public Result<String> apply(@RequestBody WorkOrderApplyReqDto workOrderApplyReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        if (!sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("只有企业用户可以申请工单！");
        }

        // 拿到当前设备的上级服务网点
        TDeviceClient tDeviceClient = deviceClientService.lambdaQuery()
                .eq(TDeviceClient::getDeviceId, workOrderApplyReqDto.getDeviceId())
                .last("limit 1")
                .one();

        if (tDeviceClient == null) {
            throw new JeecgBootBizTipException("找不到设备归属企业！");
        }

        if (tDeviceClient.getCompanyId() == null) {
            throw new JeecgBootBizTipException("找不到设备所属企业！");
        }

        Long count = tWorkOrderService.lambdaQuery()
                .eq(TWorkOrder::getDeviceId, workOrderApplyReqDto.getDeviceId())
                .ne(TWorkOrder::getStatus, CommonConstant.STATUS_OK_INT)
                .count();

        if (count > 0) {
            throw new JeecgBootBizTipException("当前设备有正在处理的工单，请结单后再试！");
        }

        SysUser queryUser = new SysUser();
        queryUser.setCompanyId(tDeviceClient.getCompanyId());
        queryUser.setPost(CommonConstant.POST_ENGINEER);

        // 只允许有权限的工程师可以接单
        queryUser.setWorkOrderStatus(CommonConstant.STATUS_ENABLE_INT);

        SysUser companySysUser = sysUserService.queryPosUser(queryUser);

        if (companySysUser == null) {
            throw new JeecgBootBizTipException("无法找到上级审核通过的网点工程师，请联系销售！");
        }

        TDevice device = deviceService.getById(workOrderApplyReqDto.getDeviceId());
        if (device == null) {
            throw new JeecgBootBizTipException("找不到设备！");
        }

        TWorkOrder tWorkOrder = new TWorkOrder();
        tWorkOrder.setDeviceId(workOrderApplyReqDto.getDeviceId());
        tWorkOrder.setSeq(device.getSeq());
        tWorkOrder.setDeviceType(device.getDeviceType());
        tWorkOrder.setDeviceModel(device.getDeviceModel());
        tWorkOrder.setOrderNo(GeneratorUtils.generateOrderNo(sysUser.getId()));
        tWorkOrder.setDescription(workOrderApplyReqDto.getDescription());
        tWorkOrder.setContactUser(sysUser.getRealname());
        tWorkOrder.setContactUserPhone(sysUser.getPhone());
        tWorkOrder.setContactUserId(sysUser.getId());
        tWorkOrder.setStatus(CommonConstant.STATUS_DISABLE_INT);
        tWorkOrder.setRemark(workOrderApplyReqDto.getRemark());
        tWorkOrder.setCompanyId(tDeviceClient.getCompanyId());
        tWorkOrder.setVpnIp(device.getIp());
        tWorkOrder.setRcsIp(device.getRcs());
        tWorkOrder.setCountdownTime(new Date());
        tWorkOrder.setDeviceRemark(device.getRemark());
        tWorkOrder.setDeviceModelName(device.getDeviceModelName());
        tWorkOrder.setDeviceTypeId(device.getDeviceTypeId());
        tWorkOrder.setDeviceModelId(device.getDeviceModelId());

        // 需要从上级随机分配工程师
//        tWorkOrder.setHandlerUser(companySysUser.getRealname());
//        tWorkOrder.setHandlerUserId(companySysUser.getId());
//        tWorkOrder.setHandlerUserPhone(companySysUser.getPhone());

        tWorkOrderService.save(tWorkOrder);

        return Result.OK("提交工单成功！");
    }

    /**
     *  开始处理工单
     *
     * @param idReqDto
     * @return
     */
    @AutoLog(value = "工单表-开始处理工单")
    @Operation(summary="工单表-开始处理工单")
    //@RequiresPermissions("aa:t_work_order:edit")
    @RequestMapping(value = "/process", method = {RequestMethod.POST})
    public Result<String> process(@RequestBody IdReqDto idReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("找不到用户信息!");
        }

        if (sysUser.getPost().equals(CommonConstant.POST_ENGINEER)){
            throw new JeecgBootBizTipException("只有工程师可以处理工单!");
        }

        if (sysUser.getWorkOrderStatus().equals(CommonConstant.STATUS_DISABLE_INT)){
            throw new JeecgBootBizTipException("只有审核通过的工程师可以处理工单!");
        }

        TWorkOrder workOrder = tWorkOrderService.getById(idReqDto.getId());
        if (workOrder == null) {
            throw new JeecgBootBizTipException("找不到工单！");
        }

        if (!workOrder.getCompanyId().equals(sysUser.getCompanyId())) {
            throw new JeecgBootBizTipException("非对应服务网点工程师，无法处理！");
        }

        if (!workOrder.getStatus().equals(CommonConstant.STATUS_DISABLE_INT)) {
            throw new JeecgBootBizTipException("只有待处理工单，才能处理！");
        }

        if (workOrder.getVpnCertStatus() != null && workOrder.getVpnCertStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            tWorkOrderService.lambdaUpdate()
                    .eq(TWorkOrder::getId, idReqDto.getId())
                    .set(TWorkOrder::getHandlerUser, sysUser.getRealname())
                    .set(TWorkOrder::getHandlerUserId, sysUser.getId())
                    .set(TWorkOrder::getHandlerUserPhone, sysUser.getPhone())
                    .set(TWorkOrder::getStatus, CommonConstant.STATUS_ENABLE_INT)
                    .set(TWorkOrder::getProcessDate, new Date())
                    .update();
            return Result.OK("开始处理工单!");
        }

        // 执行命令
        try {
            Process process = Runtime.getRuntime()
                    .exec(String.format("%s VPN_WORK_ORDER_NUM_%s %s %s", "/bin/bash /home/hx-server/car/sh/create_win.sh",
                            workOrder.getId(),
                            workOrder.getVpnIp(),
                            workOrder.getRcsIp()
                    ));

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                Date vpnCertEndTime = DateUtils.add(new Date(), 16, ChronoUnit.HOURS);
                tWorkOrderService.lambdaUpdate()
                        .eq(TWorkOrder::getId, idReqDto.getId())
                        .set(TWorkOrder::getHandlerUser, sysUser.getRealname())
                        .set(TWorkOrder::getHandlerUserId, sysUser.getId())
                        .set(TWorkOrder::getHandlerUserPhone, sysUser.getPhone())
                        .set(TWorkOrder::getStatus, CommonConstant.STATUS_ENABLE_INT)
                        .set(TWorkOrder::getVpnCertStatus, CommonConstant.STATUS_ENABLE_INT)
                        .set(TWorkOrder::getVpnCertEndTime, vpnCertEndTime)
                        .set(TWorkOrder::getProcessDate, new Date())
                        .update();
                return Result.OK("开始处理工单!");
            }
        } catch (Exception e){
            log.error("生成vpn 设备证书失败", e);
        }

        throw new JeecgBootBizTipException("证书生成失败，无法处理工单！");
    }

    /**
     *  结束处理工单
     *
     * @param idReqDto
     * @return
     */
    @AutoLog(value = "工单表-结束处理工单")
    @Operation(summary="工单表-结束处理工单")
    //@RequiresPermissions("aa:t_work_order:edit")
    @RequestMapping(value = "/processOk", method = {RequestMethod.POST})
    public Result<String> processOk(@RequestBody IdReqDto idReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("找不到用户信息!");
        }

        TWorkOrder workOrder = tWorkOrderService.getById(idReqDto.getId());
        if (workOrder == null) {
            throw new JeecgBootBizTipException("找不到工单！");
        }

        if (!workOrder.getCompanyId().equals(sysUser.getCompanyId())) {
            throw new JeecgBootBizTipException("非对应服务网点工程师，无法处理！");
        }

        if (!workOrder.getStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            throw new JeecgBootBizTipException("只有处理中工单，才能结单！");
        }

        Date currentDate = new Date();
        tWorkOrderService.lambdaUpdate()
                .eq(TWorkOrder::getId, idReqDto.getId())
                .set(TWorkOrder::getStatus, CommonConstant.STATUS_OK_INT)
                .set(TWorkOrder::getProcessOkDate, currentDate)
                .update();

        TWorkOrderHis tWorkOrderHis = new TWorkOrderHis();
        BeanUtils.copyProperties(workOrder, tWorkOrderHis);
        tWorkOrderHis.setId(null);
        tWorkOrderHis.setCreateTime(null);
        tWorkOrderHis.setCreateBy(null);
        tWorkOrderHis.setStatus(CommonConstant.STATUS_OK_INT);
        tWorkOrderHis.setProcessOkDate(currentDate);
        workOrderHisService.save(tWorkOrderHis);
        return Result.OK("结单成功!");
    }

    /**
     *  委派工单
     *
     * @param idReqDto
     * @return
     */
    @AutoLog(value = "工单表-委派工单")
    @Operation(summary="工单表-委派工单")
    //@RequiresPermissions("aa:t_work_order:edit")
    @RequestMapping(value = "/transfer", method = {RequestMethod.POST})
    public Result<String> transfer(@RequestBody WorkOrderTransferReqDto idReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (sysUser == null) {
            throw new JeecgBootBizTipException("找不到用户信息!");
        }

        TWorkOrder workOrder = tWorkOrderService.getById(idReqDto.getId());
        if (workOrder == null) {
            throw new JeecgBootBizTipException("找不到工单！");
        }

        if (!workOrder.getCompanyId().equals(sysUser.getCompanyId())) {
            throw new JeecgBootBizTipException("非对应服务网点工程师，无法处理！");
        }

        if (!workOrder.getStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            throw new JeecgBootBizTipException("只有处理中工单，才能申请委派处理！");
        }

        if (workOrder.getCompanyId().equals(0L)) {
            throw new JeecgBootBizTipException("企业为顶级，无法进行委派处理！");
        }

        TWorkOrderHis tWorkOrderHis = new TWorkOrderHis();
        BeanUtils.copyProperties(workOrder, tWorkOrderHis);
        tWorkOrderHis.setId(null);
        tWorkOrderHis.setCreateTime(null);
        tWorkOrderHis.setCreateBy(null);
        tWorkOrderHis.setWorkOrderId(workOrder.getId());
        tWorkOrderHis.setRemark(idReqDto.getRemark());

        if (idReqDto.getType().equals(CommonConstant.WORK_ORDER_TYPE_CANCEL)){
            tWorkOrderHis.setStatus(CommonConstant.WORK_STATUS_CANCEL);
            tWorkOrderService.lambdaUpdate()
                    .eq(TWorkOrder::getId, idReqDto.getId())
                    .set(TWorkOrder::getHandlerUser, null)
                    .set(TWorkOrder::getHandlerUserId, null)
                    .set(TWorkOrder::getHandlerUserPhone, null)
                    .set(TWorkOrder::getStatus, CommonConstant.STATUS_DISABLE_INT)
                    .set(TWorkOrder::getTransferUser, workOrder.getHandlerUser())
                    .set(TWorkOrder::getTransferUserId, workOrder.getHandlerUserId())
                    .set(TWorkOrder::getTransferRemark, idReqDto.getRemark())
                    .set(TWorkOrder::getCountdownTime,new Date())
                    .update();
        } else {
            tWorkOrderHis.setStatus(CommonConstant.WORK_STATUS_UPWARD);
            // 找到上级网点信息
            TDeviceTrace deviceTrace = deviceTraceService.lambdaQuery()
                    .eq(TDeviceTrace::getCompanyId, workOrder.getCompanyId())
                    .eq(TDeviceTrace::getDeviceId, workOrder.getDeviceId())
                    .last("limit 1")
                    .one();

            if (deviceTrace == null) {
                throw new JeecgBootBizTipException("找不到对应的网点处理！");
            }

            SysUser queryUser = new SysUser();
            queryUser.setCompanyId(deviceTrace.getParentCompanyId());
            queryUser.setPost(CommonConstant.POST_ENGINEER);
            queryUser.setWorkOrderStatus(CommonConstant.STATUS_ENABLE_INT);

            SysUser companySysUser = sysUserService.queryPosUser(queryUser);

            if (companySysUser == null) {
                throw new JeecgBootBizTipException("无法找到上级网点工程师，请联系销售！");
            }

            tWorkOrderService.lambdaUpdate()
                    .eq(TWorkOrder::getId, idReqDto.getId())
//                .set(TWorkOrder::getHandlerUserId, companySysUser.getId())
//                .set(TWorkOrder::getHandlerUser, companySysUser.getRealname())
//                .set(TWorkOrder::getHandlerUserPhone, companySysUser.getPhone())
                    .set(TWorkOrder::getStatus, CommonConstant.STATUS_DISABLE_INT)
                    .set(TWorkOrder::getTransferUser, workOrder.getHandlerUser())
                    .set(TWorkOrder::getTransferUserId, workOrder.getHandlerUserId())
                    .set(TWorkOrder::getTransferRemark, idReqDto.getRemark())
                    .set(TWorkOrder::getCompanyId, deviceTrace.getParentCompanyId())
                    .set(TWorkOrder::getTransferCompanyId, workOrder.getCompanyId())
                    .set(TWorkOrder::getCountdownTime,new Date())
                    .update();
        }
        workOrderHisService.save(tWorkOrderHis);
        return Result.OK("委派成功!");
    }

	/**
	 *  编辑
	 *
	 * @param tWorkOrder
	 * @return
	 */
	@AutoLog(value = "工单表-编辑")
	@Operation(summary="工单表-编辑")
	//@RequiresPermissions("aa:t_work_order:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody TWorkOrder tWorkOrder) {
		tWorkOrderService.updateById(tWorkOrder);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "工单表-通过id删除")
	@Operation(summary="工单表-通过id删除")
	//@RequiresPermissions("aa:t_work_order:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		tWorkOrderService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "工单表-批量删除")
	@Operation(summary="工单表-批量删除")
	//@RequiresPermissions("aa:t_work_order:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tWorkOrderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "工单表-通过id查询")
	@Operation(summary="工单表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<TWorkOrder> queryById(@RequestParam(name="id",required=true) String id) {
		TWorkOrder tWorkOrder = tWorkOrderService.getById(id);
		if(tWorkOrder==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(tWorkOrder);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tWorkOrder
    */
    //@RequiresPermissions("aa:t_work_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TWorkOrder tWorkOrder) {
        return super.exportXls(request, tWorkOrder, TWorkOrder.class, "工单表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("aa:t_work_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TWorkOrder.class);
    }

}
