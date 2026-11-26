package product_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import product_service.model.AiSearchRequest;
import product_service.model.AiSearchResponse;

import java.util.List;

@Component
public class AiServiceClient {

    private final RestClient restClient;

    public AiServiceClient(@Value("${ai.service.url}") String aiServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(aiServiceUrl)
                .build();
    }

    public List<Long> searchSimilarProductIds(String descrizione) {
        AiSearchResponse response = restClient.get()
                .uri(
                        uriBuilder -> uriBuilder
                                .path("/search")
                                .queryParam("request", descrizione)
                                .build()
                )
                .retrieve()
                .body(AiSearchResponse.class);

        return response != null && response.items() != null
                ? response.items()
                : List.of();
    }
}
