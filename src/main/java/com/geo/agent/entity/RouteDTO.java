package com.geo.agent.entity;

import lombok.Data;
import java.util.List;

/**
 * 线路规划DTO
 */
@Data
public class RouteDTO {

    /**
     * 线路策略（最短距离/最快时间/越野偏好）
     */
    private String strategy;

    /**
     * 起点
     */
    private String start;

    /**
     * 终点
     */
    private String end;

    /**
     * 路径节点（经纬度坐标）
     */
    private List<List<Double>> nodes;

    /**
     * 总长度（公里）
     */
    private Double totalLength;
}
