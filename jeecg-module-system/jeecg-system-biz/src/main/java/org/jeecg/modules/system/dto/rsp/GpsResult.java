package org.jeecg.modules.system.dto.rsp;

import lombok.Data;

@Data
public class GpsResult {

    private Integer status;
    private String message;
    private GpsInfo data;


}
