package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 申请工单
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
public class WorkOrderDeviceApplyReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**设备id*/
    @Excel(name = "设备seq", width = 15)
    @Schema(description = "设备seq")
    private String seq;

    /**问题描述*/
    @Excel(name = "问题描述", width = 15)
    @Schema(description = "问题描述")
    private String description;

    /**备注*/
    @Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private String remark;

}
