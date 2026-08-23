package com.arush.ecommerce_new.Controller;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class Greet {

    @RequestMapping("/")
    String greet(){
        return "😘";
    }
}
