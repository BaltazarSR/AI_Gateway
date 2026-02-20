package com.lab.aigateway.service;

import com.lab.aigateway.client.OllamaClient;
import com.lab.aigateway.model.ChatRequest;
import com.lab.aigateway.model.ChatResponse;
import com.lab.aigateway.model.ModelsResponse;
import com.lab.aigateway.model.OllamaRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ChatService {

    private final OllamaClient ollamaClient;

    @Value("${ai.engine.model}")
    private String defaultModel;

    public ChatService(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Process a chat request and return the AI response.
     *
     * @param request  the validated request from the controller
     * @return a Mono carrying the ChatResponse
     */
    public Mono<ChatResponse> chat(ChatRequest request) {
        long start = System.currentTimeMillis();

        String model = (request.model() != null && !request.model().isBlank()) ? request.model() : defaultModel;

        OllamaRequest ollamaRequest = new OllamaRequest(model, request.prompt(), false);

        return ollamaClient.generate(ollamaRequest)
                .map( responseText -> {
                    long durationMs = System.currentTimeMillis() - start;
                    return ChatResponse.of(responseText, model, durationMs);
                })
                .onErrorMap(ex -> new ServiceUnavailableException("AI Engine is unreachable: " + ex.getMessage()));
    }

    /**
     * Get available models from the AI engine.
     *
     * @return a Mono carrying the ModelsResponse with available model names
     */
    public Mono<ModelsResponse> getAvailableModels() {
        return ollamaClient.getAvailableModels()
                .map(ModelsResponse::of)
                .onErrorMap(ex -> new ServiceUnavailableException("AI Engine is unreachable: " + ex.getMessage()));
    }
}

class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}
