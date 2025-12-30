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
public class DeviceSeqReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**企业名称*/
    @Schema(description = "序列号")
    private String seq;
}
