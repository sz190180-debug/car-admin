package org.jeecg.modules.init;

import jakarta.annotation.Resource;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
public class DeviceStatusInitializer {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ITDeviceService deviceService;

    // 服务启动后执行：从MySQL加载设备状态到Redis
    @Bean
    public ApplicationRunner initDeviceStatus() {
        return args -> {
            // 1. 从MySQL查询所有设备状态
            List<TDevice> allDevices = deviceService.list();
            for (TDevice device : allDevices) {
                String deviceId = device.getSeq();
                int status = device.getStatus();

                // 2. 同步状态到Redis
                String statusKey = String.format(CommonConstant.DEVICE_STATUS_KEY, deviceId);
                stringRedisTemplate.opsForValue().set(statusKey, String.valueOf(status));

                // 3. 若状态为在线，补全心跳键（避免刚启动时心跳键已过期）
                if (status == 1) {
                    String heartbeatKey = String.format(CommonConstant.DEVICE_HEARTBEAT_KEY, deviceId);
                    stringRedisTemplate.opsForValue().set(
                            heartbeatKey,
                            String.valueOf(System.currentTimeMillis() / 1000),
                            1200,
                            TimeUnit.SECONDS
                    );
                }

                // 4. 将设备ID加入全量集合
                stringRedisTemplate.opsForSet().add(CommonConstant.DEVICE_ALL_SET, deviceId);
            }
        };
    }

}
