package com.fsm.orderService.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("figures")
public class Figure {
    @Id
    @MongoId(FieldType.STRING)
    private String id;
    private String name;
    private BigDecimal price;
    private Integer quantity;
    private boolean active;
}

