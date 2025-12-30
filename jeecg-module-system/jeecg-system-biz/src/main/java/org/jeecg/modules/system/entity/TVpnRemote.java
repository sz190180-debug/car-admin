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
 * @Description: vpn远程协助
 * @Author: jeecg-boot
 * @Date:   2025-11-09
 * @Version: V1.0
 */
@Data
@TableName("t_vpn_remote")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="vpn远程协助")
public class TVpnRemote implements Serializable {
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
	/**设备id*/
	@Excel(name = "设备id", width = 15)
    @Schema(description = "设备id")
    private Long deviceId;
	/**设备vpn ip地址*/
	@Excel(name = "设备vpn ip地址", width = 15)
    @Schema(description = "设备vpn ip地址")
    private String vpnIp;
	/**设备mac地址*/
	@Excel(name = "设备mac地址", width = 15)
    @Schema(description = "设备mac地址")
    private String mac;
	/**审批状态 0-未审批，1-审批通过，2-审批拒绝*/
	@Excel(name = "审批状态 0-未审批，1-审批通过，2-审批拒绝", width = 15)
    @Schema(description = "审批状态 0-未审批，1-审批通过，2-审批拒绝")
    private Integer status;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "vpn证书下发状态 0-未生成，1-已生成", width = 15)
    @Schema(description = "vpn证书下发状态 0-未生成，1-已生成，2-已失效")
    private Integer vpnCertStatus;
    /**vpn证书下发状态 0-未生成，1-已生成*/
    @Excel(name = "vpn证书下发失效时间", width = 15)
    @Schema(description = "vpn证书下发失效时间")
    private Date vpnCertEndTime;
	/**工单id*/
	@Excel(name = "工单id", width = 15)
    @Schema(description = "工单id")
    private Long workOrderId;
    /**申请备注*/
    @Excel(name = "申请备注", width = 15)
    @Schema(description = "申请备注")
    private String remark;
    /**拒绝说明*/
    @Excel(name = "拒绝说明", width = 15)
    @Schema(description = "拒绝说明")
    private String refuseMsg;
    /**企业ID*/
    @Excel(name = "企业ID", width = 15)
    @Schema(description = "企业ID")
    private java.lang.Long companyId;

}
