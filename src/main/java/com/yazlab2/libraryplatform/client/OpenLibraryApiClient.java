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
public class OpenLibraryApiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${open.library.api.base-url}")
    private String baseUrl;

    private WebClient getWebClient() {
        return webClientBuilder.baseUrl(baseUrl).build();
    }

    public JsonNode searchBooks(String query) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search.json")
                        .queryParam("q", query)
                        .queryParam("limit", 100)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode getBookDetails(String bookId) {
        // Open Library /works/OL123456W gibi anahtarlar kullanır
        return getWebClient()
                .get()
                .uri("/works/{id}.json", bookId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public Set<String> extractAuthors(JsonNode workNode) {
        Set<String> authors = new HashSet<>();
        if (workNode.has("authors")) {
            for (JsonNode author : workNode.get("authors")) {
                if (author.has("author") && author.get("author").has("key")) {
                    String authorKey = author.get("author").get("key").asText();
                    // Yazar adını getir
                    JsonNode authorNode = getWebClient()
                            .get()
                            .uri("{key}.json", authorKey)
                            .retrieve()
                            .bodyToMono(JsonNode.class)
                            .block();
                    if (authorNode != null && authorNode.has("name")) {
                        authors.add(authorNode.get("name").asText());
                    }
                }
            }
        }
        return authors;
    }

    public Set<String> extractSubjects(JsonNode workNode) {
        Set<String> subjects = new HashSet<>();
        if (workNode.has("subjects")) {
            int count = 0;
            for (JsonNode subject : workNode.get("subjects")) {
                if (count >= 5) break; // 5 türe sınırla
                subjects.add(subject.asText());
                count++;
            }
        }
        return subjects;
    }
}






