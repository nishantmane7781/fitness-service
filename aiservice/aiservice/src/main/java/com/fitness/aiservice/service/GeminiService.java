package com.fitness.aiservice.service;


import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@Data
public class GeminiService {

    private final WebClient webClient;

    //@Value("${gemini.api.url}")
    @Value("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
    private String geminiApiUrl;

    //@Value("${gemini.api.key}")
    @Value("AIzaSyCYU7MBJzzblCblBj3abqlvxGKessSeKX8")
    private String geminiApiKey;

    public GeminiService(WebClient.Builder webClientBuilder){
        this.webClient = webClientBuilder.build();
    }

    public String getRecomm(String details){
        Map<String,Object> requestBody= Map.of(
                "contents",new Object[]{
                        Map.of("parts",new Object[]{
                                Map.of("text",details)
                        })
                }
        );
        String response=webClient.post().uri("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
                .header("Content-type","application/json")
                .header("X-goog-api-key","AIzaSyCYU7MBJzzblCblBj3abqlvxGKessSeKX8")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
        return response;
    }
}
