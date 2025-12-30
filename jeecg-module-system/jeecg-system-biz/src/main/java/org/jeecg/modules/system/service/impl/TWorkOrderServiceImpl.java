package org.jeecg.modules.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.system.entity.TWorkOrder;
import org.jeecg.modules.system.mapper.TWorkOrderMapper;
import org.jeecg.modules.system.service.ITWorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 工单表
 * @Author: jeecg-boot
 * @Date:   2025-10-21
 * @Version: V1.0
 */
@Service
public class TWorkOrderServiceImpl extends ServiceImpl<TWorkOrderMapper, TWorkOrder> implements ITWorkOrderService {

    @Autowired
    private TWorkOrderMapper tWorkOrderMapper;

    @Override
    public IPage<TWorkOrder> pageList(Page<TWorkOrder> page, TWorkOrder tWorkOrder) {
        return tWorkOrderMapper.pageList(page, tWorkOrder);
    }

    @Override
    public IPage<TWorkOrder> userPageList(Page<TWorkOrder> page, TWorkOrder tWorkOrder) {
        return tWorkOrderMapper.userPageList(page, tWorkOrder);
    }
}
