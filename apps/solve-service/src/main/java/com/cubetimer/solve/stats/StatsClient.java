package com.cubetimer.solve.stats;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.cubetimer.solve.entity.Solve;

/**
 * Client HTTP du stats-service.
 */
public class StatsClient {

    private final RestClient restClient;

    public StatsClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public StatsResult computeStats(List<Solve> solves) {
        StatsResult result;
        try {
            result = restClient.post()
                    .uri("/stats")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(StatsRequest.from(solves))
                    .retrieve()
                    .body(StatsResult.class);
        } catch (RestClientException exception) {
            throw new StatsServiceUnavailableException("Le stats-service est indisponible", exception);
        }
        if (result == null) {
            throw new StatsServiceUnavailableException("Réponse vide du stats-service", null);
        }
        return result;
    }
}
