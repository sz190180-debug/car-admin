package org.jeecg.modules.quartz.job;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TVpnRemote;
import org.jeecg.modules.system.service.ITVpnRemoteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DeviceVpnCertEndTask {

    @Resource
    private ITVpnRemoteService itVpnRemoteService;

    // 每1分钟检查一次证书失效，然后进行注销证书
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.MINUTES)
    public void vpnCertEndTime() {
        //
        boolean count = itVpnRemoteService.lambdaUpdate()
                .eq(TVpnRemote::getVpnCertStatus, CommonConstant.STATUS_ENABLE_INT)
                .le(TVpnRemote::getVpnCertEndTime, new Date())
                .set(TVpnRemote::getVpnCertStatus, CommonConstant.STATUS_EXPIRE_INT)
                .update();
        log.info("注销失效VPN数量为：{}", count);
    }

}
