package com.shen.convert;

import com.shen.entity.Expense;

import com.shen.enums.CategoryType;
import com.shen.implement.JsonConvert;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;


import java.time.LocalDate;
import java.util.Locale;

/**
 * 实体转换类
 */

public class ExpenseConvert implements JsonConvert<Expense> {
    @Override
    public JsonObjectBuilder toJsonBuilder(Expense entity) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("id",entity.getId())
                .add("date",entity.getDate().toString())
                .add("description",entity.getDescription())
                .add("amount",entity.getAmount());
        
        // Add category only if it's not null
        if (entity.getCategory() != null) {
            builder.add("category", entity.getCategory().getChineseName());
        }
        
        return builder;
    }    @Override
    public Expense fromJsonObject(JsonObject jsonObject) {
        // Check if category field exists in JSON object
        CategoryType category = null;
        if (jsonObject.containsKey("category")) {
            category = CategoryType.fromChineseName(jsonObject.getString("category"));
        }
        
        return Expense.builder()
                .id(jsonObject.getInt("id"))
                .date(LocalDate.parse(jsonObject.getString("date")))
                .description(jsonObject.getString("description"))
                .amount(jsonObject.getString("amount"))
                .category(category)
                .build();
    }
    @Override
    public String getEntityTypeName() {
        return "expense";
    }
}
