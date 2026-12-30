package com.cubetimer.solve.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cubetimer.solve.entity.Session;

public interface SessionRepository extends JpaRepository<Session, Long> {
}
