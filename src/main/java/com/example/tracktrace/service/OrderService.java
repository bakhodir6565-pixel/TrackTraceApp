package com.example.tracktrace.service;

import com.example.tracktrace.dto.CreateOrderRequest;
import com.example.tracktrace.entity.Product;
import com.example.tracktrace.entity.ProductionOrder;
import com.example.tracktrace.entity.ProductionOrderItem;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.ProductRepository;
import com.example.tracktrace.repository.ProductionOrderItemRepository;
import com.example.tracktrace.repository.ProductionOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final ProductionOrderRepository orderRepository;
    private final ProductionOrderItemRepository itemRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ProductionOrder create(CreateOrderRequest req) {
        ProductionOrder order = new ProductionOrder();
        order.setOrderNumber(req.orderNumber());
        order = orderRepository.save(order);

        for (CreateOrderRequest.OrderItem i : req.items()) {
            Product product = productRepository.findById(i.productId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + i.productId()));

            ProductionOrderItem item = new ProductionOrderItem();
            item.setProductionOrder(order);
            item.setProduct(product);
            item.setQuantityUnits(i.quantityUnits());
            itemRepository.save(item);
        }
        return order;
    }

    public ProductionOrder get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }
}