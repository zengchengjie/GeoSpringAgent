package com.geo.agent.controller;

import com.geo.agent.agent.GeoAgentService;
import com.geo.agent.entity.GeoPoint;
import com.geo.agent.rag.GeoRAGService;
import com.geo.agent.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 地理智能Agent控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
public class GeoAgentController {

    @Autowired
    private GeoAgentService geoAgentService;

    @Autowired
    private GeoRAGService geoRAGService;
    
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 智能问答接口
     */
    @PostMapping("/chat")
    @Operation(summary = "智能问答", description = "与地理数据智能Agent进行对话")
    public ResponseEntity<String> chat(
            @Parameter(description = "用户问题", required = true)
            @RequestBody String query) {
        try {
            String response = geoAgentService.processQuery(query);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("处理查询失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("处理查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 智能问答流式接口
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @CrossOrigin(origins = {"http://localhost:8081", "http://localhost:8082"}, allowCredentials = "true")
    @Operation(summary = "智能问答流式接口", description = "与地理数据智能Agent进行流式对话")
    public SseEmitter chatStream(
            @Parameter(description = "用户问题", required = true)
            @RequestParam String query,
            @Parameter(description = "认证令牌", required = false)
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Parameter(description = "URL参数中的token", required = false)
            @RequestParam(value = "token", required = false) String urlToken) {
        try {
            log.info("收到流式聊天请求: query={}, authorization={}, urlToken={}", query, authorization, urlToken);
            // 从Authorization header或URL参数中提取token
            String token = null;
            log.info("Authorization header: {}", authorization);
            if (authorization != null && authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
                log.info("从Authorization header提取token: {}", token);
            } else if (urlToken != null) {
                token = urlToken;
                log.info("从URL参数提取token: {}", token);
            }
            
            // 验证token
            if (token != null) {
                Claims claims = jwtUtil.validateToken(token);
                String username = claims.getSubject();
                
                @SuppressWarnings("unchecked")
                List<String> authorities = (List<String>) claims.get("authorities");
                
                // 创建认证对象
                Authentication auth = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities.stream()
                                .map(SimpleGrantedAuthority::new)
                                .collect(Collectors.toList())
                );
                
                // 设置到Security上下文
                SecurityContextHolder.getContext().setAuthentication(auth);
                
                log.info("用户 {} 发起流式查询: {}", username, query);
            } else {
                log.info("匿名用户发起流式查询: {}", query);
            }
            
            SseEmitter emitter = geoAgentService.processQueryStream(query);
            log.info("流式查询处理完成，返回SseEmitter");
            return emitter;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.error("JWT已过期: {}", e.getMessage());
            // JWT过期，创建一个特殊的SseEmitter返回错误信息
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event().data("JWT_EXPIRED")); // 特殊标记
                emitter.complete();
            } catch (Exception ex) {
                emitter.completeWithError(ex);
            }
            return emitter;
        } catch (Exception e) {
            log.error("流式处理查询失败: {}", e.getMessage(), e);
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event().data("认证失败或处理查询出错: " + e.getMessage()));
                emitter.complete();
            } catch (Exception ex) {
                emitter.completeWithError(ex);
            }
            return emitter;
        }
    }

    /**
     * 语义检索地理点位
     */
    @GetMapping("/search")
    @Operation(summary = "语义检索地理点位", description = "根据文本内容语义检索相关的地理点位")
    public ResponseEntity<String> search(
            @Parameter(description = "查询内容", required = true)
            @RequestParam String query,
            @Parameter(description = "返回结果数量，默认5")
            @RequestParam(defaultValue = "5") int topK) {
        try {
            String results = geoRAGService.retrieveRelatedGeoInfo(query);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("语义检索失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 地理范围检索
     */
    @GetMapping("/search/location")
    @Operation(summary = "地理范围检索", description = "根据中心点和半径检索范围内的地理点位")
    public ResponseEntity<String> searchByLocation(
            @Parameter(description = "中心点经度", required = true)
            @RequestParam double longitude,
            @Parameter(description = "中心点纬度", required = true)
            @RequestParam double latitude,
            @Parameter(description = "搜索半径（公里）", required = true)
            @RequestParam double distanceKm) {
        try {
            // 这里暂时返回一个占位符响应
            String results = "地理范围检索功能正在开发中...";
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("地理范围检索失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 管理员语义检索
     */
    @GetMapping("/admin/search")
    @Operation(summary = "管理员语义检索", description = "管理员权限的语义检索，可以检索所有点位")
    public ResponseEntity<String> adminSearch(
            @Parameter(description = "查询内容", required = true)
            @RequestParam String query,
            @Parameter(description = "返回结果数量，默认5")
            @RequestParam(defaultValue = "5") int topK) {
        try {
            String results = geoRAGService.retrieveRelatedGeoInfo(query);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("管理员语义检索失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 管理员地理范围检索
     */
    @GetMapping("/admin/search/location")
    @Operation(summary = "管理员地理范围检索", description = "管理员权限的地理范围检索，可以检索所有点位")
    public ResponseEntity<String> adminSearchByLocation(
            @Parameter(description = "中心点经度", required = true)
            @RequestParam double longitude,
            @Parameter(description = "中心点纬度", required = true)
            @RequestParam double latitude,
            @Parameter(description = "搜索半径（公里）", required = true)
            @RequestParam double distanceKm) {
        try {
            // 这里暂时返回一个占位符响应
            String results = "管理员地理范围检索功能正在开发中...";
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("管理员地理范围检索失败: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}