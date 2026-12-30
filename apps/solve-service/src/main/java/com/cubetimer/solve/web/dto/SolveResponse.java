package com.cubetimer.solve.web.dto;

import java.time.Instant;

import com.cubetimer.solve.entity.Penalty;
import com.cubetimer.solve.entity.Solve;

public record SolveResponse(
        Long id,
        Long sessionId,
        String event,
        int timeMs,
        int effectiveTimeMs,
        Penalty penalty,
        String scramble,
        String comment,
        Instant solvedAt) {

    public static SolveResponse from(Solve solve) {
        return new SolveResponse(
                solve.getId(),
                solve.getSession().getId(),
                solve.getEvent(),
                solve.getTimeMs(),
                solve.effectiveTimeMs(),
                solve.getPenalty(),
                solve.getScramble(),
                solve.getComment(),
                solve.getSolvedAt());
    }
}
