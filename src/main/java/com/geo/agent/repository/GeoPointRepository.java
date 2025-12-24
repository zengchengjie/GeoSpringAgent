package com.geo.agent.repository;

import com.geo.agent.entity.GeoPoint;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 地理点位数据访问层
 */
@Repository
public interface GeoPointRepository extends JpaRepository<GeoPoint, Long> {

    /**
     * 根据点位类型查询公开点位
     * @param type 点位类型
     * @return 点位列表
     */
    List<GeoPoint> findByTypeAndIsPublicTrue(String type);

    /**
     * 查询指定范围内的点位（公开）
     * @param point 中心点
     * @param distance 距离（单位：米）
     * @return 点位列表
     */
    @Query(value = "SELECT * FROM geo_points p WHERE p.is_public = true AND ST_DWithin(p.geom, :point, :distance)", nativeQuery = true)
    List<GeoPoint> findPublicPointsWithinDistance(@Param("point") Point point, @Param("distance") double distance);

    /**
     * 查询指定范围内的所有点位（管理员权限）
     * @param point 中心点
     * @param distance 距离（单位：米）
     * @return 点位列表
     */
    @Query(value = "SELECT * FROM geo_points p WHERE ST_DWithin(p.geom, :point, :distance)", nativeQuery = true)
    List<GeoPoint> findAllPointsWithinDistance(@Param("point") Point point, @Param("distance") double distance);

    /**
     * 根据名称查询点位（公开）
     * @param name 点位名称（模糊匹配）
     * @return 点位列表
     */
    List<GeoPoint> findByNameContainingAndIsPublicTrue(String name);

    /**
     * 根据名称查询所有点位（管理员权限）
     * @param name 点位名称（模糊匹配）
     * @return 点位列表
     */
    List<GeoPoint> findByNameContaining(String name);
    
    /**
     * 查询所有公开点位
     * @param isPublic 是否公开
     * @return 点位列表
     */
    List<GeoPoint> findByIsPublic(Boolean isPublic);
    
    /**
     * 查询所有公开点位的名称和类型，不包含geom字段（避免序列化错误）
     * @param isPublic 是否公开
     * @return 包含名称和类型的Object[]数组列表
     */
    @Query(value = "SELECT p.name, p.type FROM GeoPoint p WHERE p.isPublic = ?1", nativeQuery = false)
    List<Object[]> findNameAndTypeByIsPublic(Boolean isPublic);
}