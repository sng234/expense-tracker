package com.shen.convert;

import com.shen.entity.Budget;
import com.shen.implement.JsonConvert;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * 预算实体转换类
 */
public class BudgetConvert implements JsonConvert<Budget> {
    @Override
    public JsonObjectBuilder toJsonBuilder(Budget entity) {
        return Json.createObjectBuilder()
                .add("id", entity.getId())
                .add("yearMonth", entity.getYearMonth().toString())
                .add("amount", entity.getAmount().toString())
                .add("spentAmount", entity.getSpentAmount().toString())
                .add("category", entity.getCategory() != null ? entity.getCategory() : "");
    }

    @Override
    public Budget fromJsonObject(JsonObject jsonObject) {
        String category = jsonObject.getString("category");
        if (category.isEmpty()) {
            category = null;
        }
        
        return Budget.builder()
                .id(jsonObject.getInt("id"))
                .yearMonth(YearMonth.parse(jsonObject.getString("yearMonth")))
                .amount(new BigDecimal(jsonObject.getString("amount")))
                .spentAmount(new BigDecimal(jsonObject.getString("spentAmount")))
                .category(category)
                .build();
    }

    @Override
    public String getEntityTypeName() {
        return "budget";
    }
}