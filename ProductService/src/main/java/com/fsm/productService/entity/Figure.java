package com.fsm.productService.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document("figures")
public class Figure {
    @Id
    private String id;
    private String name;
    private String series;
    private String manufacturer;
    private String scale;
    private Double price;
    private Integer quantity;
    private String categoryId;
    private boolean active;
}
