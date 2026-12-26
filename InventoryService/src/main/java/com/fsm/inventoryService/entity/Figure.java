package com.fsm.inventoryService.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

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
    private Double price;
    private Integer quantity;
    private boolean active;
}