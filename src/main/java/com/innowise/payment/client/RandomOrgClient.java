package com.innowise.payment.client;

import com.innowise.payment.config.RandomOrgProperties;
import com.innowise.payment.exception.RandomNumberException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class RandomOrgClient {

    private final WebClient webClient;
    private final RandomOrgProperties properties;

    public int getRandomNumber() {

        String response = webClient.get()
                .uri(properties.getUrl())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        if (response == null || response.isBlank()) {
            throw new RandomNumberException("Random.org returned empty response");
        }
        return Integer.parseInt(response.trim());

    }
}
