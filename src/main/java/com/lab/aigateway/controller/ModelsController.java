package com.lab.aigateway.controller;

import com.lab.aigateway.model.ModelsResponse;
import com.lab.aigateway.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
public class ModelsController {

    private final ChatService chatService;

    public ModelsController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/models")
    public Mono<ResponseEntity<ModelsResponse>> getModels() {
        return chatService.getAvailableModels()
                .map(ResponseEntity::ok)
                .onErrorResume(ex -> Mono.just(
                        ResponseEntity.status(503).build()
                ));
    }
}
