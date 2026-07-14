package com.ai.ollama.controller;

import com.ai.ollama.service.ChatService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@Slf4j
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/")
    public String getResponse(@RequestParam String message){
        log.info("inside chat controller");
        String response = chatService.getResponse(message);
        return response;
    }
}
