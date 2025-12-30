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
public class SmsPhoneReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "手机号")
    private String phone;
}
