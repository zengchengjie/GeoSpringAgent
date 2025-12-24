package com.geo.agent.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.List;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {

    private final SecretKey key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 验证token并获取用户信息
     * @param token JWT令牌
     * @return 用户声明信息
     * @throws Exception 如果token无效
     */
    public Claims validateToken(String token) throws Exception {
        // 如果token带有Bearer前缀，则去掉前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 从token中获取用户名
     * @param token JWT令牌
     * @return 用户名
     * @throws Exception 如果token无效
     */
    public String getUsernameFromToken(String token) throws Exception {
        return validateToken(token).getSubject();
    }

    /**
     * 从token中获取用户权限
     * @param token JWT令牌
     * @return 权限列表
     * @throws Exception 如果token无效
     */
    @SuppressWarnings("unchecked")
    public List<String> getAuthoritiesFromToken(String token) throws Exception {
        return (List<String>) validateToken(token).get("authorities");
    }
}
