package com.cubetimer.solve.web;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.cubetimer.solve.stats.StatsClient;
import com.cubetimer.solve.stats.StatsResult;
import com.cubetimer.solve.stats.StatsServiceUnavailableException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SolveWebServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StatsClient statsClient;

    private long createSession(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asLong();
    }

    private long addSolve(long sessionId, String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/sessions/" + sessionId + "/solves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void createsSessionAndAddsSolve() throws Exception {
        long sessionId = createSession("3x3");

        mockMvc.perform(post("/sessions/" + sessionId + "/solves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"timeMs\":12345,\"penalty\":\"+2\",\"scramble\":\"R U R' U'\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andExpect(jsonPath("$.timeMs").value(12345))
                .andExpect(jsonPath("$.effectiveTimeMs").value(14345))
                .andExpect(jsonPath("$.penalty").value("+2"))
                .andExpect(jsonPath("$.event").value("333"));

        mockMvc.perform(get("/sessions/" + sessionId + "/solves"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listsSessions() throws Exception {
        createSession("A");
        createSession("B");

        mockMvc.perform(get("/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'A')]").exists())
                .andExpect(jsonPath("$[?(@.name == 'B')]").exists());
    }

    @Test
    void updatesPenalty() throws Exception {
        long sessionId = createSession("3x3");
        long solveId = addSolve(sessionId, "{\"timeMs\":10000}");

        mockMvc.perform(patch("/solves/" + solveId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"penalty\":\"DNF\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.penalty").value("DNF"));
    }

    @Test
    void deletesSolveAndSession() throws Exception {
        long sessionId = createSession("3x3");
        long solveId = addSolve(sessionId, "{\"timeMs\":10000}");

        mockMvc.perform(delete("/solves/" + solveId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/sessions/" + sessionId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/sessions/" + sessionId + "/solves")).andExpect(status().isNotFound());
    }

    @Test
    void unknownSessionReturns404() throws Exception {
        mockMvc.perform(get("/sessions/999999/solves"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Ressource introuvable"));
    }

    @Test
    void rejectsMissingTime() throws Exception {
        long sessionId = createSession("3x3");

        mockMvc.perform(post("/sessions/" + sessionId + "/solves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"penalty\":\"OK\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsBlankSessionName() throws Exception {
        mockMvc.perform(post("/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownPenalty() throws Exception {
        long sessionId = createSession("3x3");

        mockMvc.perform(post("/sessions/" + sessionId + "/solves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"timeMs\":1000,\"penalty\":\"+4\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsSessionStatsFromStatsService() throws Exception {
        long sessionId = createSession("3x3");
        addSolve(sessionId, "{\"timeMs\":10000}");
        given(statsClient.computeStats(anyList()))
                .willReturn(new StatsResult(1, 0, 10000, 10000, 10000, null, null, null, null));

        mockMvc.perform(get("/sessions/" + sessionId + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.best_ms").value(10000))
                .andExpect(jsonPath("$.ao5_ms").isEmpty());
    }

    @Test
    void returns503WhenStatsServiceIsDown() throws Exception {
        long sessionId = createSession("3x3");
        given(statsClient.computeStats(anyList()))
                .willThrow(new StatsServiceUnavailableException("down", null));

        mockMvc.perform(get("/sessions/" + sessionId + "/stats"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Service de statistiques indisponible"));
    }
}
