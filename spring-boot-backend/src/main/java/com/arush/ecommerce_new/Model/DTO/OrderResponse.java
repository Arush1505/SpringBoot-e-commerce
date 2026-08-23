package com.arush.ecommerce_new.Model.DTO;

import org.springframework.scheduling.support.SimpleTriggerContext;

import java.time.LocalDate;
import java.util.List;

public record OrderResponse(


        String orderId,
        String customerName,
        String email,
        String status,
        LocalDate orderDate,
        List<OrderitemResponse> items

) {
}
