package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
public class DeviceListReqDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**序列号*/
    @Schema(description = "序列号")
    private String seq;

    /**企业ID*/
    @Schema(description = "企业ID", hidden = true)
    private Long companyId;

    @Schema(description = "用户ID", hidden = true)
    private String userId;


}
