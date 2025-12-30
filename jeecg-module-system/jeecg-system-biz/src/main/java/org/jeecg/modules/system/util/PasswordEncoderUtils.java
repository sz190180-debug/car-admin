package org.jeecg.modules.system.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordEncoderUtils {

    /**
     * 生成加密结果和对应的tKey
     * @param password 原始密码
     * @return 返回数组，第一个元素是tKey，第二个元素是最终加密结果
     * @throws NoSuchAlgorithmException 当MD5算法不可用时抛出
     */
    public static String encodePassword(String password,String tKey) {
        try {
            return md5Encode(md5Encode(password) + tKey);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 对字符串进行MD5加密
     * @param str 待加密的字符串
     * @return 加密后的十六进制字符串
     * @throws NoSuchAlgorithmException 当MD5算法不可用时抛出
     */
    private static String md5Encode(String str) throws NoSuchAlgorithmException {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] bytes = md5.digest(str.getBytes());

        // 将字节数组转换为十六进制字符串
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xFF & b);
            if (hex.length() == 1) {
                sb.append('0');
            }
            sb.append(hex);
        }
        return sb.toString();
    }

}
