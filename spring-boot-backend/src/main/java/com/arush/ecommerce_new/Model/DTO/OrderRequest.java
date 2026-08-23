package com.arush.ecommerce_new.Model.DTO;

import java.util.List;

public record OrderRequest(
        List<OrderItemRequest> items,
        String customerName,
        String email)
{}
