package com.shen.implement;

import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

/**
 * @Author: Insight
 * @Description: TODO
 * @Date: 2025/12/15 10:13
 * @Version: 1.0
 */
public interface JsonConvert<T extends Identifiable> {
    /**
     * JSON转换器接口
     * @param entity 实体类型
     * @return Json对象构造器
     */
    JsonObjectBuilder toJsonBuilder(T entity);

    /**
     * 将JsonObject转换为实体
     * @param jsonObject Json对象
     * @return 实体对象
     */
    T fromJsonObject(JsonObject jsonObject);

    /**
     * 获取实体类型名称(用于Json根节点)
     * @return 实体类名
     */
    String getEntityTypeName();



}
