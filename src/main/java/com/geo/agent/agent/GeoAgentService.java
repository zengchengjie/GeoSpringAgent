package com.geo.agent.agent;

import com.geo.agent.rag.GeoRAGService;
import com.geo.agent.tool.PgRoutingTool;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 地理数据智能Agent服务
 */
@Slf4j
@Service
public class GeoAgentService {

    private final ChatClient chatClient;
    private final GeoRAGService geoRAGService;
    private final PgRoutingTool pgRoutingTool;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.dashscope.chat.options.model:qwen-plus}")
    private String chatModel;

    @Autowired
    public GeoAgentService(ChatClient.Builder chatClientBuilder, 
                          GeoRAGService geoRAGService, 
                          PgRoutingTool pgRoutingTool) {
        this.geoRAGService = geoRAGService;
        this.pgRoutingTool = pgRoutingTool;
        this.objectMapper = new ObjectMapper();

        this.chatClient = chatClientBuilder
                .defaultSystem("你是一个地理数据智能助手，能够帮助用户查询地理信息、规划线路。请根据用户问题，提供准确、有用的回答。")
                .build();
    }

    /**
     * 处理用户查询
     * @param query 用户查询
     * @return 回答
     */
    public String processQuery(String query) {
        log.info("处理用户查询: {}", query);

        // 检查用户权限
        boolean isAdmin = checkAdminPermission();

        // 判断查询类型
        if (isRoutePlanningQuery(query)) {
            // 线路规划查询
            return handleRoutePlanningQuery(query, isAdmin);
        } else {
            // 地理信息查询
            return handleGeoInfoQuery(query, isAdmin);
        }
    }

    /**
     * 判断是否为线路规划查询
     */
    private boolean isRoutePlanningQuery(String query) {
        return query.contains("规划") || query.contains("路线") || query.contains("路径") || 
               query.contains("导航") || query.contains("从...到...");
    }

    /**
     * 处理线路规划查询
     */
    private String handleRoutePlanningQuery(String query, boolean isAdmin) {
        // 使用ChatClient处理查询，它会自动判断是否需要调用工具
        String response = chatClient.prompt()
                .user(query)
                .call()
                .content();

        return response;
    }

    /**
     * 处理地理信息查询
     */
    private String handleGeoInfoQuery(String query, boolean isAdmin) {
        // 先进行语义检索
        String contextInfo = geoRAGService.retrieveRelatedGeoInfo(query);

        // 使用ChatClient生成回答
        String response = chatClient.prompt()
                .user(query + "\n\n参考信息:\n" + contextInfo)
                .call()
                .content();

        return response;
    }

    /**
     * 流式处理用户查询
     * @param query 用户查询
     * @return SSE Emitter
     */
    public SseEmitter processQueryStream(String query) {
        log.info("流式处理用户查询: {}", query);
        
        // 创建SSE发射器，设置超时时间
        SseEmitter emitter = new SseEmitter(30000L); // 30秒超时
        
        // 使用异步线程处理
        new Thread(() -> {
            try {
                // 检查用户权限
                boolean isAdmin = checkAdminPermission();
                
                // 判断查询类型
                if (isRoutePlanningQuery(query)) {
                    // 线路规划查询
                    handleRoutePlanningQueryStream(query, isAdmin, emitter);
                } else {
                    // 地理信息查询
                    handleGeoInfoQueryStream(query, isAdmin, emitter);
                }
            } catch (Exception e) {
                log.error("流式处理查询失败: {}", e.getMessage(), e);
                try {
                    emitter.send(SseEmitter.event().data("处理查询失败: " + e.getMessage()));
                    emitter.complete();
                } catch (Exception ex) {
                    log.error("发送错误消息失败", ex);
                    emitter.completeWithError(ex);
                }
            }
        }).start();
        
        return emitter;
    }
    
    /**
     * 流式处理线路规划查询
     */
    private void handleRoutePlanningQueryStream(String query, boolean isAdmin, SseEmitter emitter) {
        try {
            log.info("开始处理线路规划查询: {}", query);
            // 使用ChatClient流式处理查询
            Flux<String> stream = chatClient.prompt()
                    .user(query)
                    .stream()
                    .content();
            
            // 订阅流并发送数据
            stream.subscribe(
                chunk -> {
                    try {
                        log.debug("发送流式数据块: {}", chunk);
                        // 使用SseEmitter的event()方法来发送数据，确保SSE格式正确
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (Exception e) {
                        log.error("发送流式数据失败", e);
                    }
                },
                error -> {
                    log.error("流式处理出错", error);
                    try {
                        emitter.send(SseEmitter.event().data("[ERROR]"));
                    } catch (Exception ex) {
                        log.error("发送错误标记失败", ex);
                    }
                    emitter.completeWithError(error);
                },
                () -> {
                    try {
                        log.info("流式处理完成");
                        // 发送结束标记
                        emitter.send(SseEmitter.event().data("[DONE]"));
                        emitter.complete();
                    } catch (Exception e) {
                        log.error("发送结束标记失败", e);
                        emitter.completeWithError(e);
                    }
                }
            );
        } catch (Exception e) {
            log.error("流式处理线路规划查询失败", e);
            emitter.completeWithError(e);
        }
    }
    
    /**
     * 流式处理地理信息查询
     */
    private void handleGeoInfoQueryStream(String query, boolean isAdmin, SseEmitter emitter) {
        try {
            log.info("开始处理地理信息查询: {}", query);
            // 先进行语义检索
            String contextInfo = geoRAGService.retrieveRelatedGeoInfo(query);
            log.info("检索到的上下文信息: {}", contextInfo);
            
            // 使用ChatClient流式生成回答
            Flux<String> stream = chatClient.prompt()
                    .user(query + "\n\n参考信息:\n" + contextInfo)
                    .stream()
                    .content();
            
            // 订阅流并发送数据
            stream.subscribe(
                chunk -> {
                    try {
                        log.debug("发送流式数据块: {}", chunk);
                        // 使用SseEmitter的event()方法来发送数据，确保SSE格式正确
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (Exception e) {
                        log.error("发送流式数据失败", e);
                    }
                },
                error -> {
                    log.error("流式处理出错", error);
                    try {
                        emitter.send(SseEmitter.event().data("[ERROR]"));
                    } catch (Exception ex) {
                        log.error("发送错误标记失败", ex);
                    }
                    emitter.completeWithError(error);
                },
                () -> {
                    try {
                        log.info("流式处理完成");
                        // 发送结束标记
                        emitter.send(SseEmitter.event().data("[DONE]"));
                        emitter.complete();
                    } catch (Exception e) {
                        log.error("发送结束标记失败", e);
                        emitter.completeWithError(e);
                    }
                }
            );
        } catch (Exception e) {
            log.error("流式处理地理信息查询失败", e);
            emitter.completeWithError(e);
        }
    }

    /**
     * 检查管理员权限
     */
    private boolean checkAdminPermission() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            return authentication.getAuthorities().stream()
                    .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
        }
        return false;
    }
}