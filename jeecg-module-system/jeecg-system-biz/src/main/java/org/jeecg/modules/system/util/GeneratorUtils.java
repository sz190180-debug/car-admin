package org.jeecg.modules.system.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ThreadLocalRandom;

public class GeneratorUtils {

    // 生成工单编号
    public static String generateOrderNo(String userId) {
        // 1. 时间部分：yyyyMMddHHmmss（14位）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timeStr = sdf.format(new Date());

        // 2. 随机数部分：3位（000-999），避免高并发重复
        int random = ThreadLocalRandom.current().nextInt(1000);
        String randomStr = String.format("%03d", random);

        // 3. 组合：时间+随机数+门店编号（确保门店编号为2位）
        return timeStr + randomStr + userId;
    }

}
