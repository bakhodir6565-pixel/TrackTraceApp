package com.example.tracktrace.controller;

import com.example.tracktrace.dto.CreateOrderRequest;
import com.example.tracktrace.dto.CreateTaskRequest;
import com.example.tracktrace.entity.ProductionOrder;
import com.example.tracktrace.entity.Task;
import com.example.tracktrace.service.OrderService;
import com.example.tracktrace.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class OrderTaskController {
    private final OrderService orderService;
    private final TaskService taskService;

    @PostMapping("/orders")
    public ProductionOrder createOrder(@Valid @RequestBody CreateOrderRequest req) {
        return orderService.create(req);
    }

    @GetMapping("/orders/{id}")
    public ProductionOrder getOrder(@PathVariable Long id) {
        return orderService.get(id);
    }

    @PostMapping("/tasks")
    public Task createTask(@Valid @RequestBody CreateTaskRequest req) {
        return taskService.create(req);
    }

    @GetMapping("/tasks/{id}")
    public Task getTask(@PathVariable Long id) {
        return taskService.get(id);
    }

    @GetMapping("/tasks/active")
    public Task activeTask() {
        return taskService.getActiveOrThrow();
    }

    @PostMapping("/tasks/{id}/activate")
    public Task activate(@PathVariable Long id) {
        return taskService.activate(id);
    }

    @PostMapping("/tasks/{id}/pause")
    public Task pause(@PathVariable Long id) {
        return taskService.pause(id);
    }

    @PostMapping("/tasks/{id}/resume")
    public Task resume(@PathVariable Long id) {
        return taskService.resume(id);
    }

    @PostMapping("/tasks/{id}/cancel")
    public Task cancel(@PathVariable Long id) {
        return taskService.cancel(id);
    }

    @PostMapping("/tasks/{id}/complete")
    public Task complete(@PathVariable Long id) {
        return taskService.complete(id);
    }
}