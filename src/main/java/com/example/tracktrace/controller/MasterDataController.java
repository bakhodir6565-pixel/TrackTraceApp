package com.example.tracktrace.controller;

import com.example.tracktrace.dto.CreateOperatorRequest;
import com.example.tracktrace.dto.CreateProductRequest;
import com.example.tracktrace.dto.CreateStationRequest;
import com.example.tracktrace.entity.OperatorUser;
import com.example.tracktrace.entity.Product;
import com.example.tracktrace.entity.Station;
import com.example.tracktrace.service.MasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/master")
@RequiredArgsConstructor
public class MasterDataController {
    private final MasterDataService masterDataService;

    @PostMapping("/products")
    public Product createProduct(@Valid @RequestBody CreateProductRequest req) {
        return masterDataService.createProduct(req);
    }

    @GetMapping("/products")
    public List<Product> listProducts() {
        return masterDataService.listProducts();
    }

    @PostMapping("/operators")
    public OperatorUser createOperator(@Valid @RequestBody CreateOperatorRequest req) {
        return masterDataService.createOperator(req);
    }

    @PostMapping("/stations")
    public Station createStation(@Valid @RequestBody CreateStationRequest req) {
        return masterDataService.createStation(req);
    }
}