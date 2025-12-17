package com.shen.entity;

import com.shen.enums.CategoryType;
import com.shen.implement.Identifiable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 费用实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Expense implements Identifiable {
    /**
     * 费用ID
     */
    private Integer id;
    /**
     * 时间
     */
    private LocalDate date;
    /**
     * 描述
     */
    private String description;

    /**
     * 金额
     */
    private String  amount;

    /**
     * 支持类别
     */
    private CategoryType category;



}
