package org.jeecg.modules.quartz.job;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.entity.TDeviceTrace;
import org.jeecg.modules.system.entity.TWorkOrder;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.system.service.ITDeviceTraceService;
import org.jeecg.modules.system.service.ITWorkOrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class WorkOrderAutoTransferTask {

    @Resource
    private ITWorkOrderService tWorkOrderService;

    @Resource
    private ITDeviceTraceService deviceTraceService;

    @Resource
    private ISysUserService sysUserService;

    // 每1分钟检查是否有超时的工单
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void vpnCertEndTime() {
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);

        List<TWorkOrder> tWorkOrderList = tWorkOrderService.lambdaQuery()
                .eq(TWorkOrder::getStatus, CommonConstant.STATUS_DISABLE_INT)
                .ne(TWorkOrder::getCompanyId, 0)
                .lt(TWorkOrder::getCountdownTime, thirtyMinutesAgo)
                .list();

        for (TWorkOrder workOrder : tWorkOrderList) {
                // 找到上级网点信息
                TDeviceTrace deviceTrace = deviceTraceService.lambdaQuery()
                        .eq(TDeviceTrace::getCompanyId, workOrder.getCompanyId())
                        .eq(TDeviceTrace::getDeviceId, workOrder.getDeviceId())
                        .last("limit 1")
                        .one();

                if (deviceTrace == null) {
                    continue;
                }

                SysUser queryUser = new SysUser();
                queryUser.setCompanyId(deviceTrace.getParentCompanyId());
                queryUser.setPost(CommonConstant.POST_ENGINEER);
                queryUser.setWorkOrderStatus(CommonConstant.STATUS_ENABLE_INT);

                SysUser companySysUser = sysUserService.queryPosUser(queryUser);

                if (companySysUser == null) {
                    continue;
                }

                tWorkOrderService.lambdaUpdate()
                        .eq(TWorkOrder::getId, workOrder.getId())
                        .set(TWorkOrder::getTransferRemark, "超时自动向上委派")
                        .set(TWorkOrder::getCompanyId, deviceTrace.getParentCompanyId())
                        .set(TWorkOrder::getTransferCompanyId, workOrder.getCompanyId())
                        .set(TWorkOrder::getCountdownTime, new Date())
                        .update();
        }
    }

}
