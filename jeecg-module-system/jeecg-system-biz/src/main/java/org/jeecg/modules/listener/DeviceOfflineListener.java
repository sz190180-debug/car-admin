package org.jeecg.modules.listener;


import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Date;

@Component
public class DeviceOfflineListener implements MessageListener {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisMessageListenerContainer container;
    @Resource
    private ITDeviceService deviceService;

    // Lua脚本：处理离线，判断是否需要更新状态（在线→离线）
    // 逻辑：若当前状态为在线则更新为离线，返回1（需同步MySQL），否则返回0
    private static final String OFFLINE_LUA_SCRIPT = """
        local statusKey = KEYS[1]
        local currentStatus = redis.call('GET', statusKey) or '0'
        if currentStatus == '1' then
            redis.call('SET', statusKey, '0')
            return 1
        else
            return 0
        end
    """;

    // 初始化：订阅Redis键过期事件
    @PostConstruct
    public void init() {
        // 订阅"__keyevent@0__:expired"频道（监听DB 0的键过期事件）
        container.addMessageListener(this, new PatternTopic("__keyevent@0__:expired"));
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = new String(message.getBody());
        if (expiredKey.startsWith(CommonConstant.DEVICE_HEARTBEAT_STARTS_WITH_KEY)) {
            String deviceId = expiredKey.replace(CommonConstant.DEVICE_HEARTBEAT_STARTS_WITH_KEY, "");
            handleDeviceOffline(deviceId);
        }
    }

    /**
     * 处理设备离线逻辑
     */
    private void handleDeviceOffline(String deviceId) {
        String statusKey = String.format(CommonConstant.DEVICE_STATUS_KEY, deviceId);
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(OFFLINE_LUA_SCRIPT, Long.class);
        Long needUpdate = stringRedisTemplate.execute(script, Collections.singletonList(statusKey));


        // 若状态从在线→离线，更新MySQL
        if (needUpdate != null && needUpdate == 1) {

            deviceService.lambdaUpdate()
                    .eq(TDevice::getSeq, deviceId)
                    .set(TDevice::getStatus, CommonConstant.STATUS_DISABLE_INT)
                    .set(TDevice::getUpdateTime, new Date())
                    .update();
        }
    }

}
