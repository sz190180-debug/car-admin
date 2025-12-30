package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
public class CompanyIdReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

	/**企业名称*/
    @Schema(description = "服务网点id")
    private Long id;

    /**企业名称*/
    @Schema(description = "是否通过")
    private boolean hasPass;
}
