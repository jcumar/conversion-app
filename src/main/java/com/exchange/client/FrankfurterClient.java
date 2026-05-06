package com.exchange.client;

import com.exchange.dto.response.FrankfurterResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class FrankfurterClient {
    private final WebClient webClient;

    public FrankfurterClient() {
        this.webClient = WebClient.builder()
            .baseUrl("https://api.frankfurter.dev/v2")
            .build();
    }

    public FrankfurterResponse getExchangeRate(String from, String to) {
        return this.webClient.get()
            .uri("/rate/{from}/{to}", from, to)
            .retrieve()
            .bodyToMono(FrankfurterResponse.class)
            .block();
    }
}
