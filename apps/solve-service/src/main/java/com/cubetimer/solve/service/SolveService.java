package com.cubetimer.solve.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cubetimer.solve.entity.Penalty;
import com.cubetimer.solve.entity.Session;
import com.cubetimer.solve.entity.Solve;
import com.cubetimer.solve.repository.SessionRepository;
import com.cubetimer.solve.repository.SolveRepository;

/**
 * Règles métier des sessions et des temps.
 */
@Service
@Transactional
public class SolveService {

    public static final String DEFAULT_EVENT = "333";

    private final SessionRepository sessionRepository;
    private final SolveRepository solveRepository;

    public SolveService(SessionRepository sessionRepository, SolveRepository solveRepository) {
        this.sessionRepository = sessionRepository;
        this.solveRepository = solveRepository;
    }

    public Session createSession(String name) {
        return sessionRepository.save(new Session(name.trim()));
    }

    @Transactional(readOnly = true)
    public List<Session> listSessions() {
        return sessionRepository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Session getSession(long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Session " + sessionId + " introuvable"));
    }

    public void deleteSession(long sessionId) {
        Session session = getSession(sessionId);
        solveRepository.deleteAll(solveRepository.findBySessionIdOrderBySolvedAtAscIdAsc(sessionId));
        sessionRepository.delete(session);
    }

    public Solve addSolve(long sessionId, int timeMs, Penalty penalty, String event,
                          String scramble, String comment, Instant solvedAt) {
        Session session = getSession(sessionId);
        Solve solve = new Solve(
                session,
                event == null || event.isBlank() ? DEFAULT_EVENT : event,
                timeMs,
                penalty == null ? Penalty.OK : penalty,
                scramble,
                comment,
                solvedAt == null ? Instant.now() : solvedAt);
        return solveRepository.save(solve);
    }

    @Transactional(readOnly = true)
    public List<Solve> listSolves(long sessionId) {
        getSession(sessionId);
        return solveRepository.findBySessionIdOrderBySolvedAtAscIdAsc(sessionId);
    }

    public Solve updatePenalty(long solveId, Penalty penalty) {
        Solve solve = getSolve(solveId);
        solve.setPenalty(penalty);
        return solve;
    }

    public void deleteSolve(long solveId) {
        solveRepository.delete(getSolve(solveId));
    }

    private Solve getSolve(long solveId) {
        return solveRepository.findById(solveId)
                .orElseThrow(() -> new NotFoundException("Temps " + solveId + " introuvable"));
    }
}
