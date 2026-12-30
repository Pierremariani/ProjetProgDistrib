package com.cubetimer.solve.web.dto;

import java.time.Instant;

import com.cubetimer.solve.entity.Penalty;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Corps de POST /sessions/{id}/solves. Seul timeMs est obligatoire.
 */
public record CreateSolveRequest(
        @NotNull @PositiveOrZero @Max(86_400_000) Integer timeMs,
        Penalty penalty,
        @Size(max = 20) String event,
        @Size(max = 500) String scramble,
        @Size(max = 500) String comment,
        Instant solvedAt) {
}
