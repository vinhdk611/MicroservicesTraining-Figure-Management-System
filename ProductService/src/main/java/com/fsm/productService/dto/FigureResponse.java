package com.fsm.productService.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FigureResponse {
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
