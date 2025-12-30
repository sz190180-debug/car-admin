package org.jeecg.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceClientRspDto;
import org.jeecg.modules.system.entity.TDeviceClient;

/**
 * @Description: 客户设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
public interface ITDeviceClientService extends IService<TDeviceClient> {

    IPage<MyDeviceClientRspDto> myPageList(Page<TDeviceClient> page, TDeviceClient tDeviceClient);

    IPage<MyDeviceClientRspDto> myPageList(Page<TDeviceClient> page, DeviceListReqDto tDeviceClient);
}
