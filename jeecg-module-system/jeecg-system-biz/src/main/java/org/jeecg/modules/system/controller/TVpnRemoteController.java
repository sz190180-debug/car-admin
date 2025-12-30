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
import org.jeecg.modules.system.dto.req.IdReqDto;
import org.jeecg.modules.system.dto.req.VpnRemoteReqDto;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.entity.TVpnRemote;
import org.jeecg.modules.system.entity.TWorkOrder;
import org.jeecg.modules.system.service.ITDeviceService;
import org.jeecg.modules.system.service.ITVpnRemoteService;
import org.jeecg.modules.system.service.ITWorkOrderService;
import org.jeecg.modules.system.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

/**
 * @Description: vpn远程协助
 * @Author: jeecg-boot
 * @Date: 2025-11-09
 * @Version: V1.0
 */
@Tag(name = "vpn远程协助")
@RestController
@RequestMapping("/tVpnRemote")
@Slf4j
public class TVpnRemoteController extends JeecgController<TVpnRemote, ITVpnRemoteService> {
    @Autowired
    private ITVpnRemoteService tVpnRemoteService;

    @Autowired
    private ITWorkOrderService tWorkOrderService;

    @Autowired
    private ITDeviceService itDeviceService;

    @Autowired
    private ITWorkOrderService itWorkOrderService;

    /**
     * 分页列表查询
     *
     * @param tVpnRemote
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "vpn远程协助-分页列表查询")
    @Operation(summary = "vpn远程协助-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<TVpnRemote>> queryPageList(TVpnRemote tVpnRemote,
                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                   HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        QueryWrapper<TVpnRemote> queryWrapper = QueryGenerator.initQueryWrapper(tVpnRemote, req.getParameterMap());

        if (sysUser.getUserType().equals(UserTypeEnum.USER.getLevel())) {
            throw new JeecgBootBizTipException("客户不允许调用该接口");
        } else if (sysUser.getUserType().equals(UserTypeEnum.AGENT_COMPANY.getLevel())) {
            queryWrapper.eq("company_id", sysUser.getCompanyId());
        }

        Page<TVpnRemote> page = new Page<TVpnRemote>(pageNo, pageSize);
        IPage<TVpnRemote> pageList = tVpnRemoteService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 申请远程协助
     *
     * @param vpnRemoteReqDto
     * @return
     */
    @AutoLog(value = "申请远程协助")
    @Operation(summary = "申请远程协助")
    //@RequiresPermissions("aa:t_vpn_remote:add")
    @PostMapping(value = "/apply")
    public Result<String> apply(@RequestBody VpnRemoteReqDto vpnRemoteReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        TWorkOrder tWorkOrder = tWorkOrderService.getById(vpnRemoteReqDto.getId());
        if (tWorkOrder == null) {
            throw new JeecgBootBizTipException("工单不存在，无法申请协助！");
        }

        Long count = tVpnRemoteService
                .lambdaQuery()
                .eq(TVpnRemote::getWorkOrderId, tWorkOrder.getId())
                .eq(TVpnRemote::getStatus, CommonConstant.STATUS_NO_REVIEW)
                .count();

        if (count > 0) {
            throw new JeecgBootBizTipException("当前工单存在待处理的远程协助申请，请勿重新申请！");
        }

        TDevice tDevice = itDeviceService.getById(tWorkOrder.getDeviceId());

        if (tDevice == null) {
            throw new JeecgBootBizTipException("未找到设备，申请失败！");
        }

        TVpnRemote tVpnRemote = new TVpnRemote();
        tVpnRemote.setCompanyId(sysUser.getCompanyId());
        tVpnRemote.setDeviceId(tDevice.getId());
        tVpnRemote.setVpnIp(tDevice.getIp());
        tVpnRemote.setMac(tDevice.getMac());
        tVpnRemote.setWorkOrderId(tWorkOrder.getId());
        tVpnRemote.setRemark(vpnRemoteReqDto.getRemark());

        tVpnRemoteService.save(tVpnRemote);

        return Result.OK("申请成功！");
    }

    /**
     * 申请远程协助
     *
     * @param vpnRemoteReqDto
     * @return
     */
    @AutoLog(value = "授权远程协助")
    @Operation(summary = "授权远程协助")
    //@RequiresPermissions("aa:t_vpn_remote:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody VpnRemoteReqDto vpnRemoteReqDto) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            throw new JeecgBootBizTipException("用户不存在！");
        }

        TDevice tDevice = itDeviceService.getById(vpnRemoteReqDto.getId());

        if (tDevice == null) {
            throw new JeecgBootBizTipException("未找到设备，申请失败！");
        }

        TVpnRemote tVpnRemote = new TVpnRemote();
        tVpnRemote.setCompanyId(sysUser.getCompanyId());
        tVpnRemote.setDeviceId(tDevice.getId());
        tVpnRemote.setVpnIp(tDevice.getIp());
        tVpnRemote.setMac(tDevice.getMac());
        tVpnRemote.setRemark(vpnRemoteReqDto.getRemark());
        tVpnRemoteService.save(tVpnRemote);

        // 执行命令
        try {
            Process process = Runtime.getRuntime()
                    .exec(String.format("%s VPN_REMOTE_NUM_%s %s", "/bin/bash /home/hx-server/car/sh/create_win.sh",
                            tVpnRemote.getId(),
                            tDevice.getIp()
                    ));

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                Date vpnCertEndTime = DateUtils.add(new Date(), 16, ChronoUnit.HOURS);
                tVpnRemoteService.lambdaUpdate()
                        .eq(TVpnRemote::getId, tVpnRemote.getId())
                        .set(TVpnRemote::getStatus, CommonConstant.STATUS_REVIEW_AGREED)
                        .set(TVpnRemote::getVpnCertStatus, CommonConstant.STATUS_ENABLE_INT)
                        .set(TVpnRemote::getVpnCertEndTime, vpnCertEndTime)
                        .update();
                return Result.OK("证书生成成功！");
            }
        } catch (Exception e) {
            log.error("动态IP - 生成vpn 设备证书失败", e);
        }

        throw new JeecgBootBizTipException("证书申请失败！");
    }

    /**
     * 下载证书
     *
     * @param idReqDto
     * @return
     */
    @AutoLog(value = "下载证书")
    @Operation(summary = "下载证书")
    //@RequiresPermissions("aa:t_vpn_remote:add")
    @PostMapping(value = "/download")
    public void download(@RequestBody IdReqDto idReqDto, HttpServletResponse response) {
        Path filePath = null;
        File file = null;
        String fileName = "";
        if (Objects.equals(idReqDto.getType(), CommonConstant.VPN_CERT_TYPE_WORK)) {
            TWorkOrder tWorkOrder = tWorkOrderService.getById(idReqDto.getId());

            if (tWorkOrder == null) {
                throw new JeecgBootBizTipException("没找到对应的工单，下载失败！");
            }

            if (!tWorkOrder.getVpnCertStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
                throw new JeecgBootBizTipException("证书未生成成功，下载失败，请稍后再试！");
            }

            fileName = tWorkOrder.getId() + "-bundle.zip";
            filePath = Paths.get(String.format("%s/VPN_WORK_ORDER_NUM_%s", CommonConstant.VPN_DIR, fileName));
            file = filePath.toFile();
        } else {
            TVpnRemote tVpnRemote = tVpnRemoteService.getById(idReqDto.getId());

            if (tVpnRemote == null) {
                throw new JeecgBootBizTipException("没找到远程协助的申请，下载失败！");
            }

            if (!tVpnRemote.getStatus().equals(CommonConstant.STATUS_REVIEW_AGREED)) {
                throw new JeecgBootBizTipException("远程协助申请未通过，请稍后再试！");
            }

            if (!tVpnRemote.getVpnCertStatus().equals(CommonConstant.STATUS_ENABLE_INT)) {
                throw new JeecgBootBizTipException("证书未生成成功，下载失败，请稍后再试！");
            }

            fileName = tVpnRemote.getId() + "-bundle.zip";
            filePath = Paths.get(String.format("%s/VPN_REMOTE_NUM_%s", CommonConstant.VPN_DIR, fileName));
            file = filePath.toFile();
        }

        try {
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
     * 申请远程协助-同意
     *
     * @param idReqDto
     * @return
     */
    @AutoLog(value = "同意远程协助")
    @Operation(summary = "同意远程协助")
    //@RequiresPermissions("aa:t_vpn_remote:add")
    @PostMapping(value = "/agree")
    public Result<String> agree(@RequestBody IdReqDto idReqDto) {
        TVpnRemote tVpnRemote = tVpnRemoteService.getById(idReqDto.getId());

        if (tVpnRemote == null) {
            throw new JeecgBootBizTipException("没找到远程协助的申请，同意失败！");
        }

        if (!tVpnRemote.getStatus().equals(CommonConstant.STATUS_NO_REVIEW)) {
            throw new JeecgBootBizTipException("申请已处理，请勿重新处理！");
        }

        // 执行命令
        try {
            Process process = Runtime.getRuntime()
                    .exec(String.format("%s VPN_REMOTE_NUM_%s %s", "/bin/bash /home/hx-server/car/sh/create_win.sh",
                            tVpnRemote.getId(),
                            tVpnRemote.getVpnIp()
                    ));

            // 等待命令执行完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                Date vpnCertEndTime = DateUtils.add(new Date(), 16, ChronoUnit.HOURS);
                tVpnRemoteService.lambdaUpdate()
                        .eq(TVpnRemote::getId, tVpnRemote.getId())
                        .set(TVpnRemote::getStatus, CommonConstant.STATUS_REVIEW_AGREED)
                        .set(TVpnRemote::getVpnCertStatus, CommonConstant.STATUS_ENABLE_INT)
                        .set(TVpnRemote::getVpnCertEndTime, vpnCertEndTime)
                        .update();

                return Result.OK("证书生成成功！");
            }
        } catch (Exception e) {
            log.error("动态IP - 生成vpn 设备证书失败", e);
        }

        throw new JeecgBootBizTipException("证书申请失败！");
    }


    /**
     * 申请远程协助-拒绝
     *
     * @param vpnRemoteReqDto
     * @return
     */
    @AutoLog(value = "拒绝远程协助")
    @Operation(summary = "拒绝远程协助")
    //@RequiresPermissions("aa:t_vpn_remote:add")
    @PostMapping(value = "/refuse")
    public Result<String> refuse(@RequestBody VpnRemoteReqDto vpnRemoteReqDto) {
        TVpnRemote tVpnRemote = tVpnRemoteService.getById(vpnRemoteReqDto.getId());

        if (tVpnRemote == null) {
            throw new JeecgBootBizTipException("没找到远程协助的申请，拒绝失败！");
        }

        if (!tVpnRemote.getStatus().equals(CommonConstant.STATUS_NO_REVIEW)) {
            throw new JeecgBootBizTipException("申请已处理，请勿重新处理！");
        }

        tVpnRemoteService.lambdaUpdate()
                .eq(TVpnRemote::getId, tVpnRemote.getId())
                .set(TVpnRemote::getStatus, CommonConstant.STATUS_REVIEW_REFUND)
                .set(TVpnRemote::getRefuseMsg, vpnRemoteReqDto.getRemark())
                .update();

        return Result.OK("拒绝成功！");
    }

    /**
     * 添加
     *
     * @param tVpnRemote
     * @return
     */
//    @AutoLog(value = "vpn远程协助-添加")
//    @Operation(summary = "vpn远程协助-添加")
//    //@RequiresPermissions("aa:t_vpn_remote:add")
//    @PostMapping(value = "/add")
//    public Result<String> add(@RequestBody TVpnRemote tVpnRemote) {
//        tVpnRemoteService.save(tVpnRemote);
//
//        return Result.OK("添加成功！");
//    }

    /**
     * 编辑
     *
     * @param tVpnRemote
     * @return
     */
    @AutoLog(value = "vpn远程协助-编辑")
    @Operation(summary = "vpn远程协助-编辑")
    //@RequiresPermissions("aa:t_vpn_remote:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody TVpnRemote tVpnRemote) {
        tVpnRemoteService.updateById(tVpnRemote);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "vpn远程协助-通过id删除")
    @Operation(summary = "vpn远程协助-通过id删除")
    //@RequiresPermissions("aa:t_vpn_remote:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        tVpnRemoteService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "vpn远程协助-批量删除")
    @Operation(summary = "vpn远程协助-批量删除")
    //@RequiresPermissions("aa:t_vpn_remote:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.tVpnRemoteService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "vpn远程协助-通过id查询")
    @Operation(summary = "vpn远程协助-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<TVpnRemote> queryById(@RequestParam(name = "id", required = true) String id) {
        TVpnRemote tVpnRemote = tVpnRemoteService.getById(id);
        if (tVpnRemote == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(tVpnRemote);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param tVpnRemote
     */
    //@RequiresPermissions("aa:t_vpn_remote:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TVpnRemote tVpnRemote) {
        return super.exportXls(request, tVpnRemote, TVpnRemote.class, "vpn远程协助");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("aa:t_vpn_remote:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TVpnRemote.class);
    }

}
