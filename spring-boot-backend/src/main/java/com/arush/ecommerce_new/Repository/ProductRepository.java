package com.arush.ecommerce_new.Repository;

import com.arush.ecommerce_new.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product,Integer> {


    @Query("SELECT p from Product p where "+ "Lower(p.name) Like Lower(Concat('%' ,:keyword ,'%') ) OR " + "Lower(p.description) Like Lower(Concat('%' ,:keyword ,'%') ) OR " + "Lower(p.brand) Like Lower(Concat('%' ,:keyword ,'%') ) OR " + "Lower(p.category) Like Lower(Concat('%' ,:keyword ,'%') )" )
    public List<Product> search(String keyword);

}
