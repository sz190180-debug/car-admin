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
import java.util.Date;

/**
 * @Description: 工单表
 * @Author: jeecg-boot
 * @Date:   2025-10-21
 * @Version: V1.0
 */
@Data
@TableName("t_work_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="工单表")
public class TWorkOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private java.lang.Long id;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private java.lang.String sysOrgCode;
	/**设备id*/
	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.Long deviceId;
    /**设备id*/
    @Excel(name = "设备seq", width = 15)
    @Schema(description = "设备seq")
    private java.lang.String seq;
    /**设备id*/
    @Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceType;
    /**设备id*/
    @Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private java.lang.String deviceModel;
	/**工单编号*/
	@Excel(name = "工单编号", width = 15)
    @Schema(description = "工单编号")
    private java.lang.String orderNo;
	/**问题描述*/
	@Excel(name = "问题描述", width = 15)
    @Schema(description = "问题描述")
    private java.lang.String description;
	/**联系人（提报人）*/
	@Excel(name = "联系人（提报人）", width = 15)
    @Schema(description = "联系人（提报人）")
    private java.lang.String contactUser;
	/**联系人（提报人）id*/
	@Excel(name = "联系人（提报人）id", width = 15)
    @Schema(description = "联系人（提报人）id")
    private java.lang.String contactUserId;
	/**处理人*/
	@Excel(name = "处理人", width = 15)
    @Schema(description = "处理人")
    private java.lang.String handlerUser;
    /**联系人手机号*/
    @Excel(name = "联系人手机号", width = 15)
    @Schema(description = "联系人手机号")
    private String contactUserPhone;
	/**处理人id*/
	@Excel(name = "处理人id", width = 15)
    @Schema(description = "处理人id")
    private java.lang.String handlerUserId;
    /**处理人id*/
    @Excel(name = "处理人手机号", width = 15)
    @Schema(description = "处理人手机号")
    private java.lang.String handlerUserPhone;
	/**工单状态：0-待处理，1-处理中*/
	@Excel(name = "工单状态：0-待处理，1-处理中,2-处理完成", width = 15)
    @Schema(description = "工单状态：0-待处理，1-处理中,2-处理完成")
    private java.lang.Integer status;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;
	/**转派操作人（原处理人）*/
	@Excel(name = "转派操作人（原处理人）", width = 15)
    @Schema(description = "转派操作人（原处理人）")
    private java.lang.String transferUser;
	/**转派操作人（原处理人）id*/
	@Excel(name = "转派操作人（原处理人）id", width = 15)
    @Schema(description = "转派操作人（原处理人）id")
    private java.lang.String transferUserId;
	/**转派原因*/
	@Excel(name = "转派原因", width = 15)
    @Schema(description = "转派原因")
    private java.lang.String transferRemark;
	/**企业ID*/
	@Excel(name = "企业ID", width = 15)
    @Schema(description = "企业ID")
    private java.lang.Long companyId;
	/**转派企业id*/
	@Excel(name = "转派企业id", width = 15)
    @Schema(description = "转派企业id")
    private java.lang.String transferCompanyId;
    /**开始处理工单的时间*/
    @Excel(name = "开始处理工单的时间", width = 15)
    @Schema(description = "开始处理工单的时间")
    private Date processDate;
    /**处理完成工单的时间*/
    @Excel(name = "处理完成工单的时间", width = 15)
    @Schema(description = "处理完成工单的时间")
    private Date processOkDate;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "vpn证书下发状态 0-未生成，1-已生成", width = 15)
    @Schema(description = "vpn证书下发状态 0-未生成，1-已生成，2-已失效")
    private Integer vpnCertStatus;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "vpn证书下发失效时间", width = 15)
    @Schema(description = "vpn证书下发失效时间")
    private Date vpnCertEndTime;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "vpnIP", width = 15)
    @Schema(description = "vpn证书下发状态 0-未生成，1-已生成，2-已失效")
    private String vpnIp;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "rcsIP", width = 15)
    @Schema(description = "vpn证书下发失效时间")
    private String rcsIp;
    /**倒计时时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "倒计时时间")
    private java.util.Date countdownTime;
    /**设备备注*/
    @Excel(name = "设备备注", width = 15)
    @Schema(description = "设备备注")
    private String deviceRemark;
    /**设备型号*/
    @Excel(name = "设备型号名称", width = 15)
    @Schema(description = "设备型号名称")
    private java.lang.String deviceModelName;
    /**设备型号*/
    @Excel(name = "设备型号Id", width = 15)
    @Schema(description = "设备型号Id")
    private java.lang.Long deviceModelId;
    /**设备型号*/
    @Excel(name = "设备类型Id", width = 15)
    @Schema(description = "设备类型Id")
    private java.lang.Long deviceTypeId;
}
