package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceRspDto;
import org.jeecg.modules.system.entity.TDeviceTrace;
import org.jeecg.modules.system.mapper.TDeviceTraceMapper;
import org.jeecg.modules.system.service.ITDeviceTraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 设备轨迹表
 * @Author: jeecg-boot
 * @Date: 2025-10-15
 * @Version: V1.0
 */
@Service
public class TDeviceTraceServiceImpl extends ServiceImpl<TDeviceTraceMapper, TDeviceTrace> implements ITDeviceTraceService {

    @Autowired
    private TDeviceTraceMapper tDeviceTraceMapper;


    @Override
    public IPage<MyDeviceRspDto> myPageList(Page<TDeviceTrace> page, TDeviceTrace tDeviceTrace) {
        return tDeviceTraceMapper.myPageList(page, tDeviceTrace);
    }

    @Override
    public IPage<MyDeviceRspDto> myPageList(Page<TDeviceTrace> page, DeviceListReqDto tDeviceTrace) {
        return tDeviceTraceMapper.myDevicePageList(page, tDeviceTrace);
    }

    @Override
    public Long deviceExpire(DeviceListReqDto deviceListReqDto) {
        return tDeviceTraceMapper.deviceExpire(deviceListReqDto);
    }
}
