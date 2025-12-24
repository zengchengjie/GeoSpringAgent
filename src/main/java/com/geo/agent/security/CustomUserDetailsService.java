package com.geo.agent.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

/**
 * 自定义用户详情服务
 * 注意：这是一个简化实现，实际项目中应该从数据库加载用户信息
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    
    private List<User> MOCK_USERS;

    public CustomUserDetailsService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    @PostConstruct
    public void init() {
        // 模拟用户数据（实际项目中应该从数据库加载）
        MOCK_USERS = Arrays.asList(
                // 普通用户
                new User("user", passwordEncoder.encode("password"), 
                        Arrays.asList(new SimpleGrantedAuthority("ROLE_USER"))),
                // 管理员
                new User("admin", passwordEncoder.encode("password"), 
                        Arrays.asList(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER")))
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return MOCK_USERS.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
    }
}