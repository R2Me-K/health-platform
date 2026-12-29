package com.health.healthplatform.util;

import cn.hutool.crypto.digest.DigestUtil;

/**
 * 密码加密工具类
 * 使用MD5加密（生产环境建议使用BCrypt或更安全的加密方式）
 */
public class PasswordUtil {
    
    private static final String SALT = "health_platform_2024";
    
    /**
     * 加密密码
     */
    public static String encode(String password) {
        // 使用MD5加盐加密
        return DigestUtil.md5Hex(password + SALT);
    }
    
    /**
     * 验证密码
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        try {
            String encoded = encode(rawPassword);
            return encoded.equals(encodedPassword);
        } catch (Exception e) {
            return false;
        }
    }
}
