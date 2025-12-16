package com.shen.implement;

/**
 * 可识别实体接口
 * 所有需要自动生成ID的实体必须实现此接口
 */
public interface Identifiable {

    Integer getId();

    void setId(Integer id);

}
