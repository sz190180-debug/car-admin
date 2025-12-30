package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Data
public class DeviceEnableReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**企业名称*/
    @Schema(description = "设备id")
    private Long id;

    /**设备类型*/
    @Schema(description = "设备类型")
    private java.lang.Long deviceTypeId;

    /**设备型号*/
    @Schema(description = "设备型号")
    private java.lang.Long deviceModelId;
}
