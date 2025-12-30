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
 * @Description: 设备轨迹表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Data
@TableName("t_device_trace")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="设备轨迹表")
public class TDeviceTrace implements Serializable {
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
	/**设备ID*/
	@Excel(name = "设备ID", width = 15)
    @Schema(description = "设备ID")
    private java.lang.Long deviceId;
	/**企业id*/
	@Excel(name = "企业id", width = 15)
    @Schema(description = "企业id")
    private java.lang.Long companyId;
	/**父企业id*/
	@Excel(name = "父企业id", width = 15)
    @Schema(description = "父企业id")
    private java.lang.Long parentCompanyId;
	/**企业名*/
	@Excel(name = "企业名", width = 15)
    @Schema(description = "企业名")
    private java.lang.String companyName;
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
    /**申请退货企业id*/
    @Excel(name = "申请退货企业id", width = 15)
    @Schema(description = "申请退货企业id")
    private java.lang.Long returnCompanyId;
    /**申请退货企业名称*/
    @Excel(name = "申请退货企业名称", width = 15)
    @Schema(description = "申请退货企业名称")
    private java.lang.String returnCompanyName;
    /**出库状态：0-未出库，1-已出库*/
    @Excel(name = "出库状态：0-未出库，1-已出库", width = 15)
    @Schema(description = "出库状态：0-未出库，1-已出库")
    private java.lang.Integer outStatus;

}
