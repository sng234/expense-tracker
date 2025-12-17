package com.shen.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 支出类别枚举
 */
public enum CategoryType {
    FOOD("餐饮"),
    TRANSPORT("交通"),
    SHOPPING("购物"),
    ENTERTAINMENT("娱乐"),
    HOUSING("住房"),
    MEDICAL("医疗"),
    EDUCATION("教育"),
    OTHERS("其他");

    private final String chineseName;
    private static final Map<String, CategoryType> CHINESE_NAME_MAP =
            Arrays.stream(values())
                    .collect(Collectors.toMap(
                            CategoryType::getChineseName,
                            type -> type
                    ));

    CategoryType(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    /**
     * 根据中文名称获取枚举类型
     * @param chineseName 中文类别名称
     * @return 匹配的枚举类型，找不到时返回null
     */
    public static CategoryType fromChineseName(String chineseName) {
        return CHINESE_NAME_MAP.get(chineseName);
    }

    /**
     * 安全版获取方法（带默认值）
     * @param chineseName 中文类别名称
     * @param defaultType 找不到时的默认值
     * @return 匹配的枚举类型或默认值
     */
    public static CategoryType fromChineseNameSafe(String chineseName, CategoryType defaultType) {
        return CHINESE_NAME_MAP.getOrDefault(chineseName, defaultType);
    }
}
