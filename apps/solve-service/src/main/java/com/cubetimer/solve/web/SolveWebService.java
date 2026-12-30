package com.cubetimer.solve.web;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cubetimer.solve.entity.Session;
import com.cubetimer.solve.entity.Solve;
import com.cubetimer.solve.service.SolveService;
import com.cubetimer.solve.stats.StatsClient;
import com.cubetimer.solve.stats.StatsResult;
import com.cubetimer.solve.web.dto.CreateSessionRequest;
import com.cubetimer.solve.web.dto.CreateSolveRequest;
import com.cubetimer.solve.web.dto.SessionResponse;
import com.cubetimer.solve.web.dto.SolveResponse;
import com.cubetimer.solve.web.dto.UpdatePenaltyRequest;

import jakarta.validation.Valid;

/**
 * API REST des sessions et des temps.
 */
@RestController
public class SolveWebService {

    private final SolveService solveService;
    private final StatsClient statsClient;

    public SolveWebService(SolveService solveService, StatsClient statsClient) {
        this.solveService = solveService;
        this.statsClient = statsClient;
    }

    @GetMapping("/sessions")
    public List<SessionResponse> listSessions() {
        return solveService.listSessions().stream().map(SessionResponse::from).toList();
    }

    @PostMapping("/sessions")
    public ResponseEntity<SessionResponse> createSession(@Valid @RequestBody CreateSessionRequest request) {
        Session session = solveService.createSession(request.name());
        return ResponseEntity.created(URI.create("/sessions/" + session.getId()))
                .body(SessionResponse.from(session));
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable long sessionId) {
        solveService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sessions/{sessionId}/solves")
    public List<SolveResponse> listSolves(@PathVariable long sessionId) {
        return solveService.listSolves(sessionId).stream().map(SolveResponse::from).toList();
    }

    @GetMapping("/sessions/{sessionId}/stats")
    public StatsResult sessionStats(@PathVariable long sessionId) {
        return statsClient.computeStats(solveService.listSolves(sessionId));
    }

    @PostMapping("/sessions/{sessionId}/solves")
    public ResponseEntity<SolveResponse> addSolve(@PathVariable long sessionId,
                                                  @Valid @RequestBody CreateSolveRequest request) {
        Solve solve = solveService.addSolve(
                sessionId,
                request.timeMs(),
                request.penalty(),
                request.event(),
                request.scramble(),
                request.comment(),
                request.solvedAt());
        return ResponseEntity.created(URI.create("/solves/" + solve.getId()))
                .body(SolveResponse.from(solve));
    }

    @PatchMapping("/solves/{solveId}")
    public SolveResponse updatePenalty(@PathVariable long solveId,
                                       @Valid @RequestBody UpdatePenaltyRequest request) {
        return SolveResponse.from(solveService.updatePenalty(solveId, request.penalty()));
    }

    @DeleteMapping("/solves/{solveId}")
    public ResponseEntity<Void> deleteSolve(@PathVariable long solveId) {
        solveService.deleteSolve(solveId);
        return ResponseEntity.noContent().build();
    }
}
