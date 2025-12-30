package org.jeecg.common.constant.enums;

import java.util.Arrays;
import java.util.List;

/**
 * 用户类型
 * @date 2025-08-26
 * @author scott
 */
public enum UserTypeEnum {

    SUPER_ADMIN("超管", 1),
    COMPANY("企业", 2),
    AGENT_COMPANY("服务网点", 3),
    USER("客户", 4),
    ;


    private final String name;
    private final int level;

    UserTypeEnum(String name, int level) {
        this.name = name;
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }


}