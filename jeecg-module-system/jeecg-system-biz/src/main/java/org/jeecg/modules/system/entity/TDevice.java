package org.jeecg.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.modules.system.util.DateUtils;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Data
@TableName("t_device")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="设备表")
public class TDevice implements Serializable {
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
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private java.lang.String deviceType;
	/**设备型号*/
	@Excel(name = "设备型号", width = 15)
    @Schema(description = "设备型号")
    private java.lang.String deviceModel;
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
	/**MAC地址*/
	@Excel(name = "MAC地址", width = 15)
    @Schema(description = "MAC地址")
    private java.lang.String mac;
	/**rcs车控*/
	@Excel(name = "rcs车控", width = 15)
    @Schema(description = "rcs车控")
    private java.lang.String rcs;
	/**序列号*/
	@Excel(name = "序列号", width = 15)
    @Schema(description = "序列号")
    private java.lang.String seq;
	/**运行状态：0-离线，1-在线*/
	@Excel(name = "运行状态：0-离线，1-在线", width = 15)
    @Schema(description = "运行状态：0-离线，1-在线")
    private java.lang.Integer status;
	/**激活状态：0-未激活，1-已激活*/
	@Excel(name = "激活状态：0-未激活，1-已激活", width = 15)
    @Schema(description = "激活状态：0-未激活，1-已激活")
    private java.lang.Integer activeStatus;
	/**启用状态：0-未启用，1-启用*/
	@Excel(name = "启用状态：0-未启用，1-启用", width = 15)
    @Schema(description = "启用状态：0-未启用，1-启用")
    private java.lang.Integer enableStatus;
    /**售出状态：0-未启用，1-启用*/
    @Excel(name = "售出状态：0-未启用，1-启用", width = 15)
    @Schema(description = "售出状态：0-未启用，1-启用")
    private java.lang.Integer soldStatus;
	/**企业id*/
	@Excel(name = "企业id", width = 15)
    @Schema(description = "企业id")
    private java.lang.Integer companyId;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.lang.Double longitude;
	/**维度*/
	@Excel(name = "维度", width = 15)
    @Schema(description = "维度")
    private java.lang.Double latitude;
	/**最后定位时间*/
	@Excel(name = "最后定位时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后定位时间")
    private java.util.Date lastTime;
	/**最后定位地址*/
	@Excel(name = "最后定位地址", width = 15)
    @Schema(description = "最后定位地址")
    private java.lang.String addr;
	/**整机编号*/
	@Excel(name = "整机编号", width = 15)
    @Schema(description = "整机编号")
    private java.lang.String deviceNumber;
	/**SIM卡的id*/
	@Excel(name = "SIM卡的id", width = 15)
    @Schema(description = "SIM卡的id")
    private java.lang.String simIccid;
	/**SIM卡的imei*/
	@Excel(name = "SIM卡的imei", width = 15)
    @Schema(description = "SIM卡的imei")
    private java.lang.String simImei;
	/**电池编码*/
	@Excel(name = "电池编码", width = 15)
    @Schema(description = "电池编码")
    private java.lang.String batterySn;
	/**UUID*/
	@Excel(name = "UUID", width = 15)
    @Schema(description = "UUID")
    private java.lang.String uuid;
	/**软件版本号*/
	@Excel(name = "软件版本号", width = 15)
    @Schema(description = "软件版本号")
    private java.lang.String softVersion;
    /**软件版本号*/
    @Excel(name = "IP", width = 15)
    @Schema(description = "IP地址")
    private java.lang.String ip;
    /**软件版本号*/
    @Excel(name = "IP", width = 15)
    @Schema(description = "IP地址")
    private Date lastHeartbeatTime;
    /**vpn是否启用*/
    @Excel(name = "vpn是否启用", width = 16)
    @Schema(description = "vpn是否启用")
    private java.lang.Integer vpnEnable;
    /**IP网关*/
    @Excel(name = "IP网关", width = 15)
    @Schema(description = "IP网关")
    private java.lang.String ipGateway;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private java.lang.String remark;

    /**激活日期*/
    @Excel(name = "激活日期", width = 15)
    @Schema(description = "激活日期")
    private Date activeTime;

    /**售后到期日*/
    @Excel(name = "售后到期日", width = 15)
    @Schema(description = "售后到期日")
    private Date activeEndTime;

    /**冻结状态：0-未冻结，1-冻结*/
    @Excel(name = "冻结状态：0-未冻结，1-冻结", width = 15)
    @Schema(description = "冻结状态：0-未冻结，1-冻结")
    private Integer freezeStatus;

    @Schema(description = "售后到期日文本")
    @TableField(exist = false)
    private Long activeEndTimeDay;

    public Long getActiveEndTimeDay() {
        return DateUtils.calculateDayDifference(this.activeEndTime);
    }

}
