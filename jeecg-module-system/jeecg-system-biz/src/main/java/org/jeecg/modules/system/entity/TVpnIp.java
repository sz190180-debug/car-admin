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
 * @Description: vpn IP分配表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Data
@TableName("t_vpn_ip")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="vpn IP分配表")
public class TVpnIp implements Serializable {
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
	/**ip地址*/
	@Excel(name = "ip地址", width = 15)
    @Schema(description = "ip地址")
    private java.lang.String ip;
    /**ip地址*/
    @Excel(name = "ip地址网关", width = 15)
    @Schema(description = "ip地址网关")
    private java.lang.String ipGateway;
	/**是否启用：0未启用，1启用*/
	@Excel(name = "是否启用：0未启用，1启用", width = 15)
    @Schema(description = "是否启用：0未启用，1启用")
    private java.lang.Integer enableStatus;
}
