package org.jeecg.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.TWorkOrder;

/**
 * @Description: 工单表
 * @Author: jeecg-boot
 * @Date:   2025-10-21
 * @Version: V1.0
 */
public interface TWorkOrderMapper extends BaseMapper<TWorkOrder> {

    IPage<TWorkOrder> pageList(Page<TWorkOrder> page, @Param("item") TWorkOrder tWorkOrder);

    IPage<TWorkOrder> userPageList(Page<TWorkOrder> page, @Param("item") TWorkOrder tWorkOrder);
}
