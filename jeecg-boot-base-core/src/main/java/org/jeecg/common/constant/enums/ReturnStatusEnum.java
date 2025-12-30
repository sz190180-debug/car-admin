package org.jeecg.common.constant.enums;

/**
 * 用户类型
 * @date 2025-08-26
 * @author scott
 */
public enum ReturnStatusEnum {

    NO_RETURN("未退货", 0),
    RETURN("退货申请中", 1),
    RETURN_OK("退货完成", 2),
    ;


    private final String name;
    private final int level;

    ReturnStatusEnum(String name, int level) {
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