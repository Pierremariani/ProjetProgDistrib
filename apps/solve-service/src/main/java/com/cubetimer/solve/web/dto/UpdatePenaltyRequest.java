package com.cubetimer.solve.web.dto;

import com.cubetimer.solve.entity.Penalty;

import jakarta.validation.constraints.NotNull;

public record UpdatePenaltyRequest(@NotNull Penalty penalty) {
}
