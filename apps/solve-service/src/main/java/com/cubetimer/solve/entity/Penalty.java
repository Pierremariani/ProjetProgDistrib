package com.cubetimer.solve.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Pénalité d'un temps. Sérialisée en JSON avec les codes "OK", "+2" et "DNF".
 */
public enum Penalty {
    OK("OK"),
    PLUS_TWO("+2"),
    DNF("DNF");

    private final String code;

    Penalty(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }

    @JsonCreator
    public static Penalty fromCode(String code) {
        for (Penalty penalty : values()) {
            if (penalty.code.equalsIgnoreCase(code) || penalty.name().equalsIgnoreCase(code)) {
                return penalty;
            }
        }
        throw new IllegalArgumentException("Pénalité inconnue : " + code);
    }
}
