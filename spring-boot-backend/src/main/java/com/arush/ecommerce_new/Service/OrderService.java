package com.arush.ecommerce_new.Service;


import com.arush.ecommerce_new.Model.DTO.OrderItemRequest;
import com.arush.ecommerce_new.Model.DTO.OrderRequest;
import com.arush.ecommerce_new.Model.DTO.OrderResponse;
import com.arush.ecommerce_new.Model.DTO.OrderitemResponse;
import com.arush.ecommerce_new.Model.Order;
import com.arush.ecommerce_new.Model.OrderItem;
import com.arush.ecommerce_new.Model.Product;
import com.arush.ecommerce_new.Repository.OrderRepository;
import com.arush.ecommerce_new.Repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.aspectj.weaver.ast.Or;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.cglib.core.Local;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {
    @Autowired
    final ProductRepository pr ;

    @Autowired
    final OrderRepository or;

    @Autowired
    private PgVectorStore vectorStore;


    @Autowired
    public OrderService(ProductRepository pr, OrderRepository or) {
        this.pr = pr;
        this.or = or;
    }


    @Transactional
    public OrderResponse placeOrder(OrderRequest orderRequest) {
        // if we want to put data in the order table (because OrderRepo layer is only interacting with Order Table)


        Order order = new Order();
        String orderId = "ord" + UUID.randomUUID().toString().substring(0,8);

        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

//        public record OrderItemRequest (
//
//                long productId,
//                int quantity )
//        {}


//        <
//            product , quantity , totalPrice, order
//        >

        List<OrderItem> orderItems=  new ArrayList<>();

        for(OrderItemRequest oir: orderRequest.items()){

            int prod_quantity = oir.quantity();
            Product product = pr.getReferenceById((int) oir.productId());

            product.setStockQuantity(product.getStockQuantity()-prod_quantity);
            pr.save(product);
            String filter = String.format("productId == %s", String.valueOf(product.getId()));
            vectorStore.delete(filter);

            String updatedContent = String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
                    product.getName(),
                    product.getDescription(),
                    product.getBrand(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getReleaseDate(),
                    product.isProductAvailable(),
                    product.getStockQuantity()
            );

            Document UpdatedDoc = new Document(
                    UUID.randomUUID().toString(),
                    updatedContent,
                    Map.of("productId", String.valueOf(product.getId()))
            );

            vectorStore.add(List.of(UpdatedDoc));


            BigDecimal totalPrice = BigDecimal.valueOf(prod_quantity*product.getPrice());

            OrderItem orderItem = new OrderItem(product,prod_quantity,totalPrice,order);

            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);

        or.save(order);

        // Building Vector Embedding
        StringBuilder content = new StringBuilder();
        content.append("Order Summary: \n");
        content.append("Order  ID: ").append(order.getOrderId()).append("\n");
        content.append("Customer: ").append(order.getCustomerName()).append("\n");
        content.append("Email: ").append(order.getEmail()).append("\n");
        content.append("Date: ").append(order.getOrderDate()).append("\n");
        content.append("Status: ").append(order.getStatus()).append("\n");
        content.append("Products: \n");

        for(OrderItem orderItem : order.getOrderItems()) {
            content.append("- ").append(orderItem.getProduct().getName())
                    .append(" x ").append(orderItem.getQuantity())
                    .append(" = ").append(orderItem.getTotalPrice()).append("\n");
        }

        Document document = new Document(
                UUID.randomUUID().toString(),
                content.toString(),
                Map.of("orderId", order.getOrderId())
        );

        vectorStore.add(List.of(document));

        /*

        OrderResponse:

        String orderId,
        String customerName,
        String email,
        String status,
        LocalDate orderDate,
        List<OrderitemResponse> items
        */

/*
        public record OrderitemResponse (

                int quantity,
                String productName,
                BigDecimal subTotal
        ){}
* */


        List<OrderitemResponse> orderitemResponses = new ArrayList<>();

        for(OrderItem oi: order.getOrderItems()){
            OrderitemResponse orderitemResponse = new OrderitemResponse(oi.getQuantity(),oi.getProduct().getName(),oi.getTotalPrice());
            orderitemResponses.add(orderitemResponse);
        }


        OrderResponse ans = new OrderResponse(orderId,order.getCustomerName(),order.getEmail(),order.getStatus(),order.getOrderDate(),orderitemResponses);


        return ans;
    }

//    String orderId,
//    String customerName,
//    String email,
//    String status,
//    LocalDate orderDate,
//    List<OrderitemResponse> items

    @Transactional
    public List<OrderResponse> getAllOrdersResponse() {

            List<Order> orders = or.findAll();
            List<OrderResponse> orderResponses  = new ArrayList<>();

            for(Order order : orders)
            {
                List<OrderitemResponse> itemResponses = new ArrayList<>();

                for(OrderItem item : order.getOrderItems()){
                    OrderitemResponse orderitemResponse = new OrderitemResponse(
                            item.getQuantity(),item.getProduct().getName(),item.getTotalPrice()
                    );
                    itemResponses.add(orderitemResponse);
                }

                OrderResponse orderResponse = new OrderResponse(
                        order.getOrderId(),
                        order.getCustomerName(),
                        order.getEmail(),order.getStatus(),order.getOrderDate(),itemResponses);

                orderResponses.add(orderResponse);
            }
            return orderResponses;
    }
}