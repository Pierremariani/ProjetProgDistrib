package com.cubetimer.solve.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Un temps réalisé dans une session.
 */
@Entity
@Table(name = "solves")
public class Solve {

    public static final int PLUS_TWO_MS = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    @Column(nullable = false, length = 20)
    private String event;

    @Column(name = "time_ms", nullable = false)
    private int timeMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Penalty penalty;

    @Column(length = 500)
    private String scramble;

    @Column(name = "comment_text", length = 500)
    private String comment;

    @Column(name = "solved_at", nullable = false)
    private Instant solvedAt;

    protected Solve() {
        // requis par JPA
    }

    public Solve(Session session, String event, int timeMs, Penalty penalty,
                 String scramble, String comment, Instant solvedAt) {
        this.session = session;
        this.event = event;
        this.timeMs = timeMs;
        this.penalty = penalty;
        this.scramble = scramble;
        this.comment = comment;
        this.solvedAt = solvedAt;
    }

    /**
     * Temps retenu pour l'affichage : temps brut + 2 s si pénalité +2.
     * Pour un DNF, le temps brut est conservé (affiché barré côté front).
     */
    public int effectiveTimeMs() {
        return penalty == Penalty.PLUS_TWO ? timeMs + PLUS_TWO_MS : timeMs;
    }

    public Long getId() {
        return id;
    }

    public Session getSession() {
        return session;
    }

    public String getEvent() {
        return event;
    }

    public int getTimeMs() {
        return timeMs;
    }

    public Penalty getPenalty() {
        return penalty;
    }

    public void setPenalty(Penalty penalty) {
        this.penalty = penalty;
    }

    public String getScramble() {
        return scramble;
    }

    public String getComment() {
        return comment;
    }

    public Instant getSolvedAt() {
        return solvedAt;
    }
}
