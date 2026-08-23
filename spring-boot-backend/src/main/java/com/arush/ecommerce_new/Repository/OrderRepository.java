package com.arush.ecommerce_new.Repository;

import com.arush.ecommerce_new.Model.Order;
import com.arush.ecommerce_new.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order,Integer> {

    Optional<Order> findByOrderId(String orderId);
}
