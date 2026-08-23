package com.arush.ecommerce_new.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;


@Entity
@Table(name = "orders")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    Long id ;
    @Column(unique = true)
    String orderId;

    String customerName;
    String email;
    String status;

    LocalDate orderDate;

    // Cascading Means the any operation done on the parent will be applied to the child class also.

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    List<OrderItem> orderItems;
}
