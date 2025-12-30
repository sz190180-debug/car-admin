package org.jeecg.modules.system.model;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录表单
 *
 * @Author scott
 * @since  2019-01-18
 */
@Data
@Schema(description="登录对象")
public class SysLoginModel {
	@Schema(description = "账号")
    private String username;
	@Schema(description = "密码")
    private String password;
	@Schema(description = "验证码")
    private String captcha;
	@Schema(description = "验证码key")
    private String checkKey;
    @Schema(description = "登录设备，0-PC，2-APP")
    private Integer loginDevice;
    
}