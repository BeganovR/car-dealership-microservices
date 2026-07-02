package ru.BeganovR.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.BeganovR.order.domain.enums.OrderStatus;
import ru.BeganovR.order.dto.ChangeStatusDTO;
import ru.BeganovR.order.dto.CreateOrderDTO;
import ru.BeganovR.order.dto.OrderDTO;
import ru.BeganovR.order.security.SecurityService;
import ru.BeganovR.order.service.OrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final SecurityService securityService;

    @Operation(summary = "Список заказов")
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<OrderDTO> getOrders() {
        return orderService.getOrdersDTO(securityService.getCurrentUser());
    }

    @Operation(summary = "Заказ по ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER') or " +
            "(hasRole('USER') and @orderSecurityService.isOwner(#id, authentication))")
    public OrderDTO getOrderById(@PathVariable UUID id) {
        return orderService.getOrderById(id);
    }

    @Operation(summary = "Заказ автомобиля в наличии")
    @PostMapping("/stock")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public OrderDTO createStockOrder(@RequestBody CreateOrderDTO body) {
        return orderService.createStockOrder(body.carId(), securityService.getCurrentUser());
    }

    @Operation(summary = "Заказ автомобиля с комплектацией")
    @PostMapping("/custom")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public OrderDTO createCustomOrder(@RequestBody CreateOrderDTO body) {
        return orderService.createCustomOrder(body.carId(), securityService.getCurrentUser());
    }

    @Operation(summary = "Отменить заказ")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @orderSecurityService.isOwner(#id, authentication))")
    public void cancelOrder(@PathVariable UUID id) {
        orderService.changeStatusOrder(id, OrderStatus.CANCELLED);
    }

    @Operation(summary = "Изменить статус заказа")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN') or (hasRole('USER') and @orderSecurityService.isOwner(#id, authentication))")
    public void changeStatus(@PathVariable UUID id, @RequestBody ChangeStatusDTO body) {
        orderService.changeStatusOrder(id, OrderStatus.valueOf(body.status().toUpperCase()));
    }
}
