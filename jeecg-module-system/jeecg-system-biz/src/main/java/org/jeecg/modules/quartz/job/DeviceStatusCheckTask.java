package org.jeecg.modules.quartz.job;

import jakarta.annotation.Resource;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class DeviceStatusCheckTask {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ITDeviceService deviceService;

    // 每30分钟执行一次：校验Redis状态与心跳键的一致性
    @Scheduled(fixedRate = 30, timeUnit = TimeUnit.MINUTES)
    public void checkStatusConsistency() {
        Set<String> allDeviceIds = new HashSet<>();
        // 3.5.x 中使用 Cursor 扫描 Set（自动关闭游标）
        try (Cursor<String> cursor = stringRedisTemplate.opsForSet().scan(
                CommonConstant.DEVICE_ALL_SET,
                ScanOptions.scanOptions().count(1000).build()
        )) {
            cursor.forEachRemaining(allDeviceIds::add);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 校验逻辑不变
        for (String deviceId : allDeviceIds) {
            String heartbeatKey = String.format(CommonConstant.DEVICE_HEARTBEAT_KEY, deviceId);
            String statusKey = String.format(CommonConstant.DEVICE_STATUS_KEY, deviceId);

            boolean heartbeatExists = stringRedisTemplate.hasKey(heartbeatKey);
            String currentStatus = stringRedisTemplate.opsForValue().get(statusKey);
            currentStatus = currentStatus == null ? "0" : currentStatus;

            if (heartbeatExists && "0".equals(currentStatus)) {
                stringRedisTemplate.opsForValue().set(statusKey, "1");
                updateMysqlStatus(deviceId, 1);
            } else if (!heartbeatExists && "1".equals(currentStatus)) {
                stringRedisTemplate.opsForValue().set(statusKey, "0");
                updateMysqlStatus(deviceId, 0);
            }
        }
    }

    // 更新MySQL状态
    private void updateMysqlStatus(String deviceId, int status) {
        if (status == 1) {
            deviceService.lambdaUpdate()
                    .eq(TDevice::getSeq, deviceId)
                    .set(TDevice::getStatus, CommonConstant.STATUS_ENABLE_INT)
                    .set(TDevice::getLastHeartbeatTime, new Date())
                    .set(TDevice::getUpdateTime, new Date())
                    .update();
        } else {
            deviceService.lambdaUpdate()
                    .eq(TDevice::getSeq, deviceId)
                    .set(TDevice::getStatus, CommonConstant.STATUS_DISABLE_INT)
                    .set(TDevice::getUpdateTime, new Date())
                    .update();
        }
    }

}
