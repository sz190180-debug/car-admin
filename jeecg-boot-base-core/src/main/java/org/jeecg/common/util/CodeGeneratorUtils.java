package org.jeecg.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * IP地址
 * 
 * @Author scott
 * @email jeecgos@163.com
 * @Date 2019年01月14日
 */
public class CodeGeneratorUtils {
	private static Logger logger = LoggerFactory.getLogger(CodeGeneratorUtils.class);

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // 去除了易混淆字符

    /**
     * 自定义进制 (0-9, A-Z, a-z)，共 62 个字符
     * 去掉了容易混淆的字符 o, O, l, I
     */
    private static final char[] CHARS = new char[]{
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K', 'L', 'M', 'N', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'm', 'n', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
    };

    /**
     * 进制长度
     */
    private static final int RADIX = CHARS.length;

    /**
     * 基于手机号生成邀请码（基础哈希版本）
     */
    public static String generateFromPhone(String phoneNumber, int length) {
        try {
            // 1. 使用 MD5 对手机号进行哈希，得到一个16字节的数组
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(phoneNumber.getBytes());

            // 2. 将 MD5 字节数组转换为一个大整数
            //    为了处理负数，我们使用 long 来存储每个字节的无符号值
            long num = 0;
            for (int i = 0; i < 8; i++) { // 使用前8个字节来生成一个64位整数
                num |= ((long) (md5Bytes[i] & 0xff)) << (8 * i);
                num = Math.abs(num);
            }

            // 3. 将大整数转换为 62 进制
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < length; i++) {
                // 取余得到索引
                long index = num % RADIX;
                // 将索引对应的字符拼接到结果中
                sb.append(CHARS[(int) index]);
                // 更新 num 为除以进制后的商
                num = num / RADIX;
            }

            // 由于是从低位到高位拼接的，所以需要反转得到最终结果
            return sb.reverse().toString();

        } catch (NoSuchAlgorithmException e) {
            // 实际项目中应使用日志记录
            e.printStackTrace();
            // 如果哈希算法不可用，可以抛出运行时异常或返回一个错误码
            throw new RuntimeException("生成邀请码失败", e);
        }
    }

}
