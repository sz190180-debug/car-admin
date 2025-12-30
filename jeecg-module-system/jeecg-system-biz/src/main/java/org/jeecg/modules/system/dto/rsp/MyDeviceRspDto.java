package org.jeecg.modules.system.dto.rsp;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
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
public class MyDeviceRspDto implements Serializable {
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
    private java.util.Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private java.util.Date updateTime;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private String deviceType;
	/**设备型号*/
	@Excel(name = "设备型号", width = 15)
    @Schema(description = "设备型号")
    private String deviceModel;
	/**MAC地址*/
	@Excel(name = "MAC地址", width = 15)
    @Schema(description = "MAC地址")
    private String mac;
	/**rcs车控*/
	@Excel(name = "rcs车控", width = 15)
    @Schema(description = "rcs车控")
    private String rcs;
	/**序列号*/
	@Excel(name = "序列号", width = 15)
    @Schema(description = "序列号")
    private String seq;
	/**运行状态：0-离线，1-在线*/
	@Excel(name = "运行状态：0-离线，1-在线", width = 15)
    @Schema(description = "运行状态：0-离线，1-在线")
    private Integer status;
	/**激活状态：0-未激活，1-已激活*/
	@Excel(name = "激活状态：0-未激活，1-已激活", width = 15)
    @Schema(description = "激活状态：0-未激活，1-已激活")
    private Integer activeStatus;
	/**启用状态：0-未启用，1-启用*/
	@Excel(name = "启用状态：0-未启用，1-启用", width = 15)
    @Schema(description = "启用状态：0-未启用，1-启用")
    private Integer enableStatus;
    /**售出状态：0-未启用，1-启用*/
    @Excel(name = "售出状态：0-未启用，1-启用", width = 15)
    @Schema(description = "售出状态：0-未启用，1-启用")
    private Integer soldStatus;
	/**企业id*/
	@Excel(name = "企业id", width = 15)
    @Schema(description = "企业id")
    private Integer companyId;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private Double longitude;
	/**维度*/
	@Excel(name = "维度", width = 15)
    @Schema(description = "维度")
    private Double latitude;
	/**最后定位时间*/
	@Excel(name = "最后定位时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后定位时间")
    private java.util.Date lastTime;
	/**最后定位地址*/
	@Excel(name = "最后定位地址", width = 15)
    @Schema(description = "最后定位地址")
    private String addr;
	/**整机编号*/
	@Excel(name = "整机编号", width = 15)
    @Schema(description = "整机编号")
    private String deviceNumber;
	/**SIM卡的id*/
	@Excel(name = "SIM卡的id", width = 15)
    @Schema(description = "SIM卡的id")
    private String simIccid;
	/**SIM卡的imei*/
	@Excel(name = "SIM卡的imei", width = 15)
    @Schema(description = "SIM卡的imei")
    private String simImei;
	/**电池编码*/
	@Excel(name = "电池编码", width = 15)
    @Schema(description = "电池编码")
    private String batterySn;
	/**UUID*/
	@Excel(name = "UUID", width = 15)
    @Schema(description = "UUID")
    private String uuid;
	/**软件版本号*/
	@Excel(name = "软件版本号", width = 15)
    @Schema(description = "软件版本号")
    private String softVersion;
    /**软件版本号*/
    @Excel(name = "IP", width = 15)
    @Schema(description = "IP地址")
    private String ip;

    /**出库时间*/
    @Excel(name = "出库时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "出库时间")
    private java.util.Date outTime;
    /**入库时间*/
    @Excel(name = "入库时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "入库时间")
    private java.util.Date inTime;
    /**父企业id*/
    @Excel(name = "父企业id", width = 15)
    @Schema(description = "父企业id")
    private java.lang.Long parentCompanyId;
    /**父企业名*/
    @Excel(name = "父企业名", width = 15)
    @Schema(description = "父企业名")
    private java.lang.String parentCompanyName;
    /**退货状态：0-未退，1已退*/
    @Excel(name = "退货状态：0-未退，1已退", width = 15)
    @Schema(description = "退货状态：0-未退，1已退")
    private java.lang.Integer returnStatus;
    /**退货时间*/
    @Excel(name = "退货时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "退货时间")
    private java.util.Date returnTime;
    /**退货状态：0-未退，1已退*/
    @Excel(name = "上级退货状态：0-未退，1已退", width = 15)
    @Schema(description = "上级退货状态：0-未退，1已退")
    private java.lang.Integer returnStatusParent;
    /**退货时间*/
    @Excel(name = "上级退货时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "上级退货时间")
    private java.util.Date returnTimeParent;

    /**激活日期*/
    @Excel(name = "激活日期", width = 15)
    @Schema(description = "激活日期")
    private Date activeTime;

    /**售后到期日*/
    @Excel(name = "售后到期日", width = 15)
    @Schema(description = "售后到期日")
    private Date activeEndTime;

    @Schema(description = "申请售后名称")
    private String returnCompanyName;

    @Schema(description = "出库状态：0-未出库，1-已出库")
    private String outStatus;

    /**设备型号*/
    @Excel(name = "设备型号名称", width = 15)
    @Schema(description = "设备型号名称")
    private java.lang.String deviceModelName;

    @Schema(description = "售后到期日文本")
    private Long activeEndTimeDay;

    public Long getActiveEndTimeDay() {
        return DateUtils.calculateDayDifference(this.activeEndTime);
    }
}
