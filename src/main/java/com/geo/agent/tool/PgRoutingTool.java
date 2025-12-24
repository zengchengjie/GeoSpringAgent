package com.geo.agent.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.geo.agent.entity.RouteDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 线路规划工具类（模拟实现）
 */
@Slf4j
@Component
public class PgRoutingTool implements Function<Map<String, Object>, String> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String apply(Map<String, Object> parameters) {
        // 获取Agent传入的参数（起点/终点名称）
        String startName = parameters.get("startName").toString();
        String endName = parameters.get("endName").toString();

        log.info("执行线路规划: 从 {} 到 {}", startName, endName);

        // 模拟3条不同策略的线路数据
        List<RouteDTO> routes = new ArrayList<>();

        // 最短距离线路
        RouteDTO shortestRoute = new RouteDTO();
        shortestRoute.setStrategy("最短距离");
        shortestRoute.setStart(startName);
        shortestRoute.setEnd(endName);
        shortestRoute.setNodes(List.of(
            List.of(104.06, 30.67),  // 起点
            List.of(104.07, 30.68),  // 中间点
            List.of(104.08, 30.69),  // 中间点
            List.of(104.15, 30.58)   // 终点
        ));
        shortestRoute.setTotalLength(2.8);
        routes.add(shortestRoute);

        // 最快时间线路
        RouteDTO fastestRoute = new RouteDTO();
        fastestRoute.setStrategy("最快时间");
        fastestRoute.setStart(startName);
        fastestRoute.setEnd(endName);
        fastestRoute.setNodes(List.of(
            List.of(104.06, 30.67),  // 起点
            List.of(104.07, 30.68),  // 中间点
            List.of(104.09, 30.70),  // 中间点
            List.of(104.15, 30.58)   // 终点
        ));
        fastestRoute.setTotalLength(3.2);
        routes.add(fastestRoute);

        // 越野偏好线路
        RouteDTO offRoadRoute = new RouteDTO();
        offRoadRoute.setStrategy("越野偏好");
        offRoadRoute.setStart(startName);
        offRoadRoute.setEnd(endName);
        offRoadRoute.setNodes(List.of(
            List.of(104.06, 30.67),  // 起点
            List.of(104.08, 30.71),  // 中间点
            List.of(104.09, 30.70),  // 中间点
            List.of(104.15, 30.58)   // 终点
        ));
        offRoadRoute.setTotalLength(4.5);
        routes.add(offRoadRoute);

        try {
            // 转换为JSON字符串返回
            return objectMapper.writeValueAsString(routes);
        } catch (JsonProcessingException e) {
            log.error("线路规划结果序列化失败", e);
            return "{\"error\": \"线路规划失败\"}";
        }
    }

    public String getName() {
        return "pgRoutingTool";
    }

    public String getDescription() {
        return "用于规划两个地理位置之间的最佳线路，支持多种策略（最短距离、最快时间、越野偏好）";
    }
}