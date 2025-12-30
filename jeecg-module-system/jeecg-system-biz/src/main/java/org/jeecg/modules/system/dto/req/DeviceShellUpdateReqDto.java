package org.jeecg.modules.system.dto.req;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class DeviceShellUpdateReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**企业名称*/
    @Schema(description = "设备seq")
    private String seq;

    /**设备类型*/
    @Schema(description = "rcs-IP")
    private String rcs;

    /**设备型号*/
    @Schema(description = "uuid")
    private String uuid;

    @Schema(description = "password")
    private String password;

    /**设备型号*/
    @Schema(description = "simIccid")
    @JsonProperty("sim_iccid")
    private String simIccid;
}
