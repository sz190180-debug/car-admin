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
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.enums.ReturnStatusEnum;
import org.jeecg.common.constant.enums.UserTypeEnum;
import org.jeecg.common.exception.JeecgBootBizTipException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.modules.quartz.job.DeviceGpsJob;
import org.jeecg.modules.system.dto.req.*;
import org.jeecg.modules.system.entity.*;
import org.jeecg.modules.system.service.*;
import org.jeecg.modules.system.service.impl.DeviceHeartbeatService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @Description: 设备表
 * @Author: jeecg-boot
 * @Date: 2025-10-15
 * @Version: V1.0
 */
@Tag(name = "设备表")
@RestController
@RequestMapping("/tDevice")
@Slf4j
public class TDeviceController extends JeecgController<TDevice, ITDeviceService> {
    @Autowired
    private ITDeviceService tDeviceService;

    @Autowired
    private ITDeviceTraceService traceService;

    @Autowired
    private ITDeviceClientService clientService;

    @Autowired
    private ITCompanyService companyService;

    @Autowired
    private ITVpnIpService vpnIpService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private DeviceHeartbeatService deviceHeartbeatService;

    @Autowired
    private DeviceGpsJob deviceGpsJob;

    @Autowired
    private ITDeviceModelService deviceModelService;

    @Autowired
    private ITDeviceTypeService deviceTypeService;

    @IgnoreAuth
    @Operation(summary = "设备表-刷新定位")
    @GetMapping(value = "/flushGps")
    public Result<String> flushGps() {
        deviceGpsJob.asyncCheckStatusConsistency();
        return Result.ok("刷新中！");
    }

    /**
     * 下载证书
     *
     * @param seq
     * @return
     */
    @IgnoreAuth
    @Operation(summary = "设备表-下载证书")
    @GetMapping(value = "/vpnCert")
    public void getVpnCert(@RequestParam("seq") String seq, HttpServletResponse response) {
        TDevice tDevice = tDeviceService.lambdaQuery()
                .eq(TDevice::getSeq, seq)
                .last("limit 1")
                .one();

        if (tDevice == null) {
            throw new JeecgBootBizTipException("找不到设备！");
        }

        if (tDevice.getVpnEnable().equals(CommonConstant.STATUS_DISABLE_INT)) {
            throw new JeecgBootBizTipException("设备暂未生成证书，请耐心等待！");
        }

        try {

            String fileName = tDevice.getMac().replaceAll(":", "").toUpperCase() + "-bundle.tar.gz";
            Path filePath = Paths.get(String.format("%s/%s", CommonConstant.VPN_DIR, fileName));
            File file = filePath.toFile();

            // 检查文件是否存在
            if (!file.exists()) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return;
            }

            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + fileName + "\"");
            response.setContentLength((int) file.length());

            // 文件流拷贝
            Files.copy(filePath, response.getOutputStream());
            response.getOutputStream().flush();

        } catch (IOException e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            e.printStackTrace();
        }
    }

    /**
     * 分页列表查询
     *
     * @param seq
     * @return
     */
    @IgnoreAuth
    @Operation(summary = "设备表-发送心跳")
    @GetMapping(value = "/heartbeat")
    public Result<Void> heartbeat(@RequestParam("seq") String seq) {
        deviceHeartbeatService.handleHeartbeat(seq);
        return Result.OK();
    }

    /**
     * 分页列表查询
     *
     * @param tDevice
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "设备表-分页列表查询")
    @Operation(summary = "设备表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<TDevice>> queryPageList(TDevice tDevice,
                                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                HttpServletRequest req) {


        QueryWrapper<TDevice> queryWrapper = QueryGenerator.initQueryWrapper(tDevice, req.getParameterMap());
        Page<TDevice> page = new Page<TDevice>(pageNo, pageSize);
        IPage<TDevice> pageList = tDeviceService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 通过脚本注册到平台上的
     * 权限放开
     *
     * @param deviceAddReqDto
     * @return
     */
    @AutoLog(value = "设备表-添加")
    @Operation(summary = "设备表-添加")
    @PostMapping(value = "/add")
    @IgnoreAuth
    @Transactional(rollbackFor = Exception.class)
    public Result<TDevice> add(@RequestBody DeviceAddReqDto deviceAddReqDto) {

        // 通过MAC地址 确定设备是否重复添加
        LambdaQueryWrapper<TDevice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TDevice::getMac, deviceAddReqDto.getMac());
        TDevice device = tDeviceService.lambdaQuery()
                .eq(TDevice::getMac, deviceAddReqDto.getMac())
                .last("limit 1")
                .one();
        if (device != null) {
            return Result.ok(device);
        }

        TDevice tDevice = new TDevice();
        BeanUtils.copyProperties(deviceAddReqDto, tDevice);

        // 序列号生成
        long seq = redisUtil.incr(CommonConstant.REDIS_DEVICE_SEQ, 1);
        LocalDate localDate = LocalDate.now();
        String seqStr = String.format("%s%s%s%s%03d",
                deviceAddReqDto.getSeqPrefix(),
                Integer.parseInt(localDate.format(DateTimeFormatter.ofPattern("yy"))) + 8,
                localDate.getMonthValue() + 8,
                localDate.getDayOfMonth() + 8,
                seq);
        tDevice.setSeq(seqStr);

        // 分配id
        for (int i = 0; i < 10; i++) {
            if (StringUtils.isNotEmpty(tDevice.getIp())) {
                break;
            }
            LambdaQueryWrapper<TVpnIp> vpnIpLambdaQueryWrapper = new LambdaQueryWrapper<>();
            vpnIpLambdaQueryWrapper.eq(TVpnIp::getEnableStatus, CommonConstant.STATUS_DISABLE_INT);
            vpnIpLambdaQueryWrapper.last("limit 50");
            List<TVpnIp> ips = vpnIpService.list(vpnIpLambdaQueryWrapper);
            for (TVpnIp ip : ips) {
                if (redisUtil.hasKey(CommonConstant.REDIS_VPN_IP + ip.getIp())) {
                    continue;
                }
                redisUtil.set(CommonConstant.REDIS_VPN_IP + ip.getIp(), CommonConstant.STATUS_ENABLE_INT);

                ip.setEnableStatus(CommonConstant.STATUS_ENABLE_INT);
                vpnIpService.updateById(ip);

                tDevice.setIp(ip.getIp());
                tDevice.setIpGateway(ip.getIpGateway());
                break;
            }
        }

        tDeviceService.save(tDevice);

        try {
            log.info("开始执行脚本生成：{}", tDevice.getIp());
            // 执行命令
            Process process = Runtime.getRuntime()
                    .exec(String.format("%s %s %s %s", "/bin/bash /home/hx-server/car/sh/create_device.sh",
                            tDevice.getMac().replaceAll(":", "").toUpperCase(),
                            tDevice.getIp(),
                            tDevice.getIpGateway()
                    ));

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                // 正常退出，则更新设备为vpn已启用
                tDeviceService.lambdaUpdate().eq(TDevice::getId, tDevice.getId())
                        .set(TDevice::getVpnEnable, CommonConstant.STATUS_ENABLE_INT)
                        .update();
            }

        } catch (Exception e) {
            log.error("生成vpn 设备证书失败", e);
        }

        return Result.OK(tDevice);
    }

    /**
     * 更新rcs id
     *
     * @param deviceShellUpdateReqDto
     * @return
     */
    @AutoLog(value = "设备表-更新rcs")
    @Operation(summary = "设备表-更新rcs")
    @IgnoreAuth
    @RequestMapping(value = "/shell/update", method = {RequestMethod.POST})
    public Result<String> shellUpdate(@RequestBody DeviceShellUpdateReqDto deviceShellUpdateReqDto) {
        if (!deviceShellUpdateReqDto.getPassword().equals("YnGf5$guH8*7^19dj^jd*")){
            throw new JeecgBootBizTipException("系统错误!");
        }

        TDevice device = tDeviceService.lambdaQuery()
                .eq(TDevice::getSeq, deviceShellUpdateReqDto.getSeq())
                .last("limit 1")
                .one();
        if (device == null) {
            throw new JeecgBootBizTipException("设备不存在，无法更新！");
        }

        TDevice tDevice = new TDevice();
        tDevice.setId(device.getId());
        tDevice.setRcs(deviceShellUpdateReqDto.getRcs());
        tDevice.setUuid(deviceShellUpdateReqDto.getUuid());
        tDevice.setSimIccid(deviceShellUpdateReqDto.getSimIccid());

        tDeviceService.updateById(tDevice);
        return Result.OK("更新成功!");
    }

    /**
     * 启用设备
     *
     * @param deviceEnableReqDto
     * @return
     */
    @AutoLog(value = "设备表-启用设备")
    @Operation(summary = "设备表-启用设备")
    @RequestMapping(value = "/enable", method = {RequestMethod.POST})
    public Result<String> enable(@RequestBody DeviceEnableReqDto deviceEnableReqDto) {
        TDevice device = tDeviceService.getById(deviceEnableReqDto.getId());
        if (device == null) {
            throw new JeecgBootBizTipException("设备不存在，无法启用！");
        }

        if (device.getEnableStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            throw new JeecgBootBizTipException("设备已启用，请勿重复操作！");
        }

        TDeviceType deviceType = deviceTypeService.getById(deviceEnableReqDto.getDeviceTypeId());
        if (deviceType == null) {
            throw new JeecgBootBizTipException("产品不存在，无法启用！");
        }

        TDeviceModel deviceModel = deviceModelService.getById(deviceEnableReqDto.getDeviceModelId());
        if (deviceModel == null) {
            throw new JeecgBootBizTipException("设备车型不存在，无法启用！");
        }

        TDevice tDevice = new TDevice();
        tDevice.setId(deviceEnableReqDto.getId());
        tDevice.setDeviceTypeId(deviceType.getId());
        tDevice.setDeviceType(deviceType.getType());
        tDevice.setDeviceModelId(deviceModel.getId());
        tDevice.setDeviceModel(deviceModel.getModel());
        tDevice.setDeviceModelName(deviceModel.getCarName());
        tDevice.setEnableStatus(CommonConstant.STATUS_ENABLE_INT);

        tDeviceService.updateById(tDevice);
        return Result.OK("启用成功!");
    }

    /**
     * 设备表-出库-企业
     *
     * @param deviceIdReqDto
     * @return
     */
    @AutoLog(value = "设备表-出库")
    @Operation(summary = "设备表-出库")
    @RequestMapping(value = "/sold", method = {RequestMethod.POST})
    public Result<String> sold(@RequestBody DeviceIdReqDto deviceIdReqDto) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("获取用户信息失败!");
        }

        TDevice device = tDeviceService.getById(deviceIdReqDto.getId());
        if (device == null) {
            throw new JeecgBootBizTipException("设备不存在，无法启用！");
        }

        if (device.getEnableStatus().equals(CommonConstant.STATUS_DISABLE_INT)) {
            throw new JeecgBootBizTipException("设备未启用，无法出库！");
        }

        LambdaQueryWrapper<TDeviceTrace> tDeviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>(TDeviceTrace.class)
                .eq(TDeviceTrace::getCompanyId, sysUser.getCompanyId())
                .eq(TDeviceTrace::getDeviceId, device.getId());
        TDeviceTrace tDeviceTraceOld = traceService.getOne(tDeviceTraceLambdaQueryWrapper);

        if (sysUser.getUserType().equals(UserTypeEnum.SUPER_ADMIN.getLevel()) || sysUser.getUserType().equals(UserTypeEnum.COMPANY.getLevel())) {
            if (device.getSoldStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
                throw new JeecgBootBizTipException("设备已出库，请勿重复操作！");
            }

            if (tDeviceTraceOld != null) {
                throw new JeecgBootBizTipException("设备已出库，请勿重复操作！");
            }

            // 更新为已售出
            TDevice tDevice = new TDevice();
            tDevice.setId(deviceIdReqDto.getId());
            tDevice.setSoldStatus(CommonConstant.STATUS_ENABLE_INT);

            tDeviceService.updateById(tDevice);

            // 新增一条售出记录
            TDeviceTrace tDeviceTrace = new TDeviceTrace();
            tDeviceTrace.setDeviceId(device.getId());
            tDeviceTrace.setCompanyId(0L);
            tDeviceTrace.setOutTime(new Date());
            tDeviceTrace.setParentCompanyId(0L);
            tDeviceTrace.setCompanyName(CommonConstant.COMPANY_NAME);
            tDeviceTrace.setParentCompanyName(CommonConstant.COMPANY_NAME);

            traceService.save(tDeviceTrace);
        } else if (sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {

            if (tDeviceTraceOld == null) {
                throw new JeecgBootBizTipException("未找到设备，无法出库！");
            }

            if (!tDeviceTraceOld.getReturnStatus().equals(ReturnStatusEnum.NO_RETURN.getLevel())) {
                throw new JeecgBootBizTipException("需要先处理设备的售后申请！");
            }

            if (!tDeviceTraceOld.getReturnStatusParent().equals(ReturnStatusEnum.NO_RETURN.getLevel())) {
                throw new JeecgBootBizTipException("已申请退货，无法出库！");
            }

            if (tDeviceTraceOld.getOutStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
                throw new JeecgBootBizTipException("设备已出库，请勿重新出库！");
            }



            // 设置出库时间
            tDeviceTraceOld.setOutTime(new Date());
            tDeviceTraceOld.setOutStatus(CommonConstant.STATUS_ENABLE_INT);
            traceService.updateById(tDeviceTraceOld);

        }

        return Result.OK("出库成功!");
    }

    /**
     * 设备表-出库-企业
     *
     * @param deviceSeqReqDto
     * @return
     */
    @AutoLog(value = "设备表-入库-服务商")
    @Operation(summary = "设备表-入库-服务商")
    @RequestMapping(value = "/in/store", method = {RequestMethod.POST})
    public Result<String> inDevice(@RequestBody DeviceSeqReqDto deviceSeqReqDto) {
        // 找到自己的上级网点
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("获取用户信息失败!");
        }

        if (!sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            throw new JeecgBootBizTipException("只有服务网点才能入库!");
        }


        // 找到自己的企业
        TCompany company = companyService.getById(sysUser.getCompanyId());
        if (company.getParentId() == null) {
            throw new JeecgBootBizTipException("找不到上级网点！");
        }

        if (company.getStatus().equals(CommonConstant.REVIEW_NO)) {
            throw new JeecgBootBizTipException("请联系管理员，审核通过后才可以入库！");
        }

        LambdaQueryWrapper<TDevice> deviceLambdaQueryWrapper = new LambdaQueryWrapper<>(TDevice.class).eq(TDevice::getSeq, deviceSeqReqDto.getSeq());
        TDevice device = tDeviceService.getOne(deviceLambdaQueryWrapper);

        if (device == null) {
            throw new JeecgBootBizTipException("设备不存在，无法入库！");
        }

        if (device.getEnableStatus().equals(CommonConstant.STATUS_DISABLE_INT)) {
            throw new JeecgBootBizTipException("设备未启用，无法入库！");
        }

        if (!device.getSoldStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            throw new JeecgBootBizTipException("设备未出库，无法入库！");
        }

        LambdaQueryWrapper<TDeviceTrace> tDeviceTraceLambdaQueryWrapper = new LambdaQueryWrapper<>(TDeviceTrace.class)
                .eq(TDeviceTrace::getCompanyId, company.getParentId())
                .eq(TDeviceTrace::getDeviceId, device.getId());
        TDeviceTrace tDeviceTraceParent = traceService.getOne(tDeviceTraceLambdaQueryWrapper);

        if (tDeviceTraceParent == null) {
            throw new JeecgBootBizTipException("没有找到上级出库记录，无法入库！");
        }

        if (tDeviceTraceParent.getOutTime() == null) {
            throw new JeecgBootBizTipException("上级未出库，无法入库！");
        }

        TDeviceTrace tDeviceTraceDb = traceService.lambdaQuery()
                .eq(TDeviceTrace::getDeviceId, device.getId())
                .orderByDesc(TDeviceTrace::getCreateTime)
                .last("limit 1")
                .one();

        if (tDeviceTraceDb == null) {
            throw new JeecgBootBizTipException("找不到设备！");
        }

        if (!tDeviceTraceDb.getCompanyId().equals(tDeviceTraceParent.getCompanyId())) {
            throw new JeecgBootBizTipException("无法重复入库！");
        }

        if (tDeviceTraceDb.getCompanyId().equals(sysUser.getCompanyId())) {
            throw new JeecgBootBizTipException("已入库，无法重复入库！");
        }

        TCompany companyParent = companyService.getById(company.getParentId());

        // 新增一条售出记录
        TDeviceTrace tDeviceTrace = new TDeviceTrace();
        tDeviceTrace.setDeviceId(device.getId());
        tDeviceTrace.setCompanyId(sysUser.getCompanyId());
        tDeviceTrace.setInTime(new Date());
        tDeviceTrace.setParentCompanyId(company.getParentId());
        tDeviceTrace.setCompanyName(company.getCompanyName());
        tDeviceTrace.setParentCompanyName(companyParent.getCompanyName());

        traceService.save(tDeviceTrace);

        return Result.OK("服务网点-入库成功!");
    }

    /**
     * 设备表-激活-企业用户
     *
     * @param deviceSeqReqDto
     * @return
     */
    @Operation(summary = "设备表-激活-企业用户")
    @RequestMapping(value = "/active", method = {RequestMethod.POST})
    public Result<String> activeDevice(@RequestBody DeviceSeqReqDto deviceSeqReqDto) {
        // 找到自己的上级网点
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("获取用户信息失败!");
        }

        if (!sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("只有客户才能激活设备!");
        }

        // 找到自己的企业
        TCompany company = companyService.getById(sysUser.getCompanyId());

        if (company.getStatus().equals(CommonConstant.REVIEW_NO)) {
            throw new JeecgBootBizTipException("请联系管理员，审核通过后才可以激活！");
        }

        LambdaQueryWrapper<TDevice> deviceLambdaQueryWrapper = new LambdaQueryWrapper<>(TDevice.class);
        deviceLambdaQueryWrapper.eq(TDevice::getSeq, deviceSeqReqDto.getSeq());
        TDevice device = tDeviceService.getOne(deviceLambdaQueryWrapper);

        if (device == null) {
            throw new JeecgBootBizTipException("设备不存在，无法激活！");
        }

        if (device.getEnableStatus().equals(CommonConstant.STATUS_DISABLE_INT)) {
            throw new JeecgBootBizTipException("设备未启用，无法激活！");
        }

        if (!device.getSoldStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
            throw new JeecgBootBizTipException("设备未出库，deviceId！");
        }
        TDeviceTrace tDeviceTraceParent = traceService.lambdaQuery()
                .eq(TDeviceTrace::getDeviceId, device.getId())
                .orderByDesc(TDeviceTrace::getId)
                .last("limit 1")
                .one();

        if (tDeviceTraceParent == null) {
            throw new JeecgBootBizTipException("没有找到上级出库记录，无法激活！");
        }

        if (tDeviceTraceParent.getOutTime() == null) {
            throw new JeecgBootBizTipException("上级未出库，无法激活！");
        }

        TDevice tDevice = new TDevice();
        tDevice.setId(device.getId());
        tDevice.setActiveStatus(CommonConstant.STATUS_ENABLE_INT);

        Date activeTime = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(activeTime);
        // 增加一年
        calendar.add(Calendar.YEAR, 1);
        Date nextYearDate = calendar.getTime();

        tDevice.setActiveTime(activeTime);
        tDevice.setActiveEndTime(nextYearDate);
        tDeviceService.updateById(tDevice);

        // 新增一条售出记录
        TDeviceClient tDeviceClient = new TDeviceClient();
        tDeviceClient.setDeviceId(device.getId());
        tDeviceClient.setUserId(sysUser.getId());
        tDeviceClient.setCompanyId(tDeviceTraceParent.getCompanyId());
        tDeviceClient.setEnterpriseCompanyId(sysUser.getCompanyId());

        clientService.save(tDeviceClient);

        return Result.OK("服务网点-入库成功!");
    }

    /**
     * 编辑
     *
     * @param tDevice
     * @return
     */
    @AutoLog(value = "设备表-编辑")
    @Operation(summary = "设备表-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.POST})
    public Result<String> edit(@RequestBody TDevice tDevice) {
        if (tDevice.getDeviceTypeId() != null) {
            TDeviceType deviceType = deviceTypeService.getById(tDevice.getDeviceTypeId());
            if (deviceType == null) {
                throw new JeecgBootBizTipException("产品不存在，无法修改！");
            }
            tDevice.setDeviceType(deviceType.getType());
        }

        if (tDevice.getDeviceModelId() != null) {
            TDeviceModel deviceModel = deviceModelService.getById(tDevice.getDeviceModelId());
            if (deviceModel == null) {
                throw new JeecgBootBizTipException("设备车型不存在，无法修改！");
            }
            tDevice.setDeviceModel(deviceModel.getModel());
            tDevice.setDeviceModelName(deviceModel.getCarName());
        }


        tDeviceService.updateById(tDevice);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "设备表-通过id删除")
    @Operation(summary = "设备表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        tDeviceService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "设备表-批量删除")
    @Operation(summary = "设备表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.tDeviceService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "设备表-通过id查询")
    @Operation(summary = "设备表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<TDevice> queryById(@RequestParam(name = "id", required = true) String id) {
        TDevice tDevice = tDeviceService.getById(id);
        if (tDevice == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(tDevice);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param tDevice
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TDevice tDevice) {
        return super.exportXls(request, tDevice, TDevice.class, "设备表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TDevice.class);
    }

}
