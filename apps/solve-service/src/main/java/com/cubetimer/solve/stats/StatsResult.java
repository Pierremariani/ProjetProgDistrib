package com.cubetimer.solve.stats;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Statistiques renvoyées par le stats-service.
 * Valeurs en millisecondes : -1 = DNF, null = pas assez de temps.
 */
public record StatsResult(
        @JsonProperty("count") int count,
        @JsonProperty("dnf_count") int dnfCount,
        @JsonProperty("best_ms") Integer bestMs,
        @JsonProperty("worst_ms") Integer worstMs,
        @JsonProperty("mean_ms") Integer meanMs,
        @JsonProperty("ao5_ms") Integer ao5Ms,
        @JsonProperty("ao12_ms") Integer ao12Ms,
        @JsonProperty("best_ao5_ms") Integer bestAo5Ms,
        @JsonProperty("best_ao12_ms") Integer bestAo12Ms) {
}
