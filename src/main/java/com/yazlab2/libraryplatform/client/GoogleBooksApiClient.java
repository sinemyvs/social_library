package com.yazlab2.libraryplatform.client;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class GoogleBooksApiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${google.books.api.base-url}")
    private String baseUrl;

    private WebClient getWebClient() {
        return webClientBuilder.baseUrl(baseUrl).build();
    }

    public JsonNode searchBooks(String query) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/volumes")
                        .queryParam("q", query)
                        .queryParam("maxResults", 40)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode getBookDetails(String bookId) {
        return getWebClient()
                .get()
                .uri("/volumes/{id}", bookId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public Set<String> extractAuthors(JsonNode volumeInfo) {
        Set<String> authors = new HashSet<>();
        if (volumeInfo.has("authors")) {
            for (JsonNode author : volumeInfo.get("authors")) {
                authors.add(author.asText());
            }
        }
        return authors;
    }

    public Set<String> extractCategories(JsonNode volumeInfo) {
        Set<String> categories = new HashSet<>();
        if (volumeInfo.has("categories")) {
            for (JsonNode category : volumeInfo.get("categories")) {
                categories.add(category.asText());
            }
        }
        return categories;
    }
}






