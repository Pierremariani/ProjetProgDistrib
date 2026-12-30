package com.cubetimer.solve.web.dto;

import java.time.Instant;

import com.cubetimer.solve.entity.Session;

public record SessionResponse(Long id, String name, Instant createdAt) {

    public static SessionResponse from(Session session) {
        return new SessionResponse(session.getId(), session.getName(), session.getCreatedAt());
    }
}
