package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 申请工单
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
public class IdReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**id*/
    @Schema(description = "id")
    private Long id;

    /**id*/
    @Schema(description = "类型 1-工单，2-远程服务")
    private Integer type;

}
