package com.shen.entity;

import com.shen.implement.Identifiable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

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
    private BigDecimal amount;



}
