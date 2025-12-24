
package com.geo.agent.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 加密 "password"
        String passwordEncoded = encoder.encode("password");
        System.out.println("加密后的 'password': " + passwordEncoded);

        // 验证 "password" 是否匹配当前代码中的加密值
        String currentEncoded = "$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.";
        boolean matches = encoder.matches("password", currentEncoded);
        System.out.println("'password' 是否匹配当前加密值: " + matches);

        // 验证 "secret" 是否匹配当前代码中的加密值
        matches = encoder.matches("secret", currentEncoded);
        System.out.println("'secret' 是否匹配当前加密值: " + matches);

        // 验证 "admin" 是否匹配当前代码中的加密值
        matches = encoder.matches("admin", currentEncoded);
        System.out.println("'admin' 是否匹配当前加密值: " + matches);
    }
}
