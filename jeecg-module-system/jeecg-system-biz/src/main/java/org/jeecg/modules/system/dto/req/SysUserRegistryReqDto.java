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
public class SysUserRegistryReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码")
    private String smsCode;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "邀请码")
    private String invitationCode;

    /**企业名称*/
    @Schema(description = "企业名称")
    private String companyName;

    /**企业地址*/
    @Schema(description = "企业地址")
    private String address;

    /**企业电话*/
    @Schema(description = "企业电话")
    private String telephone;

    /**纳税人识别号*/
    @Schema(description = "纳税人识别号")
    private String tin;

    /**开户行*/
    @Schema(description = "开户行名称")
    private String back;

    /**法人名称*/
    @Schema(description = "法人名称")
    private String corporateName;


}
