package org.jeecg.modules.system.service.impl;

import jakarta.annotation.Resource;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;

@Service
public class DeviceHeartbeatService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisMessageListenerContainer container;
    @Resource
    private ITDeviceService deviceService;

    // Lua脚本：处理心跳，判断是否需要更新状态（离线→在线）
    // 逻辑：续期心跳键 + 若当前状态为离线则更新为在线，返回1（需同步MySQL），否则返回0
    private static final String HEARTBEAT_LUA_SCRIPT = """
        local heartbeatKey = KEYS[1]
        local statusKey = KEYS[2]
        local deviceAllKey = KEYS[3]
        local timestamp = ARGV[1]
        local deviceId = ARGV[2]
        
        redis.call('SET', heartbeatKey, timestamp, 'EX', 1200)
        redis.call('SADD', deviceAllKey, deviceId)
        local currentStatus = redis.call('GET', statusKey) or '0'
        if currentStatus == '0' then
            redis.call('SET', statusKey, '1')
            return 1
        else
            return 0
        end
    """;

    /**
     * 处理设备心跳
     * @param deviceId 设备唯一标识
     */
    public void handleHeartbeat(String deviceId) {
        String heartbeatKey = String.format(CommonConstant.DEVICE_HEARTBEAT_KEY, deviceId);
        String statusKey = String.format(CommonConstant.DEVICE_STATUS_KEY, deviceId);
        String deviceAllKey = CommonConstant.DEVICE_ALL_SET;
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

        // 3.5.x 中执行 Lua 脚本：使用 DefaultRedisScript 并指定返回类型
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(HEARTBEAT_LUA_SCRIPT, Long.class);
        // KEYS 参数用 List 传递（3.5.x 推荐方式）
        Long needUpdate = stringRedisTemplate.execute(
                script,
                Arrays.asList(heartbeatKey, statusKey, deviceAllKey), // KEYS 列表
                timestamp, deviceId // ARGV 参数
        );

        // 3. 若状态从离线→在线，更新MySQL
        if (needUpdate != null && needUpdate == 1) {
            deviceService.lambdaUpdate()
                    .eq(TDevice::getSeq, deviceId)
                    .set(TDevice::getStatus, CommonConstant.STATUS_ENABLE_INT)
                    .set(TDevice::getLastHeartbeatTime, new Date())
                    .set(TDevice::getUpdateTime, new Date())
                    .update();
        }
    }

}
