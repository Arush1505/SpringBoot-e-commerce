package com.arush.ecommerce_new.Model.DTO;

import java.math.BigDecimal;



// Server to the client
public record OrderitemResponse (

    int quantity,
    String productName,
    BigDecimal subTotal
){}
