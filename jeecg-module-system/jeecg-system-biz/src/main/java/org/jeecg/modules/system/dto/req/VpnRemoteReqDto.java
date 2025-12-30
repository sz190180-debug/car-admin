package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 申请远程协助
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
public class VpnRemoteReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单 id
     */
    @Schema(description = "id")
    private Long id;

    /**
     * 申请备注
     */
    @Schema(description = "remark")
    private String remark;

}
