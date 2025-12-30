package org.jeecg.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 企业表
 * @Author: jeecg-boot
 * @Date:   2025-10-09
 * @Version: V1.0
 */
@Data
@TableName("t_company")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="企业表")
public class TCompany implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;
	/**创建人*/
    @Schema(description = "创建人", hidden = true)
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期", hidden = true)
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人", hidden = true)
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期", hidden = true)
    private java.util.Date updateTime;
	/**企业名称*/
	@Excel(name = "企业名称", width = 15)
    @Schema(description = "企业名称")
    private String companyName;
	/**父企业id*/
	@Excel(name = "父企业id", width = 15)
    @Schema(description = "父企业id", hidden = true)
    private Long parentId;
    /**父企业id*/
    @Excel(name = "父企业名称", width = 15)
    @Schema(description = "父企业名称", hidden = true)
    private String parentName;
    /**邀请人姓名*/
    @Excel(name = "邀请人姓名", width = 15)
    @Schema(description = "邀请人姓名", hidden = true)
    private String invitationName;
    /**邀请人id*/
    @Excel(name = "邀请人id", width = 15)
    @Schema(description = "邀请人id", hidden = true)
    private String invitationId;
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
	@Excel(name = "邀请码-展示", width = 15)
    @Schema(description = "邀请码-展示")
    private String invitationCode;

    /**审核状态：0-未审核，1-已审核*/
    @Excel(name = "审核状态：0-未审核，1-已审核", width = 15)
    @Schema(description = "审核状态：0-未审核，1-已审核")
    private Integer status;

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
}
