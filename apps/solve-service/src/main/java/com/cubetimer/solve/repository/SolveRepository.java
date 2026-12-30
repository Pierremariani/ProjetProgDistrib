package com.cubetimer.solve.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cubetimer.solve.entity.Solve;

public interface SolveRepository extends JpaRepository<Solve, Long> {

    /** Temps d'une session, du plus ancien au plus récent. */
    List<Solve> findBySessionIdOrderBySolvedAtAscIdAsc(Long sessionId);
}
