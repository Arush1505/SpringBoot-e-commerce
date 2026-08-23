package com.arush.ecommerce_new.Model.DTO;




// Clien to the server ----

public record OrderItemRequest (

    long productId,
    int quantity )
    {}
