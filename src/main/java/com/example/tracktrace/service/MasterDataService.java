package com.example.tracktrace.service;

import com.example.tracktrace.dto.CreateOperatorRequest;
import com.example.tracktrace.dto.CreateProductRequest;
import com.example.tracktrace.dto.CreateStationRequest;
import com.example.tracktrace.entity.OperatorUser;
import com.example.tracktrace.entity.Product;
import com.example.tracktrace.entity.Station;
import com.example.tracktrace.repository.OperatorUserRepository;
import com.example.tracktrace.repository.ProductRepository;
import com.example.tracktrace.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterDataService {
    private final ProductRepository productRepository;
    private final OperatorUserRepository operatorRepository;
    private final StationRepository stationRepository;

    public Product createProduct(CreateProductRequest req) {
        Product p = new Product();
        p.setName(req.name());
        p.setGtin(req.gtin());
        p.setUnitsPerBox(req.unitsPerBox());
        p.setBoxesPerPallet(req.boxesPerPallet());
        p.setExpiryDays(req.expiryDays());
        return productRepository.save(p);
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public OperatorUser createOperator(CreateOperatorRequest req) {
        OperatorUser o = new OperatorUser();
        o.setUsername(req.username());
        o.setFullName(req.fullName());
        return operatorRepository.save(o);
    }

    public Station createStation(CreateStationRequest req) {
        Station s = new Station();
        s.setName(req.name());
        s.setType(req.type());
        return stationRepository.save(s);
    }
}