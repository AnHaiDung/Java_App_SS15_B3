package com.demo.ss15_b3.controller;

import com.demo.ss15_b3.model.entity.Order;
import com.demo.ss15_b3.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/orders")
    public String viewOrders(
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Model model) {

        Long currentUserId = 1L;

        Page<Order> orderPage = orderService.getOrderHistory(currentUserId, status, page, sortBy, direction);

        model.addAttribute("orderPage", orderPage);
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentDirection", direction);

        return "order-history";
    }
}