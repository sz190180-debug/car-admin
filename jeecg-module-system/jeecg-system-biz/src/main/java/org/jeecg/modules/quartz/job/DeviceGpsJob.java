package org.jeecg.modules.quartz.job;

import com.alibaba.fastjson2.JSONObject;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.dto.rsp.GpsResult;
import org.jeecg.modules.system.entity.TDevice;
import org.jeecg.modules.system.service.ITDeviceService;
import org.jeecg.modules.system.util.OkHttpUtils;
import org.jeecg.modules.system.util.PasswordEncoderUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

@Component
public class DeviceGpsJob {

    @Autowired
    private ITDeviceService deviceService;

    // 每12小时执行一次：校验Redis状态与心跳键的一致性
    @Scheduled(fixedRate = 12, timeUnit = TimeUnit.HOURS)
    public void checkStatusConsistency() {
        asyncCheckStatusConsistency();
    }

    @Async
    public void asyncCheckStatusConsistency(){
        int offset = 0; // 初始偏移量
        while (true) {
            // 1. 查单批数据 offset, CommonConstant.BATCH_SIZE
            List<TDevice> batchDevices = deviceService.lambdaQuery()
//                    .eq(TDevice::getSoldStatus, CommonConstant.STATUS_ENABLE_INT)
                    .isNotNull(TDevice::getSimIccid)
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
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+8")); // 设置东八区时区
        String tKey = sdf.format(new Date());
        String pass = PasswordEncoderUtils.encodePassword(CommonConstant.QUERY_POSITION_URL_PASSWORD, tKey);

        for (TDevice device : batchDevices) {

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userName", CommonConstant.QUERY_POSITION_URL_USERNAME);
            jsonObject.put("tKey", tKey);
            jsonObject.put("passWord", pass);
            jsonObject.put("iccid", device.getSimIccid());
            try {
                GpsResult rsp = JSONObject.parseObject(OkHttpUtils.postJson(CommonConstant.QUERY_POSITION_URL, null, jsonObject), GpsResult.class);
                if (rsp.getStatus().equals(CommonConstant.STATUS_NORMAL)) {
                    // 调用成功，去高德地图进行查询具体地址

                    deviceService.lambdaUpdate()
                            .eq(TDevice::getId, device.getId())
                            .set(TDevice::getLongitude, rsp.getData().getLon())
                            .set(TDevice::getLatitude, rsp.getData().getLat())
                            .set(TDevice::getLastTime, new Date())
                            .update();
                }
            } catch (OkHttpUtils.HttpException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
