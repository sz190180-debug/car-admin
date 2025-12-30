package org.jeecg.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.dto.req.DeviceListReqDto;
import org.jeecg.modules.system.dto.rsp.MyDeviceRspDto;
import org.jeecg.modules.system.entity.TDeviceTrace;

/**
 * @Description: 设备轨迹表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
public interface TDeviceTraceMapper extends BaseMapper<TDeviceTrace> {

    IPage<MyDeviceRspDto> myPageList(Page<TDeviceTrace> page, @Param("item") TDeviceTrace tDeviceTrace);

    IPage<MyDeviceRspDto> myDevicePageList(Page<TDeviceTrace> page, @Param("item") DeviceListReqDto tDeviceTrace);

    Long deviceExpire(@Param("item") DeviceListReqDto tDeviceTrace);
}
