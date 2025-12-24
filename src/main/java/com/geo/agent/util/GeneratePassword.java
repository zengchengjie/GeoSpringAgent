
package com.geo.agent.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成 "password" 的加密值
        String passwordEncoded = encoder.encode("password");
        System.out.println("加密后的 'password': " + passwordEncoded);

        // 验证加密值是否正确
        boolean matches = encoder.matches("password", passwordEncoded);
        System.out.println("验证 'password' 是否匹配: " + matches);
    }
}
