package com.lab.aigateway.client;

import com.lab.aigateway.model.OllamaRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class OllamaClient {

    // -----------------------------------------------------------------------
    // Set SIMULATE = true to run the lab without a real Ollama server.
    // When you have Ollama running, set it to false.
    // -----------------------------------------------------------------------
    private static final boolean SIMULATE = true;

    private final WebClient webClient;

    @Value("${ai.engine.timeout-seconds:30}")
    private long timeoutSeconds;

    public OllamaClient(WebClient ollamaWebClient) {
        this.webClient = ollamaWebClient;
    }

    /**
     * Sends a prompt to the AI engine and returns the response text.
     * In simulation mode, returns a canned response.
     */
    public Mono<String> generate(OllamaRequest request) {
        if (SIMULATE) {
            return simulatedResponse(request.prompt());
        }
        return webClient.post()
                .uri("/api/generate")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OllamaRawResponse.class)
                .map(OllamaRawResponse::response);
    }

    /**
     * Fetches available models from Ollama.
     * In simulation mode, returns hard-coded model list.
     */
    public Mono<List<String>> getAvailableModels() {
        if (SIMULATE) {
            return simulatedModels();
        }
        return webClient.get()
                .uri("/api/tags")
                .retrieve()
                .bodyToMono(OllamaTagsResponse.class)
                .map(response -> response.models().stream()
                        .map(OllamaModel::name)
                        .toList());
    }

    // Internal record to deserialize Ollama's raw response
    private record OllamaRawResponse(String response) {}

    // Internal records to deserialize Ollama's tags response
    private record OllamaTagsResponse(List<OllamaModel> models) {}
    private record OllamaModel(String name, String model, long size, String digest) {}

    private Mono<String> simulatedResponse(String prompt) {
        String reply = "[SIMULATED] You asked: '" + prompt + "'. " +
                "A real Ollama model would answer here. " +
                "Set SIMULATE=false and start Ollama to get real responses.";
        return Mono.just(reply);
    }

    private Mono<List<String>> simulatedModels() {
        return Mono.just(List.of("llama3", "mistral", "phi3"));
    }
}
