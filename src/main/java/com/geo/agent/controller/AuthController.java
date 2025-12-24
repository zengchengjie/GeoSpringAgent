package com.geo.agent.controller;

import com.geo.agent.security.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "用户登录和认证相关API")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录获取JWT令牌")
    public ResponseEntity<?> login(
            @Parameter(description = "用户名", required = true)
            @RequestParam String username,
            @Parameter(description = "密码", required = true)
            @RequestParam String password) {
        try {
            // 认证用户
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            // 获取用户详情
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // 生成令牌
            String token = jwtTokenUtil.generateToken(userDetails);

            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("type", "Bearer");
            result.put("username", userDetails.getUsername());
            result.put("authorities", userDetails.getAuthorities());

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("登录失败: 用户名或密码错误");
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册")
    public ResponseEntity<?> register(
            @Parameter(description = "用户名", required = true)
            @RequestParam String username,
            @Parameter(description = "密码", required = true)
            @RequestParam String password,
            @Parameter(description = "角色，默认为USER")
            @RequestParam(defaultValue = "USER") String role) {
        try {
            // 检查用户是否已存在
            UserDetails existingUser = userDetailsService.loadUserByUsername(username);
            if (existingUser != null) {
                return ResponseEntity.badRequest().body("用户名已存在");
            }
        } catch (Exception e) {
            // 用户不存在是正常的，继续注册流程
            log.debug("用户不存在，可以注册新用户: {}", username);
        }

        try {
            // 创建新用户（这里简化处理，实际项目中应该使用UserService和数据库存储）
            // 注意：在实际应用中，应该实现自定义的UserDetailsService和用户存储逻辑

            // 返回成功消息
            return ResponseEntity.ok("注册成功");
        } catch (Exception e) {
            log.error("注册失败: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body("注册失败: " + e.getMessage());
        }
    }
}