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
 * @Description: 工单历史表
 * @Author: jeecg-boot
 * @Date:   2025-11-29
 * @Version: V1.0
 */
@Data
@TableName("t_work_order_his")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="工单历史表")
public class TWorkOrderHis implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.AUTO)
    @Schema(description = "主键")
    private Long id;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @Schema(description = "所属部门")
    private String sysOrgCode;
    /**设备id*/
    @Excel(name = "工单id", width = 15)
    @Schema(description = "工单id")
    private Long workOrderId;
	/**设备id*/
	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private Integer deviceId;
	/**工单编号*/
	@Excel(name = "工单编号", width = 15)
    @Schema(description = "工单编号")
    private String orderNo;
	/**问题描述*/
	@Excel(name = "问题描述", width = 15)
    @Schema(description = "问题描述")
    private String description;
	/**联系人（提报人）*/
	@Excel(name = "联系人（提报人）", width = 15)
    @Schema(description = "联系人（提报人）")
    private String contactUser;
	/**联系人（提报人）id*/
	@Excel(name = "联系人（提报人）id", width = 15)
    @Schema(description = "联系人（提报人）id")
    private String contactUserId;
	/**处理人*/
	@Excel(name = "处理人", width = 15)
    @Schema(description = "处理人")
    private String handlerUser;
	/**处理人id*/
	@Excel(name = "处理人id", width = 15)
    @Schema(description = "处理人id")
    private String handlerUserId;
	/**工单状态：0-待处理，1-处理中，2-结单，3-委派同级，4-委派上级*/
	@Excel(name = "工单状态：0-待处理，1-处理中，2-结单，3-委派同级，4-委派上级", width = 15)
    @Schema(description = "工单状态：0-待处理，1-处理中，2-结单，3-委派同级，4-委派上级")
    private Integer status;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private String remark;
	/**转派操作人（原处理人）*/
	@Excel(name = "转派操作人（原处理人）", width = 15)
    @Schema(description = "转派操作人（原处理人）")
    private String transferUser;
	/**转派操作人（原处理人）id*/
	@Excel(name = "转派操作人（原处理人）id", width = 15)
    @Schema(description = "转派操作人（原处理人）id")
    private String transferUserId;
	/**转派原因*/
	@Excel(name = "转派原因", width = 15)
    @Schema(description = "转派原因")
    private String transferRemark;
	/**企业ID*/
	@Excel(name = "企业ID", width = 15)
    @Schema(description = "企业ID")
    private Integer companyId;
	/**转派企业id*/
	@Excel(name = "转派企业id", width = 15)
    @Schema(description = "转派企业id")
    private Integer transferCompanyId;
	/**处理人手机号*/
	@Excel(name = "处理人手机号", width = 15)
    @Schema(description = "处理人手机号")
    private String handlerUserPhone;
	/**开始处理工单的时间*/
	@Excel(name = "开始处理工单的时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始处理工单的时间")
    private Date processDate;
	/**处理完成工单的时间*/
	@Excel(name = "处理完成工单的时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "处理完成工单的时间")
    private Date processOkDate;
	/**设备型号*/
	@Excel(name = "设备型号", width = 15)
    @Schema(description = "设备型号")
    private String deviceModel;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private String deviceType;
	/**序列号*/
	@Excel(name = "序列号", width = 15)
    @Schema(description = "序列号")
    private String seq;
	/**提报人手机号*/
	@Excel(name = "提报人手机号", width = 15)
    @Schema(description = "提报人手机号")
    private String contactUserPhone;
	/**vpn证书下发状态 0-未生成，1-已生成*/
	@Excel(name = "vpn证书下发状态 0-未生成，1-已生成", width = 15)
    @Schema(description = "vpn证书下发状态 0-未生成，1-已生成")
    private Integer vpnCertStatus;
	/**vpn证书下发失效时间*/
	@Excel(name = "vpn证书下发失效时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "vpn证书下发失效时间")
    private Date vpnCertEndTime;
	/**vpnIp地址*/
	@Excel(name = "vpnIp地址", width = 15)
    @Schema(description = "vpnIp地址")
    private String vpnIp;
	/**rcsIp地址*/
	@Excel(name = "rcsIp地址", width = 15)
    @Schema(description = "rcsIp地址")
    private String rcsIp;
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
