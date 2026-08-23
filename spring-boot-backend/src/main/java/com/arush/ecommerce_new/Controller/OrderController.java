package com.arush.ecommerce_new.Controller;


import com.arush.ecommerce_new.Model.DTO.OrderRequest;
import com.arush.ecommerce_new.Model.DTO.OrderResponse;
import com.arush.ecommerce_new.Model.Order;
import com.arush.ecommerce_new.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api")
@RestController
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;


    @PostMapping("/orders/place")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest){
           OrderResponse reply =  orderService.placeOrder(orderRequest);
           return new ResponseEntity<>(reply, HttpStatus.CREATED);
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders(){
        List<OrderResponse> reply = orderService.getAllOrdersResponse();
       return new ResponseEntity<>(reply, HttpStatus.OK);
    }


}
