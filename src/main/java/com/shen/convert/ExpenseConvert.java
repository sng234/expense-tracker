package com.shen.convert;

import com.shen.entity.Expense;
import com.shen.implement.JsonConvert;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 实体转换类
 */

public class ExpenseConvert implements JsonConvert<Expense> {
    @Override
    public JsonObjectBuilder toJsonBuilder(Expense entity) {
        return Json.createObjectBuilder()
                .add("id",entity.getId())
                .add("date",entity.getDate().toString())
                .add("decription",entity.getDescription())
                .add("amount",entity.getAmount());
    }

    @Override
    public Expense fromJsonObject(JsonObject jsonObject) {
        return Expense.builder()
                .id(jsonObject.getInt("id"))
                .date(LocalDate.parse(jsonObject.getString("date")))
                .description(jsonObject.getString("description"))
                .amount(new BigDecimal(jsonObject.getString("amount")))
                .build();
    }

    @Override
    public String getEntityTypeName() {
        return "expense";
    }
}
