package org.jeecg.modules.system.dto.rsp;

import lombok.Data;

@Data
public class GpsInfo {

    /**
     * 经度
     */
    private String lon;

    /**
     * 纬度
     */
    private String lat;

}
