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
public class TmdbApiClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${tmdb.api.key}")
    private String apiKey;

    @Value("${tmdb.api.base-url}")
    private String baseUrl;

    private WebClient getWebClient() {
        return webClientBuilder.baseUrl(baseUrl).build();
    }

    public JsonNode searchMovies(String query) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search/movie")
                        .queryParam("api_key", apiKey)
                        .queryParam("query", query)
                        .queryParam("language", "tr-TR")
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode getMovieDetails(String movieId) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/{id}")
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "tr-TR")
                        .queryParam("append_to_response", "credits")
                        .build(movieId))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode getPopularMovies(int page) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/popular")
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "tr-TR")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode getTopRatedMovies(int page) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/movie/top_rated")
                        .queryParam("api_key", apiKey)
                        .queryParam("language", "tr-TR")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public JsonNode discoverMovies(String genre, Integer year, Integer minYear, Integer maxYear) {
        return getWebClient()
                .get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/discover/movie")
                            .queryParam("api_key", apiKey)
                            .queryParam("language", "tr-TR");
                    if (genre != null) {
                        builder.queryParam("with_genres", genre);
                    }
                    if (year != null) {
                        builder.queryParam("year", year);
                    }
                    if (minYear != null) {
                        builder.queryParam("primary_release_date.gte", minYear + "-01-01");
                    }
                    if (maxYear != null) {
                        builder.queryParam("primary_release_date.lte", maxYear + "-12-31");
                    }
                    return builder.build();
                })
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public Set<String> extractGenres(JsonNode movieNode) {
        Set<String> genres = new HashSet<>();
        if (movieNode.has("genres")) {
            for (JsonNode genre : movieNode.get("genres")) {
                if (genre.has("name")) {
                    genres.add(genre.get("name").asText());
                }
            }
        }
        return genres;
    }

    public Set<String> extractDirectors(JsonNode movieNode) {
        Set<String> directors = new HashSet<>();
        if (movieNode.has("credits") && movieNode.get("credits").has("crew")) {
            for (JsonNode crew : movieNode.get("credits").get("crew")) {
                if (crew.has("job") && "Director".equals(crew.get("job").asText())) {
                    if (crew.has("name")) {
                        directors.add(crew.get("name").asText());
                    }
                }
            }
        }
        return directors;
    }

    public Set<String> extractCast(JsonNode movieNode, int limit) {
        Set<String> cast = new HashSet<>();
        if (movieNode.has("credits") && movieNode.get("credits").has("cast")) {
            int count = 0;
            for (JsonNode actor : movieNode.get("credits").get("cast")) {
                if (count >= limit) break;
                if (actor.has("name")) {
                    cast.add(actor.get("name").asText());
                    count++;
                }
            }
        }
        return cast;
    }
}

