package com.demo.ss15_b3.service;

import com.demo.ss15_b3.model.entity.Order;
import com.demo.ss15_b3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    public Page<Order> getOrderHistory(Long userId, String status, int page, String sortBy, String direction) {

        List<String> validFields = Arrays.asList("orderDate", "totalAmount", "id");
        if (!validFields.contains(sortBy)) {
            sortBy = "orderDate";
        }

        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

        if (page < 0) page = 0;

        Pageable pageable = PageRequest.of(page, 10, sort);
        Page<Order> resultPage;

        if (status == null || status.equalsIgnoreCase("ALL")) {
            resultPage = orderRepository.findByUserId(userId, pageable);
        } else {
            resultPage = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }

        if (page >= resultPage.getTotalPages() && resultPage.getTotalPages() > 0) {
            pageable = PageRequest.of(resultPage.getTotalPages() - 1, 10, sort);
            return (status == null || status.equalsIgnoreCase("ALL")) ?
                    orderRepository.findByUserId(userId, pageable) :
                    orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return resultPage;
    }
}