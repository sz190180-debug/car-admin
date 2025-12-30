package org.jeecg.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.modules.system.entity.TWorkOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 工单表
 * @Author: jeecg-boot
 * @Date:   2025-10-21
 * @Version: V1.0
 */
public interface ITWorkOrderService extends IService<TWorkOrder> {

    IPage<TWorkOrder> pageList(Page<TWorkOrder> page, TWorkOrder tWorkOrder);

    IPage<TWorkOrder> userPageList(Page<TWorkOrder> page, TWorkOrder tWorkOrder);
}
