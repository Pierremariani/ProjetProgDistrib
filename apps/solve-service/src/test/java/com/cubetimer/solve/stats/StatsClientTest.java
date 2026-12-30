package com.cubetimer.solve.stats;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.cubetimer.solve.entity.Penalty;
import com.cubetimer.solve.entity.Session;
import com.cubetimer.solve.entity.Solve;

class StatsClientTest {

    private static final String BASE_URL = "http://stats-service:8000";

    private MockRestServiceServer server;
    private StatsClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        client = new StatsClient(builder.build());
    }

    private static List<Solve> sampleSolves() {
        Session session = new Session("3x3");
        return List.of(
                new Solve(session, "333", 10000, Penalty.OK, null, null, Instant.now()),
                new Solve(session, "333", 9000, Penalty.DNF, null, null, Instant.now()));
    }

    @Test
    void sendsSolvesAndParsesStats() {
        server.expect(requestTo(BASE_URL + "/stats"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("""
                        {"solves":[{"time_ms":10000,"penalty":"OK"},{"time_ms":9000,"penalty":"DNF"}]}
                        """))
                .andRespond(withSuccess("""
                        {"count":2,"dnf_count":1,"best_ms":10000,"worst_ms":-1,"mean_ms":10000,
                         "ao5_ms":null,"ao12_ms":null,"best_ao5_ms":null,"best_ao12_ms":null}
                        """, MediaType.APPLICATION_JSON));

        StatsResult result = client.computeStats(sampleSolves());

        assertThat(result.count()).isEqualTo(2);
        assertThat(result.dnfCount()).isEqualTo(1);
        assertThat(result.bestMs()).isEqualTo(10000);
        assertThat(result.worstMs()).isEqualTo(-1);
        assertThat(result.ao5Ms()).isNull();
        server.verify();
    }

    @Test
    void serverErrorBecomesUnavailableException() {
        server.expect(requestTo(BASE_URL + "/stats")).andRespond(withServerError());

        assertThatThrownBy(() -> client.computeStats(sampleSolves()))
                .isInstanceOf(StatsServiceUnavailableException.class);
    }
}
