package com.geo.agent.rag;

import com.geo.agent.entity.GeoPoint;
import com.geo.agent.repository.GeoPointRepository;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 地理信息RAG服务
 */
@Slf4j
@Service
public class GeoRAGService {

    // 暂时注释掉VectorStore依赖，避免启动时报错
    // @Autowired
    // private VectorStore vectorStore;

    @Autowired
    private GeoPointRepository geoPointRepository;

    /**
     * 根据用户查询检索相关地理信息
     *
     * @param query 用户查询内容
     * @return 相关地理信息文本
     */
    public String retrieveRelatedGeoInfo(String query) {
        log.info("检索与 '{}' 相关的地理信息", query);

        try {
            // 1. 处理"列出所有公开地理点位"这类查询
            if (query.contains("所有") && (query.contains("地理点位") || query.contains("地理点") || query.contains("点位") || query.contains("地点"))
                    && (query.contains("公开") || query.contains("开放"))) {
                // 直接从数据库查询所有公开地理点位的名称和类型，不查询geom字段（避免序列化错误）
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                
                if (geoPoints.isEmpty()) {
                    return "未找到公开的地理点位";
                }
                
                // 整合检索结果
                StringBuilder result = new StringBuilder();
                result.append("根据您的查询，找到以下公开地理点位:\n");

                for (int i = 0; i < geoPoints.size(); i++) {
                    Object[] geoPoint = geoPoints.get(i);
                    String name = (String) geoPoint[0];
                    String type = (String) geoPoint[1];
                    result.append(i + 1).append(". ")
                          .append("名称: ").append(name).append(", ")
                          .append("类型: ").append(type)
                          .append("\n");
                }

                log.info("检索完成，共找到 {} 条公开地理点位", geoPoints.size());
                return result.toString();
            }
            
            // 2. 处理"成都的越野营地有哪些？"、"越野营地有哪些？"这类查询
            if ((query.contains("成都") || query.contains("所有")) && 
                (query.contains("越野营地") || query.contains("营地") || query.contains("点位") || query.contains("地点")) && 
                (query.contains("有哪些") || query.contains("哪些") || query.contains("有什么") || query.contains("什么"))) {
                // 直接从数据库查询所有公开越野营地的名称和类型
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                
                if (geoPoints.isEmpty()) {
                    return "未找到公开的越野营地";
                }
                
                // 整合检索结果
                StringBuilder result = new StringBuilder();
                result.append("根据您的查询，找到以下公开越野营地:\n");

                for (int i = 0; i < geoPoints.size(); i++) {
                    Object[] geoPoint = geoPoints.get(i);
                    String name = (String) geoPoint[0];
                    String type = (String) geoPoint[1];
                    result.append(i + 1).append(". ")
                          .append("名称: ").append(name).append(", ")
                          .append("类型: ").append(type)
                          .append("\n");
                }

                log.info("检索完成，共找到 {} 条公开越野营地", geoPoints.size());
                return result.toString();
            }
            
            // 3. 处理"成都有多少个越野营地？"这类查询
            if ((query.contains("成都") || query.contains("所有")) && 
                (query.contains("越野营地") || query.contains("营地")) && 
                (query.contains("多少") || query.contains("数量") || query.contains("个数"))) {
                // 直接从数据库查询所有公开越野营地的数量
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                int count = geoPoints.size();
                
                return "根据您的查询，成都共有 " + count + " 个公开越野营地";
            }
            
            // 4. 处理"熊猫基地越野营地的类型是什么？"这类查询
            if (query.contains("类型") && query.contains("是什么")) {
                // 提取点位名称（假设查询格式为"XXX的类型是什么？"）
                String pointName = query.substring(0, query.indexOf("的类型是什么")).trim();
                // 直接从数据库查询该点位的类型
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                
                for (Object[] geoPoint : geoPoints) {
                    String name = (String) geoPoint[0];
                    String type = (String) geoPoint[1];
                    if (name.contains(pointName)) {
                        return pointName + " 的类型是 " + type;
                    }
                }
                
                return "未找到名称包含 '" + pointName + "' 的公开点位";
            }
            
            // 5. 处理"龙泉山越野营地是否对普通用户开放？"这类查询
            if (query.contains("是否") && (query.contains("开放") || query.contains("公开") || query.contains("对普通用户"))) {
                // 提取点位名称（假设查询格式为"XXX是否对普通用户开放？"或"XXX是否公开？"）
                String pointName = query.substring(0, query.indexOf("是否")).trim();
                // 直接从数据库查询所有公开点位，检查是否包含该点位
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                
                for (Object[] geoPoint : geoPoints) {
                    String name = (String) geoPoint[0];
                    if (name.contains(pointName)) {
                        return name + " 对普通用户开放";
                    }
                }
                
                return pointName + " 不对普通用户开放";
            }
            
            // 6. 处理"查找名称包含XXX的地理点位"这类查询
            if ((query.contains("查找") || query.contains("搜索") || query.contains("包含")) && query.contains("名称")) {
                // 提取关键词（假设查询格式为"查找名称包含XXX的地理点位"）
                String keyword = "";
                if (query.contains("包含")) {
                    keyword = query.substring(query.indexOf("包含") + 2, query.indexOf("的")).trim();
                } else if (query.contains("查找") || query.contains("搜索")) {
                    keyword = query.substring(query.lastIndexOf("查找") + 2).trim()
                                .replace("的地理点位", "")
                                .replace("的点位", "")
                                .replace("的地点", "")
                                .trim();
                }
                
                // 直接从数据库查询名称包含关键词的公开点位
                List<Object[]> geoPoints = geoPointRepository.findNameAndTypeByIsPublic(true);
                List<Object[]> filteredPoints = new ArrayList<>();
                
                for (Object[] geoPoint : geoPoints) {
                    String name = (String) geoPoint[0];
                    if (name.contains(keyword)) {
                        filteredPoints.add(geoPoint);
                    }
                }
                
                if (filteredPoints.isEmpty()) {
                    return "未找到名称包含 '" + keyword + "' 的公开点位";
                }
                
                // 整合检索结果
                StringBuilder result = new StringBuilder();
                result.append("根据您的查询，找到以下名称包含 '" + keyword + "' 的公开点位:\n");

                for (int i = 0; i < filteredPoints.size(); i++) {
                    Object[] geoPoint = filteredPoints.get(i);
                    String name = (String) geoPoint[0];
                    String type = (String) geoPoint[1];
                    result.append(i + 1).append(". ")
                          .append("名称: ").append(name).append(", ")
                          .append("类型: ").append(type)
                          .append("\n");
                }

                log.info("检索完成，共找到 {} 条名称包含 '{}' 的公开点位", filteredPoints.size(), keyword);
                return result.toString();
            }
            
            // 7. 默认处理：返回空上下文，让大模型直接回答
            return "";
            
            // 等待VectorStore配置完成后，取消下面代码的注释
            /*
            // 从向量库中检索相似内容
            List<Document> documents = vectorStore.similaritySearch(query);

            // 整合检索结果
            StringBuilder result = new StringBuilder();
            result.append("根据您的查询，找到以下相关信息:\n");

            for (int i = 0; i < documents.size(); i++) {
                Document doc = documents.get(i);
                result.append(i + 1).append(". ").append(doc.getText()).append("\n");
            }

            log.info("检索完成，共找到 {} 条相关信息", documents.size());
            return result.toString();
            */
        } catch (Exception e) {
            log.error("地理信息检索失败", e);
            return "信息检索失败，请稍后重试";
        }
    }

    /**
     * 初始化地理点位数据到向量库
     */
    public void initializeGeoData() {
        log.info("开始初始化地理点位数据");

        try {
            // 暂时留空，等待VectorStore配置完成后再实现
            log.info("地理点位数据初始化功能正在准备中...");
            
            /* 等待VectorStore配置完成后，取消下面代码的注释
            // 清空现有数据
            vectorStore.delete(List.of());

            // 查询所有公开点位
            List<GeoPoint> geoPoints = geoPointRepository.findByIsPublic(true);

            // 转换为向量文档
            List<Document> documents = geoPoints.stream().map(geoPoint -> {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("id", geoPoint.getId());
                metadata.put("name", geoPoint.getName());
                metadata.put("type", geoPoint.getType());
                metadata.put("isPublic", geoPoint.getIsPublic());
                metadata.put("location", geoPoint.getLocation().toString());

                Document document = new Document(
                        "名称: " + geoPoint.getName() +
                                ", 类型: " + geoPoint.getType() +
                                ", 位置: " + geoPoint.getLocation().toString(),
                        metadata
                );
                return document;
            }).collect(Collectors.toList());

            // 存储到向量库
            vectorStore.add(documents);

            log.info("地理点位数据初始化完成，共处理 {} 条记录", documents.size());
            */
        } catch (Exception e) {
            log.error("地理点位数据初始化失败", e);
        }
    }

    /**
     * 添加新的地理点位
     *
     * @param name 名称
     * @param type 类型
     * @param lat  纬度
     * @param lon  经度
     */
    public void addGeoPoint(String name, String type, double lat, double lon) {
        try {
            GeoPoint point = new GeoPoint();
            point.setName(name);
            point.setType(type);
            point.setIsPublic(true);

            GeometryFactory geometryFactory = new GeometryFactory();
            Point location = geometryFactory.createPoint(new Coordinate(lon, lat));
            point.setLocation(location);

            geoPointRepository.save(point);

            // 同步到向量库的功能暂时注释掉
            log.info("成功添加地理点位: {}", name);
            
            /* 等待VectorStore配置完成后，取消下面代码的注释
            // 同步到向量库
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("id", point.getId());
            metadata.put("name", point.getName());
            metadata.put("type", point.getType());
            metadata.put("isPublic", point.getIsPublic());
            metadata.put("location", point.getLocation().toString());

            Document document = new Document(
                    "名称: " + point.getName() +
                            ", 类型: " + point.getType() +
                            ", 位置: " + point.getLocation().toString(),
                    metadata
            );

            vectorStore.add(List.of(document));

            log.info("成功添加地理点位到向量库: {}", name);
            */
        } catch (Exception e) {
            log.error("添加地理点位失败", e);
        }
    }

    /**
     * 构建带有地理信息上下文的Prompt
     *
     * @param userQuery 用户查询
     * @return 包含地理信息上下文的Prompt
     */
    public Prompt buildGeoPromptWithContext(String userQuery) {
        // 检索相关地理信息
        String relatedGeoInfo = retrieveRelatedGeoInfo(userQuery);

        // 构建系统提示词
        String systemPromptText = """
                您是一个专业的地理信息助手，能够帮助用户解答各种地理相关问题。
                以下是与用户查询相关的地理信息，请结合这些信息为用户提供准确的回答:
                
                {related_geo_info}
                
                请注意:
                1. 回应付简洁明了，重点突出
                2. 如相关信息不足，请告知用户
                3. 不要编造不存在的信息
                """;

        Map<String, Object> systemPromptParams = new HashMap<>();
        systemPromptParams.put("related_geo_info", relatedGeoInfo);

        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemPromptText);
        var systemMessage = systemPromptTemplate.createMessage(systemPromptParams);

        // 构建用户提示词
        var userMessage = new UserMessage(userQuery);

        return new Prompt(List.of(systemMessage, userMessage));
    }
}