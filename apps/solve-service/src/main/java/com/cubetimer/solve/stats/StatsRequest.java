package com.cubetimer.solve.stats;

import java.util.List;

import com.cubetimer.solve.entity.Penalty;
import com.cubetimer.solve.entity.Solve;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Corps envoyé à POST /stats du stats-service.
 */
public record StatsRequest(List<SolveTime> solves) {

    public record SolveTime(@JsonProperty("time_ms") int timeMs, Penalty penalty) {
    }

    public static StatsRequest from(List<Solve> solves) {
        return new StatsRequest(solves.stream()
                .map(solve -> new SolveTime(solve.getTimeMs(), solve.getPenalty()))
                .toList());
    }
}
