package com.fsm.productService.controller;

import com.fsm.productService.dto.ApiResponse;
import com.fsm.productService.dto.FigureRequest;
import com.fsm.productService.dto.FigureResponse;
import com.fsm.productService.service.FigureService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/figures")
public class FigureController {
    @Autowired
    private FigureService figureService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<FigureResponse>>> findAll(Pageable pageable) {
        return  ResponseEntity.ok(
                ApiResponse.success(
                        figureService.findAll(pageable),
                        "Find All Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FigureResponse>> findById(@PathVariable String id) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        figureService.findById(id),
                        "Find by Id Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FigureResponse>> create(@Valid @RequestBody FigureRequest figureRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        figureService.create(figureRequest),
                        "Create Figure Successfully",
                        HttpStatus.CREATED.value()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FigureResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody FigureRequest figureRequest) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        figureService.update(id, figureRequest),
                        "Update Figure Successfully",
                        HttpStatus.OK.value()
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String id) {
        figureService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/debug")
    public ResponseEntity<ApiResponse<List<FigureResponse>>> debug() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        figureService.findAllDebug(),
                        "Debug Result",
                        HttpStatus.OK.value()
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<FigureResponse>>> search(
            @RequestParam(name = "name") String search,
            Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        figureService.searchByName(search, pageable),
                        "Search Figure Successfully",
                        HttpStatus.OK.value()
                )
        );
    }
}

