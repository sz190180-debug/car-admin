package org.jeecg.modules.quartz.job;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class DeviceVpnEnableTask {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ITDeviceService deviceService;

    // 每30分钟检查一次新设备是否需要生成vpn
    @Scheduled(fixedRate = 30, timeUnit = TimeUnit.MINUTES)
    public void checkStatusConsistency() {
        int offset = 0; // 初始偏移量
        while (true) {
            // 1. 查单批数据 offset, CommonConstant.BATCH_SIZE
            List<TDevice> batchDevices = deviceService.lambdaQuery()
                    .eq(TDevice::getVpnEnable, CommonConstant.STATUS_DISABLE_INT)
                    .isNotNull(TDevice::getMac)
                    .last(String.format("limit %s,%s", offset, CommonConstant.BATCH_SIZE))
                    .list();

            // 2. 终止条件：若当前批数据为空，说明已查完所有数据
            if (batchDevices.isEmpty()) {
                break;
            }

            // 3. 处理当前批数据（根据业务需求实现，示例：打印iccid）
            processBatchData(batchDevices);

            // 4. 偏移量累加，准备查询下一批
            offset += CommonConstant.BATCH_SIZE;
        }
    }

    /**
     * 处理单批数据（业务逻辑）
     *
     * @param batchDevices 单批设备列表
     */
    private void processBatchData(List<TDevice> batchDevices) {
        for (TDevice batchDevice : batchDevices) {
            try {
                log.info("开始执行脚本生成：{}", batchDevice.getIp());
                // 执行命令
                Process process = Runtime.getRuntime()
                        .exec(String.format("%s %s %s %s", "/bin/bash /home/hx-server/car/sh/create_device.sh",
                                batchDevice.getMac().replaceAll(":", "").toUpperCase(),
                                batchDevice.getIp(),
                                batchDevice.getIpGateway()
                        ));

                // 等待命令执行完成
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    // 正常退出，则更新设备为vpn已启用
                    deviceService.lambdaUpdate().eq(TDevice::getId, batchDevice.getId())
                            .set(TDevice::getVpnEnable, CommonConstant.STATUS_ENABLE_INT)
                            .update();
                }

            } catch (Exception e) {
                log.error("生成vpn 设备证书失败", e);
            }
        }
    }

}
