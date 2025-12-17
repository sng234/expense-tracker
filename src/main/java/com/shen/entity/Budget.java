package com.shen.entity;

import com.shen.implement.Identifiable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 预算实体类
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Budget implements Identifiable {
    /**
     * 预算ID
     */
    private Integer id;
    
    /**
     * 年月
     */
    private YearMonth yearMonth;
    
    /**
     * 预算金额
     */
    private BigDecimal amount;
    
    /**
     * 已支出金额
     */
    private BigDecimal spentAmount;
    
    /**
     * 预算类别（可选）
     */
    private String category;
}