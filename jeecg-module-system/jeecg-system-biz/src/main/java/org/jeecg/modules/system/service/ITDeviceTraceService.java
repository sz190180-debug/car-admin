package org.jeecg.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceRspDto;
import org.jeecg.modules.system.entity.TDeviceTrace;

/**
 * @Description: 设备轨迹表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
public interface ITDeviceTraceService extends IService<TDeviceTrace> {

    IPage<MyDeviceRspDto> myPageList(Page<TDeviceTrace> page, TDeviceTrace tDeviceTrace);

    IPage<MyDeviceRspDto> myPageList(Page<TDeviceTrace> page, DeviceListReqDto tDeviceTrace);

    Long deviceExpire(DeviceListReqDto deviceListReqDto);
}
