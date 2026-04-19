package com.example.tracktrace.service;

import com.example.tracktrace.dto.CreateTaskRequest;
import com.example.tracktrace.entity.Product;
import com.example.tracktrace.entity.ProductionOrder;
import com.example.tracktrace.entity.ProductionOrderItem;
import com.example.tracktrace.entity.Task;
import com.example.tracktrace.enums.QuantityMode;
import com.example.tracktrace.enums.TaskStatus;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.realtime.UiEventPublisher;
import com.example.tracktrace.repository.ProductRepository;
import com.example.tracktrace.repository.ProductionOrderItemRepository;
import com.example.tracktrace.repository.ProductionOrderRepository;
import com.example.tracktrace.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProductionOrderRepository orderRepository;
    private final ProductionOrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final AslOutboxService aslOutboxService;
    private final UiEventPublisher uiEventPublisher;

    @Transactional
    public Task create(CreateTaskRequest req) {
        ProductionOrder order = orderRepository.findById(req.orderId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        ProductionOrderItem orderItem = orderItemRepository
                .findByProductionOrderIdAndProductId(order.getId(), product.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "Product is not part of order"));

        long reservedUnits = req.quantityMode() == QuantityMode.UNIT
                ? req.plannedQuantity()
                : req.plannedQuantity() * product.getUnitsPerBox();

        Long alreadyReserved = taskRepository.sumReservedUnits(order.getId(), product.getId());
        if (alreadyReserved + reservedUnits > orderItem.getQuantityUnits()) {
            throw new ApiException(HttpStatus.CONFLICT, "Task quantity exceeds order quantity for product");
        }

        Task t = new Task();
        t.setTaskCode("TSK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        t.setProductionOrder(order);
        t.setProduct(product);
        t.setQuantityMode(req.quantityMode());
        t.setPlannedQuantity(req.plannedQuantity());
        t.setReservedUnits(reservedUnits);
        t.setStatus(TaskStatus.DRAFT);

        return taskRepository.save(t);
    }

    public Task get(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    public Task getActiveOrThrow() {
        return taskRepository.findByStatus(TaskStatus.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "No active task"));
    }

    @Transactional
    public Task activate(Long taskId) {
        Task t = get(taskId);

        taskRepository.findByStatus(TaskStatus.ACTIVE).ifPresent(active -> {
            if (!active.getId().equals(taskId)) {
                throw new ApiException(HttpStatus.CONFLICT, "Another task is already ACTIVE");
            }
        });

        t.setStatus(TaskStatus.ACTIVE);
        t.setStartedAt(OffsetDateTime.now());
        t = taskRepository.save(t);
        uiEventPublisher.task(t);
        return t;
    }

    @Transactional
    public Task pause(Long taskId) {
        Task t = get(taskId);
        if (t.getStatus() != TaskStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Task is not ACTIVE");
        }
        t.setStatus(TaskStatus.PAUSED);
        t = taskRepository.save(t);
        uiEventPublisher.task(t);
        return t;
    }

    @Transactional
    public Task resume(Long taskId) {
        Task t = get(taskId);
        if (t.getStatus() != TaskStatus.PAUSED) {
            throw new ApiException(HttpStatus.CONFLICT, "Task is not PAUSED");
        }
        taskRepository.findByStatus(TaskStatus.ACTIVE).ifPresent(active -> {
            if (!active.getId().equals(taskId)) {
                throw new ApiException(HttpStatus.CONFLICT, "Another task is ACTIVE");
            }
        });
        t.setStatus(TaskStatus.ACTIVE);
        t = taskRepository.save(t);
        uiEventPublisher.task(t);
        return t;
    }

    @Transactional
    public Task cancel(Long taskId) {
        Task t = get(taskId);
        t.setStatus(TaskStatus.CANCELLED);
        t.setCompletedAt(OffsetDateTime.now());
        t = taskRepository.save(t);
        uiEventPublisher.task(t);
        return t;
    }

    @Transactional
    public Task complete(Long taskId) {
        Task t = get(taskId);
        t.setStatus(TaskStatus.COMPLETED);
        t.setCompletedAt(OffsetDateTime.now());
        t = taskRepository.save(t);

        aslOutboxService.enqueueAggregationForTask(t.getId());
        uiEventPublisher.task(t);
        return t;
    }
}