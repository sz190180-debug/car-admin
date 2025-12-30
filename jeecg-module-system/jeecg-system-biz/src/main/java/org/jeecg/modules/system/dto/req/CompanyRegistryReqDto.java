package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
public class CompanyRegistryReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

	/**企业名称*/
	@Excel(name = "服务网点名称", width = 15)
    @Schema(description = "服务网点名称")
    private String companyName;

	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @Schema(description = "联系电话")
    private String phone;

	/**联系人名称*/
	@Excel(name = "联系人名称", width = 15)
    @Schema(description = "联系人名称")
    private String name;

	/**企业地址*/
	@Excel(name = "企业地址", width = 15)
    @Schema(description = "企业地址")
    private String address;

	/**电子邮箱*/
	@Excel(name = "电子邮箱", width = 15)
    @Schema(description = "电子邮箱")
    private String email;

	/**邀请码-展示*/
	@Excel(name = "邀请码", width = 15)
    @Schema(description = "邀请码")
    private String invitationCode;

    /**注册类型：4-企业用户，5-企业用户员工*/
    @Excel(name = "注册类型：4-企业用户，5-企业用户员工", width = 15)
    @Schema(description = "注册类型：4-企业用户，5-企业用户员工")
    private Integer registryType;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "确认密码")
    private String confirmPassword;

    /**企业电话*/
    @Schema(description = "企业电话")
    private String telephone;

    /**纳税人识别号*/
    @Schema(description = "纳税人识别号")
    private String tin;

    /**开户行*/
    @Schema(description = "开户行名称")
    private String backName;

    /**法人名称*/
    @Schema(description = "法人名称")
    private String corporateName;

    /**企业类型*/
    @Schema(description = "企业类型")
    private Integer companyType;

    @Schema(description = "验证码")
    private String smsCode;


}
