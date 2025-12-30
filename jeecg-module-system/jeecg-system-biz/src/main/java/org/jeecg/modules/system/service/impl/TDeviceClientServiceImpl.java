package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceClientRspDto;
import org.jeecg.modules.system.entity.TDeviceClient;
import org.jeecg.modules.system.mapper.TDeviceClientMapper;
import org.jeecg.modules.system.service.ITDeviceClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 客户设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Service
public class TDeviceClientServiceImpl extends ServiceImpl<TDeviceClientMapper, TDeviceClient> implements ITDeviceClientService {

    @Autowired
    private TDeviceClientMapper tDeviceClientMapper;

    @Override
    public IPage<MyDeviceClientRspDto> myPageList(Page<TDeviceClient> page, TDeviceClient tDeviceClient) {
        return tDeviceClientMapper.myPageList(page, tDeviceClient);
    }

    @Override
    public IPage<MyDeviceClientRspDto> myPageList(Page<TDeviceClient> page, DeviceListReqDto tDeviceClient) {
        return tDeviceClientMapper.myDevicePageList(page, tDeviceClient);
    }
}
