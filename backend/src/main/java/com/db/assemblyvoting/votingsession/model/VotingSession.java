package com.db.assemblyvoting.votingsession.model;

import com.db.assemblyvoting.votingagenda.model.VotingAgenda;
import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "voting_sessions")
public class VotingSession {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agenda_id", nullable = false)
    private VotingAgenda agenda;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at", nullable = false)
    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private VotingSessionStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

}