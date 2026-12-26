package com.fsm.inventoryService.dto.figure;

import lombok.*;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FigureDTO {
    private String id;
    private String name;
    private Double price;
    private Integer quantity;
    private boolean active;
}
