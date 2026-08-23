package com.arush.ecommerce_new.Controller;


import com.arush.ecommerce_new.Service.ChatBotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatBotController {

    @Autowired
    private ChatBotService chatBotService;

    @GetMapping("/ask")
    public ResponseEntity<String> askbot(@RequestParam String message){
        String response = chatBotService.getBotResponse(message);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
