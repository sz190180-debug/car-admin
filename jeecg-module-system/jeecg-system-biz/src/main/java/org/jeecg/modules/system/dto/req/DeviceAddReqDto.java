package org.jeecg.modules.system.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 设备表
 * @Author: jeecg-boot
 * @Date:   2025-10-15
 * @Version: V1.0
 */
@Data
public class DeviceAddReqDto implements Serializable {
    private static final long serialVersionUID = 1L;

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
    /**序号前缀*/
    @Excel(name = "序号前缀", width = 15)
    @Schema(description = "序号前缀")
    private String seqPrefix;
}
