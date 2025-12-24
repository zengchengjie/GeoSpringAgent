package com.geo.agent.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

/**
 * 地理点位实体类
 */
@Data
@Entity
@Table(name = "geo_points")
public class GeoPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String type;

    @Column(name = "geom", columnDefinition = "geometry(Point,4326)")
    @JdbcTypeCode(SqlTypes.OTHER)
    private Point location;

    @Column(name = "is_public")
    private Boolean isPublic = true;

    @Column(name = "create_time")
    private LocalDateTime createTime = LocalDateTime.now();
}
