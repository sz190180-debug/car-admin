package org.jeecg.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceClientRspDto;
import org.jeecg.modules.system.entity.TDeviceClient;

/**
 * @Description: 客户设备表
 * @Author: jeecg-boot
 * @Date: 2025-10-15
 * @Version: V1.0
 */
public interface TDeviceClientMapper extends BaseMapper<TDeviceClient> {

    IPage<MyDeviceClientRspDto> myPageList(Page<TDeviceClient> page, @Param("item") TDeviceClient tDeviceClient);

    IPage<MyDeviceClientRspDto> myDevicePageList(Page<TDeviceClient> page, @Param("item") DeviceListReqDto tDeviceClient);
}
