package com.example.demo.controller;

import com.example.demo.dto.request.QuantityRequest;
import com.example.demo.dto.response.ProductResponse;
import com.example.demo.service.StockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/{id}/sell")
    public ProductResponse sell(@PathVariable("id") Long id, @Valid @RequestBody QuantityRequest request) {
        return service.sell(id, request);
    }

    @PostMapping("/{id}/restock")
    public ProductResponse restock(@PathVariable("id") Long id, @Valid @RequestBody QuantityRequest request) {
        return service.restock(id, request);
    }
}
