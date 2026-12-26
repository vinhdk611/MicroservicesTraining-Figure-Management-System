package com.fsm.productService.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FigureRequest {
    @NotBlank
    private String name;
    @NotBlank
    private String series;
    @NotBlank
    private String manufacturer;
    @NotBlank
    private String scale;
    @NotNull
    @Min(1)
    private Double price;
    @NotNull
    @Min(0)
    private Integer quantity;
    @NotNull
    private String categoryId;
}
